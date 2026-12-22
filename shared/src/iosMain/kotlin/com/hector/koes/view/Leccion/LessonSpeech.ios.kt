package com.hector.koes.speech
import androidx.compose.runtime.*
import platform.AVFAudio.*
@Composable actual fun rememberLessonSpeech(): LessonSpeech {
    val speech = remember { IosLessonSpeech() }
    LaunchedEffect(speech) { while (true) { speech.refresh(); kotlinx.coroutines.delay(50) } }
    DisposableEffect(speech) { onDispose { speech.close() } }
    return speech
}
private class IosLessonSpeech : LessonSpeech {
    private val synthesizer = AVSpeechSynthesizer()
    override var isPlaying by mutableStateOf(false)
        private set
    override fun speak(text: String, rate: Float) {
        val voice = AVSpeechSynthesisVoice.voiceWithLanguage("ko-KR") ?: return
        synthesizer.stopSpeakingAtBoundary(AVSpeechBoundary.AVSpeechBoundaryImmediate)
        val utterance = AVSpeechUtterance(string = text)
        utterance.voice = voice
        utterance.rate = (AVSpeechUtteranceDefaultSpeechRate * rate.coerceIn(0.5f, 1.25f))
            .coerceIn(AVSpeechUtteranceMinimumSpeechRate, AVSpeechUtteranceMaximumSpeechRate)
        synthesizer.speakUtterance(utterance)
        refresh()
    }
    fun refresh() { isPlaying = synthesizer.speaking }
    fun close() { synthesizer.stopSpeakingAtBoundary(AVSpeechBoundary.AVSpeechBoundaryImmediate); isPlaying = false }
}

@Composable
internal actual fun SpeedBackHandler(onDismiss: () -> Unit) = Unit
