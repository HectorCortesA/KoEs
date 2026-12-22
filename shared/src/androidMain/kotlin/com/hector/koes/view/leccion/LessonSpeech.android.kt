package com.hector.koes.speech

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import java.util.Locale
import java.util.UUID

@Composable
actual fun rememberLessonSpeech(): LessonSpeech {
    val context = LocalContext.current
    val speech = remember(context) { AndroidLessonSpeech(context.applicationContext) }
    DisposableEffect(speech) {
        speech.initialize()
        onDispose { speech.close() }
    }
    speech.message?.let { message ->
        AlertDialog(
            onDismissRequest = { speech.message = null },
            title = { Text("Voz coreana") },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = {
                    speech.message = null
                    val opened = runCatching {
                        context.startActivity(Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }.isSuccess
                    if (!opened) {
                        val settingsOpened = runCatching {
                            context.startActivity(Intent(Settings.ACTION_SETTINGS)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        }.isSuccess
                        speech.message = if (settingsOpened) null else
                            "Abre los ajustes del teléfono y busca Texto a voz para instalar coreano."
                    }
                }) { Text("Instalar voz") }
            },
            dismissButton = { TextButton(onClick = { speech.message = null }) { Text("Ahora no") } }
        )
    }
    return speech
}

private class AndroidLessonSpeech(private val context: Context) : LessonSpeech {
    private val handler = Handler(Looper.getMainLooper())
    private val korean = Locale.forLanguageTag("ko-KR")
    private var engine: TextToSpeech? = null
    private var initialized = false
    private var initializing = false
    private var closed = false
    private var currentId: String? = null
    private var pending: Pair<String, Float>? = null
    var message by mutableStateOf<String?>(null)
    override var isPlaying by mutableStateOf(false)
        private set

    fun initialize() {
        if (closed || initializing) return
        initializing = true
        engine?.shutdown()
        engine = TextToSpeech(context) { status ->
            handler.post {
                if (!closed) {
                    initializing = false
                    initialized = status == TextToSpeech.SUCCESS
                    if (initialized) {
                        engine?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                            override fun onStart(id: String?) = update(id, true)
                            override fun onDone(id: String?) = update(id, false)
                            override fun onError(id: String?) = failed(id)
                            override fun onError(id: String?, errorCode: Int) = failed(id)
                            override fun onStop(id: String?, interrupted: Boolean) = update(id, false)
                        })
                        val text = pending
                        pending = null
                        if (text != null) speak(text.first, text.second)
                    } else if (pending != null) {
                        pending = null
                        message = "No se pudo iniciar el motor de voz. Revisa o instala un motor compatible con coreano."
                    }
                }
            }
        }
    }

    private fun update(id: String?, playing: Boolean) {
        handler.post { if (!closed && id == currentId) isPlaying = playing }
    }

    private fun failed(id: String?) {
        handler.post {
            if (!closed && id == currentId) {
                isPlaying = false
                message = "No se pudo reproducir la voz coreana. Comprueba los datos de voz y la conexión si tu voz la necesita."
            }
        }
    }

    override fun speak(text: String, rate: Float) {
        if (closed || text.isBlank()) return
        if (!initialized) {
            pending = text to rate
            initialize()
            return
        }
        val tts = engine ?: return
        val result = tts.setLanguage(korean)
        if (result < TextToSpeech.LANG_AVAILABLE) {
            message = if (result == TextToSpeech.LANG_MISSING_DATA)
                "Faltan los datos de voz coreana. Instálalos y vuelve a pulsar la bocina."
            else "El motor actual no admite coreano. Instala una voz o selecciona un motor compatible y vuelve a abrir la lección."
            return
        }
        val localVoice = runCatching { tts.voices.orEmpty().firstOrNull {
            it.locale.language == "ko" && !it.isNetworkConnectionRequired &&
                    !it.features.orEmpty().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)
        } }.getOrNull()
        if (localVoice != null) tts.voice = localVoice
        if (tts.setSpeechRate(rate.coerceIn(0.5f, 1.25f)) != TextToSpeech.SUCCESS) {
            message = "El motor de voz no pudo ajustar la velocidad."
            return
        }
        val id = UUID.randomUUID().toString()
        currentId = id
        isPlaying = false
        if (tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, id) != TextToSpeech.SUCCESS) failed(id)
    }

    fun close() {
        closed = true
        pending = null
        currentId = null
        engine?.stop()
        engine?.shutdown()
        engine = null
        isPlaying = false
    }
}

@Composable
internal actual fun SpeedBackHandler(onDismiss: () -> Unit) {
    androidx.activity.compose.BackHandler(onBack = onDismiss)
}
