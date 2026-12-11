package com.hector.koes.components

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.hazeEffect

@Composable
fun StatusBarBlur(
    modifier: Modifier = Modifier,
    background: Color = Color(0xFFFFFFFF),
    content: @Composable () -> Unit
) {
    val hazeState = remember { HazeState() }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = hazeState)
        ) {
            content()
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .windowInsetsTopHeight(
                    WindowInsets.statusBars
                )
                .zIndex(10f)
                .hazeEffect(state = hazeState) {
                    blurRadius = 5.dp
                    backgroundColor = background

                    tints = listOf(
                        HazeTint(
                            background.copy(alpha = 0.10f)
                        )
                    )

                    noiseFactor = 0f
                }
        )
    }
}