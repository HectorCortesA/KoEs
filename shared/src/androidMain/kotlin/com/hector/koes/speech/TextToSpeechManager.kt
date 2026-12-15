package com.hector.koes.speech

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.hector.koes.View.Leccion.LessonMockData
import com.hector.koes.View.Leccion.LessonQuestion
import com.hector.koes.View.Leccion.LeccionesView
import java.util.Locale
import java.util.UUID

/** Motor de voz para Android. Crear, llamar y liberar desde el hilo principal. */
class TextToSpeechManager(
    context: Context,
    private val onStart: () -> Unit = {},
    private val onDone: () -> Unit = {},
    private val onStopped: () -> Unit = {},
    private val onError: (String) -> Unit = {}
) {
    private val main = Handler(Looper.getMainLooper())
    private var engine: TextToSpeech? = null
    private var ready = false
    private var closed = false
    private var initializationError: String? = null
    private var pendingText: String? = null
    private var activeId: String? = null

    init {
        engine = TextToSpeech(context.applicationContext) { status ->
            // Se publica incluso si el motor responde antes de terminar el constructor.
            main.post { initialize(status) }
        }
    }

    private fun initialize(status: Int) {
        if (closed) return
        val tts = engine ?: return
        if (status != TextToSpeech.SUCCESS) {
            failInitialization("No se pudo iniciar el motor de voz de Android.")
            return
        }

        // Seleccionar únicamente una voz coreana local que no requiera red.
        val localVoice = tts.voices.orEmpty()
            .filter { voice ->
                voice.locale.language == Locale.KOREAN.language &&
                        !voice.isNetworkConnectionRequired &&
                        TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED !in voice.features.orEmpty()
            }
            .maxByOrNull { it.quality }

        if (localVoice == null || tts.setVoice(localVoice) != TextToSpeech.SUCCESS) {
            failInitialization("Instala una voz coreana sin conexión en los ajustes de texto a voz de Android.")
            return
        }

        val listenerResult = tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String) {
                main.post {
                    if (!closed && activeId == utteranceId) onStart.invoke()
                }
            }

            override fun onDone(utteranceId: String) {
                finish(utteranceId) { onDone.invoke() }
            }

            @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
            override fun onError(utteranceId: String) {
                finish(utteranceId) { onError.invoke("No se pudo reproducir la voz.") }
            }

            override fun onError(utteranceId: String, errorCode: Int) {
                finish(utteranceId) { onError.invoke("Error de voz de Android: $errorCode") }
            }

            override fun onStop(utteranceId: String, interrupted: Boolean) {
                finish(utteranceId) { onStopped.invoke() }
            }
        })
        if (listenerResult != TextToSpeech.SUCCESS) {
            failInitialization("No se pudieron registrar los eventos de voz.")
            return
        }

        ready = true
        val queued = pendingText
        pendingText = null
        if (queued != null) speak(queued)
    }

    private fun failInitialization(message: String) {
        initializationError = message
        val hadPending = pendingText != null
        pendingText = null
        if (hadPending) onError(message)
    }

    private fun finish(id: String, callback: () -> Unit) {
        main.post {
            if (!closed && activeId == id) {
                activeId = null
                callback()
            }
        }
    }

    fun speak(text: String) {
        if (closed || text.isBlank()) return
        initializationError?.let { onError(it); return }
        if (!ready) {
            // Conservar la última pulsación hasta que termine la inicialización.
            pendingText = text
            return
        }
        val tts = engine ?: return
        if (activeId != null) {
            activeId = null
            onStopped()
        }
        val id = UUID.randomUUID().toString()
        activeId = id
        val result = tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
        if (result != TextToSpeech.SUCCESS) {
            activeId = null
            onError("El motor de voz rechazó la solicitud.")
        }
    }

    fun stop() {
        if (closed) return
        pendingText = null
        val hadActive = activeId != null
        activeId = null
        engine?.stop()
        if (hadActive) onStopped()
    }

    fun release() {
        if (closed) return
        closed = true
        pendingText = null
        activeId = null
        ready = false
        engine?.stop()
        engine?.shutdown()
        engine = null
    }
}

/** Punto de entrada Android: conserva la vista compartida y sincroniza el personaje. */
@Composable
fun AndroidLeccionesView(
    modifier: Modifier = Modifier,
    questions: List<LessonQuestion> = LessonMockData.questions,
    onClose: () -> Unit = {},
    onCompleted: () -> Unit = {}
) {
    val context = LocalContext.current.applicationContext
    var speechIsPlaying by remember { mutableStateOf(false) }
    val manager = remember(context) {
        TextToSpeechManager(
            context = context,
            onStart = { speechIsPlaying = true },
            onDone = { speechIsPlaying = false },
            onStopped = { speechIsPlaying = false },
            onError = { message ->
                speechIsPlaying = false
                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            }
        )
    }

    DisposableEffect(manager) {
        onDispose { manager.release() }
    }

    LeccionesView(
        modifier = modifier,
        questions = questions,
        speechIsPlaying = speechIsPlaying,
        onSpeak = manager::speak,
        onClose = {
            manager.stop()
            onClose()
        },
        onCompleted = {
            manager.stop()
            onCompleted()
        }
    )
}
