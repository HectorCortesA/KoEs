package com.hector.koes.speech
import androidx.compose.runtime.Composable
interface LessonSpeech {
    val isPlaying: Boolean
    fun speak(text: String)
}
@Composable expect fun rememberLessonSpeech(): LessonSpeech
