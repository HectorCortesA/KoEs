package com.hector.koes.components.Background

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.VertexMode
import androidx.compose.ui.graphics.Vertices
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.isActive
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import org.jetbrains.compose.resources.imageResource
import com.hector.koes.resources.Res
import com.hector.koes.resources.water_texture

private const val WAVE_DURATION = 3f
private const val MAX_WAVES = 24

private data class WaterRipple(
    val position: Offset,
    val startTime: Float
)

@Composable
fun WaterBackground(
    texture: ImageBitmap,
    modifier: Modifier = Modifier,
    intensity: Float = 0.85f,
    speed: Float = 0.69f,
    ambientMotion: Boolean = true,
    meshResolution: Int = 48,
    content: @Composable BoxScope.() -> Unit = {}
) {
    val time = remember { mutableFloatStateOf(0f) }
    val ripples = remember { mutableStateListOf<WaterRipple>() }
    val power = intensity.coerceIn(0f, 1f)
    val waveSpeed = 0.12f + speed.coerceIn(0f, 1f) * 0.60f
    val resolution = meshResolution.coerceIn(12, 80)

    LaunchedEffect(ambientMotion) {
        // Keep the clock continuous when ambientMotion changes.
        val initialTime = time.floatValue
        val start = withFrameNanos { it }
        while (isActive) {
            withFrameNanos { frame ->
                val now = initialTime + (frame - start) / 1_000_000_000f
                time.floatValue = now
                ripples.removeAll { now - it.startTime >= WAVE_DURATION }
            }
        }
    }

    val paint = remember(texture) {
        Paint().apply {
            shader = ImageShader(texture, TileMode.Clamp, TileMode.Clamp)
            filterQuality = FilterQuality.Low
            isAntiAlias = true
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .pointerInput(Unit) {
                val spacing = 18.dp.toPx()
                val lastPositions = mutableMapOf<Long, Offset>()

                fun addRipple(position: Offset) {
                    ripples.add(WaterRipple(position, time.floatValue))
                    while (ripples.size > MAX_WAVES) ripples.removeAt(0)
                }

                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        for (change in event.changes) {
                            val id = change.id.value
                            if (!change.pressed) {
                                lastPositions.remove(id)
                                continue
                            }
                            val position = change.position
                            val previous = lastPositions[id]
                            if (!change.previousPressed || previous == null) {
                                addRipple(position)
                                lastPositions[id] = position
                            } else {
                                val delta = position - previous
                                val distance = delta.getDistance()
                                if (distance >= spacing) {
                                    val steps = (distance / spacing).toInt().coerceIn(1, 4)
                                    for (i in 1..steps) {
                                        addRipple(previous + delta * (i.toFloat() / steps))
                                    }
                                    lastPositions[id] = position
                                }
                            }
                            // Do not consume: buttons and scrolling content can still react.
                        }
                    }
                }
            }
            .drawWithCache {
                val w = size.width
                val h = size.height
                val tw = texture.width.toFloat()
                val th = texture.height.toFloat()
                if (w <= 0f || h <= 0f || tw <= 0f || th <= 0f) {
                    onDrawBehind { }
                } else {
                    val unit = minOf(w, h)
                    val cols = (resolution * w / unit).roundToInt().coerceIn(12, 160)
                    val rows = (resolution * h / unit).roundToInt().coerceIn(12, 160)
                    val count = (cols + 1) * (rows + 1)
                    val positions = List(count) { index ->
                        Offset(w * (index % (cols + 1)) / cols,
                            h * (index / (cols + 1)) / rows)
                    }
                    val colors = List(count) { Color.White }
                    val indices = buildList {
                        for (y in 0 until rows) {
                            for (x in 0 until cols) {
                                val a = y * (cols + 1) + x
                                val b = a + 1
                                val c = a + cols + 1
                                val d = c + 1
                                add(a); add(b); add(c)
                                add(b); add(d); add(c)
                            }
                        }
                    }

                    // Center crop: keep the original aspect ratio and fill the screen.
                    val scale = max(w / tw, h / th)
                    val cropX = (tw - w / scale) / 2f
                    val cropY = (th - h / scale) / 2f

                    onDrawBehind {
                        val now = time.floatValue
                        val active = ripples.toList()
                        val uv = positions.map { p ->
                            val x = p.x / unit
                            val y = p.y / unit
                            var dx = 0f
                            var dy = 0f

                            if (ambientMotion) {
                                dx = sin(y * 17f + now * 0.7f) * 0.012f +
                                        cos(x * 9f - now * 0.4f) * 0.005f
                                dy = cos(x * 15f - now * 0.6f) * 0.012f +
                                        sin(y * 12f + now * 0.5f) * 0.005f
                            }

                            for (ripple in active) {
                                val age = now - ripple.startTime
                                if (age < 0f || age >= WAVE_DURATION) continue
                                val rx = x - ripple.position.x / unit
                                val ry = y - ripple.position.y / unit
                                val distance = sqrt(rx * rx + ry * ry)
                                if (distance < 0.0001f) continue
                                val front = distance - age * waveSpeed
                                if (front < -0.30f || front > 0.30f) continue
                                val damping = exp(-age * 1.5f) *
                                        (1f - age / WAVE_DURATION)
                                val envelope = exp(-front * front * 100f)
                                val amount = sin(front * 85f) * envelope *
                                        damping * power * 0.04f
                                dx += rx / distance * amount
                                dy += ry / distance * amount
                            }

                            // Smoothly reduce the distortion at the edges, avoiding streaks.
                            val edge = minOf(p.x, w - p.x, p.y, h - p.y)
                            val a = (edge / (unit * 0.06f)).coerceIn(0f, 1f)
                            val fade = a * a * (3f - 2f * a)
                            Offset(
                                (cropX + (p.x + dx * unit * fade) / scale).coerceIn(0f, tw - 1f),
                                (cropY + (p.y + dy * unit * fade) / scale).coerceIn(0f, th - 1f)
                            )
                        }

                        val mesh = Vertices(
                            vertexMode = VertexMode.Triangles,
                            positions = positions,
                            textureCoordinates = uv,
                            colors = colors,
                            indices = indices
                        )
                        drawIntoCanvas { canvas ->
                            canvas.drawVertices(mesh, BlendMode.Modulate, paint)
                        }
                    }
                }
            },
        content = content
    )
}
@Preview(
    showBackground = true,
    widthDp = 360,
    heightDp = 640
)
@Composable
fun WaterBackgroundPreview() {

    val texture = imageResource(
        Res.drawable.water_texture
    )

    WaterBackground(
        texture = texture,
        modifier = Modifier.fillMaxSize(),
        intensity = 0.85f,
        speed = 0.69f,
        ambientMotion = true,
        meshResolution = 48
    )
}