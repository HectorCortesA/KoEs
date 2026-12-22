package com.hector.koes.View.Leccion

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.hector.koes.resources.*
import com.hector.koes.speech.SpeedBackHandler
import dev.chrisbanes.haze.*
import org.jetbrains.compose.resources.painterResource
import kotlin.math.roundToInt

internal val lessonRates = listOf(0.5f, 0.75f, 1f, 1.25f)
private val speedLabels = listOf("Muy lenta", "Lenta", "Normal", "Rápida")

@Composable
internal fun SpeechSpeedModal(
    hazeState: HazeState,
    selected: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    SpeedBackHandler(onDismiss)
    val icons = listOf(
        Res.drawable.speed_turtle, Res.drawable.speed_rabbit_sitting,
        Res.drawable.speed_rabbit_hopping, Res.drawable.speed_rabbit_running
    )
    val shape = RoundedCornerShape(41.dp)
    BoxWithConstraints(
        Modifier.fillMaxSize().zIndex(40f).semantics { paneTitle = "Velocidad de voz" },
        contentAlignment = Alignment.TopCenter
    ) {
        Box(Modifier.matchParentSize().clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null, onClickLabel = "Cerrar selector", onClick = onDismiss
        ))
        val top = (maxHeight * 0.30f - 67.5.dp).coerceAtLeast(0.dp)
        Column(
            modifier = Modifier.offset(y = top).widthIn(max = 403.dp).fillMaxWidth(0.884f)
                .dropShadow(shape, Shadow(radius = 18.dp, color = Color.Black.copy(alpha = 0.22f)))
                .clip(shape)
                .hazeEffect(state = hazeState, style = HazeStyle(
                    backgroundColor = Color(0xFFAEC8D5),
                    tint = HazeTint(Color.White.copy(alpha = 0.52f)),
                    blurRadius = 10.dp, noiseFactor = 0f
                ))
                .pointerInput(Unit) { awaitEachGesture { awaitFirstDown(requireUnconsumed = false) } }
                .padding(top = 35.dp, bottom = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(0.866f).selectableGroup()) {
                icons.forEachIndexed { index, icon ->
                    val active = index == selected
                    val zoom by animateFloatAsState(if (active) 1.1f else 1f, tween(130))
                    val painter = painterResource(icon)
                    Box(
                        Modifier.weight(1f).height(48.dp)
                            .selectable(active, onClick = { onSelect(index) }, role = Role.RadioButton,
                                interactionSource = remember { MutableInteractionSource() }, indication = null)
                            .semantics { contentDescription = "${speedLabels[index]}, ${lessonRates[index]}×" },
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Box(Modifier.padding(bottom = 4.dp).width(43.dp).height(33.dp).scale(zoom)) {
                            if (!active) {
                                Image(painter, null, Modifier.matchParentSize().offset(y = 1.dp),
                                    colorFilter = ColorFilter.tint(Color.White.copy(alpha = 0.94f)))
                                Image(painter, null, Modifier.matchParentSize().offset(y = (-0.7).dp),
                                    colorFilter = ColorFilter.tint(Color(0x5530404A)))
                            }
                            Image(painter, null, Modifier.matchParentSize(),
                                colorFilter = ColorFilter.tint(if (active) Color.Black else Color(0xFF71838B)))
                        }
                    }
                }
            }
            SpeedTrack(selected, onSelect)
        }
    }
}

@Composable
private fun SpeedTrack(selected: Int, onSelect: (Int) -> Unit) {
    val choose by rememberUpdatedState(onSelect)
    val fraction by animateFloatAsState(selected / 3f, tween(100))
    Canvas(
        Modifier.fillMaxWidth(0.76f).height(48.dp)
            .semantics {
                contentDescription = "Velocidad de voz"
                stateDescription = "${lessonRates[selected]}×"
                progressBarRangeInfo = ProgressBarRangeInfo(selected.toFloat(), 0f..3f, 2)
                setProgress { value ->
                    choose(value.roundToInt().coerceIn(0, 3))
                    true
                }
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val first = awaitFirstDown()
                    val width = size.width.toFloat().coerceAtLeast(1f)
                    fun selectAt(x: Float) {
                        choose(((x / width - 0.0725f) / 0.285f).roundToInt().coerceIn(0, 3))
                    }
                    first.consume()
                    selectAt(first.position.x)
                    while (true) {
                        val change = awaitPointerEvent().changes.firstOrNull { it.id == first.id } ?: break
                        selectAt(change.position.x)
                        change.consume()
                        if (!change.pressed) break
                    }
                }
            }
    ) {
        val h = 19.dp.toPx()
        val y = 1.dp.toPx()
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF607D8F), Color(0xFF7998AB),
                Color(0xFF7595A8), Color(0xFF688598)), startY = y, endY = y + h),
            topLeft = Offset(0f, y), size = Size(size.width, h),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(h / 2)
        )
        val point = Offset(size.width * (0.0725f + 0.855f * fraction), y + h / 2)
        drawCircle(Color(0x26344B5D), 9.dp.toPx(), point + Offset(0f, 1.dp.toPx()))
        drawCircle(Color(0xFFE39AAA), 8.9.dp.toPx(), point)
    }
}
