package com.hector.koes.speech

import androidx.compose.runtime.Composable

interface LessonSpeech {
    val isPlaying: Boolean
    fun speak(text: String, rate: Float = 1f)
}

@Composable
expect fun rememberLessonSpeech(): LessonSpeech

@Composable
internal expect fun SpeedBackHandler(onDismiss: () -> Unit)
