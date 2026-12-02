package com.hector.koes.components.Background

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.hector.koes.resources.Res
import com.hector.koes.resources.planta
import org.jetbrains.compose.resources.painterResource

@Composable
fun PlantaInteractiva(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val interactionSource = remember { MutableInteractionSource() }
    val presionada by interactionSource.collectIsPressedAsState()

    val escala by animateFloatAsState(
        targetValue = if (presionada) 0.9f else 1f,
        animationSpec = tween(
            durationMillis = 120,
            easing = CubicBezierEasing(0f, 0f, 0.58f, 1f)
        ),
        label = "Escala de planta"
    )

    Image(
        painter = painterResource(Res.drawable.planta),
        contentDescription = "Planta",
        modifier = modifier
            .size(width = 93.dp, height = 88.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .graphicsLayer {
                scaleX = escala
                scaleY = escala
                transformOrigin = TransformOrigin(
                    pivotFractionX = 0.5f,
                    pivotFractionY = 1f
                )
            }
    )
}
