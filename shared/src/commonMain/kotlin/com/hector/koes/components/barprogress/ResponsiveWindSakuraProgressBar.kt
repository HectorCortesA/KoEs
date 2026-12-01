package com.example.sakura.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private enum class BotanicalType {
    SAKURA_PETAL,
    MINT_LEAF,
    SAKURA_BLOSSOM
}

private class WindParticle(
    val type: BotanicalType,
    var xNorm: Float,
    val baseYNorm: Float,
    val depth: Float,
    val flutterFreq: Float,
    val flutterPhase: Float,
    var rotation: Float,
    val spinSpeed: Float,
    val fillColor: Color,
    val outlineColor: Color
)

@Composable
fun ResponsiveWindSakuraProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    defaultHeight: Dp = 28.dp,
    trackColor: Color = Color(0xFF7B99AC),
    leftFillColor: Color = Color(0xFFFAD1E0),
    rightFillColor: Color = Color(0xFFF696AC),
    highlightColor: Color = Color(0x73FFFFFF),
    baseWindSpeed: Float = 0.14f
) {
    val clampedTarget = progress.coerceIn(0f, 1f)

    val animatedProgress by animateFloatAsState(
        targetValue = clampedTarget,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "ResponsiveProgress"
    )

    var gustBoost by remember { mutableFloatStateOf(0f) }
    var previousProgress by remember { mutableFloatStateOf(clampedTarget) }

    LaunchedEffect(clampedTarget) {
        val delta = clampedTarget - previousProgress
        if (delta > 0.005f) {
            gustBoost = (gustBoost + delta * 1.8f).coerceAtMost(0.95f)
        }
        previousProgress = clampedTarget
    }

    val particles = remember {
        val petalColors = listOf(
            Color(0xFFFFF5F8),
            Color(0xFFFFE0EA),
            Color(0xFFFDC5D8)
        )
        val leafColors = listOf(
            Color(0xFFB5E2C3),
            Color(0xFF9ED5B0)
        )
        val strokeRose = Color(0xFFC86D84)
        val strokeLeaf = Color(0xFF6B9E7C)

        List(28) { index ->
            val rng = Random(index * 131 + 7)
            val type = when {
                index % 7 == 0 -> BotanicalType.SAKURA_BLOSSOM
                index % 3 == 0 -> BotanicalType.MINT_LEAF
                else -> BotanicalType.SAKURA_PETAL
            }
            val (fill, outline) = when (type) {
                BotanicalType.MINT_LEAF -> leafColors[index % leafColors.size] to strokeLeaf
                BotanicalType.SAKURA_BLOSSOM -> Color(0xFFFFF7FA) to strokeRose
                BotanicalType.SAKURA_PETAL -> petalColors[index % petalColors.size] to strokeRose
            }

            WindParticle(
                type = type,
                xNorm = rng.nextFloat(),
                baseYNorm = 0.22f + rng.nextFloat() * 0.58f,
                depth = 0.65f + rng.nextFloat() * 0.55f,
                flutterFreq = 1.6f + rng.nextFloat() * 1.8f,
                flutterPhase = rng.nextFloat() * (2f * PI).toFloat(),
                rotation = rng.nextFloat() * 360f,
                spinSpeed = (if (rng.nextBoolean()) 1f else -1f) * (22f + rng.nextFloat() * 38f),
                fillColor = fill,
                outlineColor = outline
            )
        }
    }

    var windTime by remember { mutableFloatStateOf(0f) }
    val currentWindSpeed by rememberUpdatedState(baseWindSpeed)

    LaunchedEffect(Unit) {
        var lastNanos = withFrameNanos { it }
        while (true) {
            withFrameNanos { now ->
                val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = now

                if (gustBoost > 0.001f) {
                    gustBoost *= (1f - 2.2f * dt).coerceAtLeast(0f)
                } else {
                    gustBoost = 0f
                }

                val activeSpeed = currentWindSpeed + gustBoost
                windTime += dt * (1f + gustBoost * 2.5f)

                particles.forEach { p ->
                    p.xNorm += activeSpeed * p.depth * dt
                    if (p.xNorm > 1.08f) {
                        p.xNorm -= 1.16f
                    }
                    p.rotation = (p.rotation + p.spinSpeed * (1f + gustBoost * 2f) * dt) % 360f
                }
            }
        }
    }

    BoxWithConstraints(modifier = modifier) {
        val resolvedHeight = if (constraints.hasBoundedHeight) this.maxHeight else defaultHeight

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(resolvedHeight)
        ) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            val cornerRadius = h / 2f
            val strokePx = (h * 0.032f).coerceIn(0.8.dp.toPx(), 2.2.dp.toPx())

            val trackPath = Path().apply {
                addRoundRect(
                    RoundRect(
                        rect = Rect(0f, 0f, w, h),
                        cornerRadius = CornerRadius(cornerRadius, cornerRadius)
                    )
                )
            }

            clipPath(trackPath) {
                drawRect(color = trackColor, size = size)

                if (animatedProgress > 0.004f) {
                    val minCapWidth = h.coerceAtMost(w)
                    val fillWidth = (w * animatedProgress).coerceAtLeast(minCapWidth)

                    val fillPath = Path().apply {
                        addRoundRect(
                            RoundRect(
                                rect = Rect(0f, 0f, fillWidth, h),
                                cornerRadius = CornerRadius(cornerRadius, cornerRadius)
                            )
                        )
                    }

                    clipPath(fillPath) {
                        drawRect(color = rightFillColor, size = Size(fillWidth, h))

                        val waveSplitX = fillWidth * 0.48f
                        val waveAmp = (h * 0.14f).coerceAtMost(fillWidth * 0.15f)
                        val leftWavePath = Path().apply {
                            moveTo(0f, 0f)
                            lineTo(waveSplitX, 0f)
                            val steps = 16
                            for (i in 0..steps) {
                                val t = i.toFloat() / steps
                                val y = t * h
                                val sway = sin(t * PI.toFloat() * 2f + windTime * 2.2f) * waveAmp
                                lineTo(waveSplitX + sway, y)
                            }
                            lineTo(0f, h)
                            close()
                        }
                        drawPath(path = leftWavePath, color = leftFillColor)

                        val baseElementSize = h * 0.36f
                        val visibleParticleLimit = ((w / h) * 4.5f).toInt().coerceIn(10, particles.size)

                        for (i in 0 until visibleParticleLimit) {
                            val p = particles[i]
                            val px = p.xNorm * fillWidth
                            val windWaveY = sin(windTime * p.flutterFreq + p.flutterPhase) * (h * 0.13f * p.depth)
                            val windSurgeX = cos(windTime * 1.4f + p.flutterPhase) * (h * 0.06f)
                            val py = (p.baseYNorm * h + windWaveY).coerceIn(h * 0.16f, h * 0.84f)
                            val tiltAngle = p.rotation + sin(windTime * 2.5f + p.flutterPhase) * 20f

                            val itemSize = baseElementSize * p.depth
                            when (p.type) {
                                BotanicalType.SAKURA_PETAL -> drawSakuraPetal(
                                    center = Offset(px + windSurgeX, py),
                                    petalSize = itemSize,
                                    angle = tiltAngle,
                                    fillColor = p.fillColor,
                                    outlineColor = p.outlineColor,
                                    strokeWidth = strokePx
                                )
                                BotanicalType.MINT_LEAF -> drawMintLeaf(
                                    center = Offset(px + windSurgeX, py),
                                    leafSize = itemSize * 1.05f,
                                    angle = tiltAngle,
                                    fillColor = p.fillColor,
                                    outlineColor = p.outlineColor,
                                    strokeWidth = strokePx
                                )
                                BotanicalType.SAKURA_BLOSSOM -> drawSakuraBlossom(
                                    center = Offset(px + windSurgeX, py),
                                    blossomRadius = itemSize * 0.62f,
                                    angle = tiltAngle * 0.5f,
                                    fillColor = p.fillColor,
                                    outlineColor = p.outlineColor,
                                    strokeWidth = strokePx * 0.85f
                                )
                            }
                        }

                        val shinePadX = h * 0.34f
                        val shineWidth = (fillWidth - shinePadX * 2f).coerceAtLeast(0f)
                        if (shineWidth > h * 0.2f) {
                            val shineHeight = h * 0.21f
                            drawRoundRect(
                                color = highlightColor,
                                topLeft = Offset(shinePadX, h * 0.16f),
                                size = Size(shineWidth, shineHeight),
                                cornerRadius = CornerRadius(shineHeight / 2f, shineHeight / 2f)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawSakuraPetal(
    center: Offset,
    petalSize: Float,
    angle: Float,
    fillColor: Color,
    outlineColor: Color,
    strokeWidth: Float
) {
    val w = petalSize * 0.72f
    val h = petalSize
    val path = Path().apply {
        moveTo(0f, h * 0.5f)
        cubicTo(-w * 0.65f, h * 0.2f, -w * 0.6f, -h * 0.38f, -w * 0.14f, -h * 0.5f)
        lineTo(0f, -h * 0.33f)
        lineTo(w * 0.14f, -h * 0.5f)
        cubicTo(w * 0.6f, -h * 0.38f, w * 0.65f, h * 0.2f, 0f, h * 0.5f)
        close()
    }

    translate(center.x, center.y) {
        rotate(angle, Offset.Zero) {
            drawPath(path, color = fillColor)
            drawPath(path, color = outlineColor.copy(alpha = 0.55f), style = Stroke(width = strokeWidth))
        }
    }
}

private fun DrawScope.drawMintLeaf(
    center: Offset,
    leafSize: Float,
    angle: Float,
    fillColor: Color,
    outlineColor: Color,
    strokeWidth: Float
) {
    val w = leafSize * 0.56f
    val h = leafSize
    val leafPath = Path().apply {
        moveTo(0f, h * 0.5f)
        cubicTo(-w * 0.75f, h * 0.15f, -w * 0.75f, -h * 0.25f, 0f, -h * 0.5f)
        cubicTo(w * 0.75f, -h * 0.25f, w * 0.75f, h * 0.15f, 0f, h * 0.5f)
        close()
    }

    translate(center.x, center.y) {
        rotate(angle, Offset.Zero) {
            drawPath(leafPath, color = fillColor)
            drawPath(leafPath, color = outlineColor.copy(alpha = 0.6f), style = Stroke(width = strokeWidth))
            drawLine(
                color = outlineColor.copy(alpha = 0.5f),
                start = Offset(0f, h * 0.32f),
                end = Offset(0f, -h * 0.28f),
                strokeWidth = strokeWidth * 0.8f,
                cap = StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drawSakuraBlossom(
    center: Offset,
    blossomRadius: Float,
    angle: Float,
    fillColor: Color,
    outlineColor: Color,
    strokeWidth: Float
) {
    translate(center.x, center.y) {
        rotate(angle, Offset.Zero) {
            for (i in 0 until 5) {
                rotate(i * 72f, Offset.Zero) {
                    val pW = blossomRadius * 0.52f
                    val pH = blossomRadius
                    val petal = Path().apply {
                        moveTo(0f, 0f)
                        cubicTo(-pW, -pH * 0.35f, -pW * 0.85f, -pH * 0.92f, -pW * 0.2f, -pH)
                        lineTo(0f, -pH * 0.82f)
                        lineTo(pW * 0.2f, -pH)
                        cubicTo(pW * 0.85f, -pH * 0.92f, pW, -pH * 0.35f, 0f, 0f)
                        close()
                    }
                    drawPath(petal, color = fillColor)
                    drawPath(petal, color = outlineColor.copy(alpha = 0.45f), style = Stroke(width = strokeWidth))
                }
            }
            drawCircle(
                color = Color(0xFFFFE599),
                radius = blossomRadius * 0.18f,
                center = Offset.Zero
            )
        }
    }
}

@Preview
@Composable
fun ResponsiveWindSakuraProgressBarPreview() {
    ResponsiveWindSakuraProgressBar(
        progress = 0.5f,
        modifier = Modifier.fillMaxWidth()
    )
}