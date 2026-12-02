package com.hector.koes.components.navbar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import coil3.compose.AsyncImage
import com.hector.koes.resources.Res
import com.hector.koes.ui.theme.*
import kotlin.math.hypot

private val GlassBorder: Brush
    @Composable get() = Brush.verticalGradient(
        colors = listOf(
            GlassBorderColorStart,
            GlassBorderColorEnd
        )
    )

@Composable
private fun buttonBorder(alpha: Float): BorderStroke? {
    if (alpha <= 0f) return null
    return BorderStroke(
        1.dp,
        Brush.verticalGradient(
            listOf(
                GlassBorderColorStart.copy(alpha = GlassBorderColorStart.alpha * alpha),
                GlassBorderColorEnd.copy(alpha = GlassBorderColorEnd.alpha * alpha)
            )
        )
    )
}

/**
 * El scroll hacia arriba compacta la barra.
 * El regreso lento conserva la píldora; un fling hacia abajo la expande.
 */
@Stable
class NavbarScrollState internal constructor(
    private val collapseDistancePx: Float,
    private val expandVelocityPx: Float
) {
    var progress by mutableFloatStateOf(0f)
        private set

    val connection = object : NestedScrollConnection {
        override fun onPreScroll(
            available: Offset,
            source: NestedScrollSource
        ): Offset {
            // Contar cada desplazamiento una sola vez y únicamente
            // si procede del usuario, no de la inercia del scroll.
            if (source == NestedScrollSource.UserInput && available.y < 0f) {
                progress = (
                        progress - available.y / collapseDistancePx
                        ).coerceIn(0f, 1f)
            }

            // No consumir scroll: la pantalla se desplaza normalmente.
            return Offset.Zero
        }

        override suspend fun onPreFling(
            available: Velocity
        ): Velocity {
            // Solo un gesto rápido hacia abajo deshace la píldora.
            if (available.y >= expandVelocityPx) {
                progress = 0f
            }
            return Velocity.Zero
        }
    }

    fun reset() {
        progress = 0f
    }
}

@Composable
fun rememberNavbarScrollState(
    collapseDistance: Dp = 100.dp,
    expandVelocity: Dp = 1200.dp
): NavbarScrollState {
    val density = LocalDensity.current
    val distancePx = with(density) {
        collapseDistance.toPx().coerceAtLeast(1f)
    }
    // Umbral expresado en dp/s y convertido a px/s.
    val velocityPx = with(density) {
        expandVelocity.toPx().coerceAtLeast(1f)
    }

    return remember(distancePx, velocityPx) {
        NavbarScrollState(distancePx, velocityPx)
    }
}

@Composable
fun Navbar(
    modifier: Modifier = Modifier,
    onNavigate: (String) -> Unit = {},
    onHoldChange: (Boolean) -> Unit = {},
    activeOption: String = "dictionary",
    scrollProgress: Float = 0f,
    hazeState: HazeState? = null
) {
    // Suavizar la transición sin modificar la lógica del scroll.
    val progress by animateFloatAsState(
        targetValue = scrollProgress.coerceIn(0f, 1f),
        animationSpec = tween(180),
        label = "NavbarMorph"
    )
    val buttonSize = 50.dp - 6.dp * progress
    val iconSize = 26.dp - 3.dp * progress
    val individualBorder = 1f - progress
    val shadowElevation = 12.dp * progress
    val surfaceColor = MaterialTheme.colorScheme.surface
    val glassStyle = remember(surfaceColor, progress) {
        HazeStyle(
            backgroundColor = surfaceColor.copy(alpha = .15f),
            tints = listOf(HazeTint(surfaceColor.copy(alpha = 0.30f))),
            blurRadius = 7.dp * progress, // Valor provisional conservado.
            noiseFactor = 0.02f
        )
    }
    val capsuleBorder = Brush.verticalGradient(
        listOf(
            GlassBorderColorStart.copy(alpha = GlassBorderColorStart.alpha * progress),
            GlassBorderColorEnd.copy(alpha = GlassBorderColorEnd.alpha * progress)
        )
    )

    // El Box exterior puede ocupar todo el ancho; el interior solo mide la barra.
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        // No recortar este Box: la gota y las partículas salen de sus límites.
        Box(contentAlignment = Alignment.Center) {
            if (progress > 0f) {
                val glassModifier = if (hazeState != null) {
                    Modifier
                        .background(surfaceColor.copy(alpha = 0.85f * progress))
                        .hazeEffect(state = hazeState, style = glassStyle) {
                            alpha = 0.15f * progress
                        }
                } else {
                    // Fallback visual para Preview o pantallas sin hazeSource.
                    Modifier.background(surfaceColor.copy(alpha = 0.85f * progress))
                }
                // Sombra y glass en el fondo, sin recortar los botones ni partículas.
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .shadow(
                            elevation = shadowElevation,
                            shape = CircleShape,
                            clip = false,
                            ambientColor = Color.Black.copy(alpha = 0.18f * progress),
                            spotColor = Color.Black.copy(alpha = 0.30f * progress)
                        )
                        .clip(CircleShape)
                        .then(glassModifier)
                        .border(1.dp, capsuleBorder, CircleShape)
                )
            }

            Row(
                modifier = Modifier.padding(
                    horizontal = 6.dp * progress,
                    vertical = 2.dp * progress
                ),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DictionaryWaterButton(
                    activeOption = activeOption,
                    onNavigate = onNavigate,
                    onHoldChange = onHoldChange,
                    buttonSize = buttonSize,
                    iconSize = iconSize,
                    borderAlpha = individualBorder
                )

                NavButton(iconUri = "files/hg.svg", buttonSize = buttonSize,
                    iconSize = iconSize, borderAlpha = individualBorder) { onNavigate("hangul") }
                NavButton(iconUri = "files/favorite.svg", buttonSize = buttonSize,
                    iconSize = iconSize, borderAlpha = individualBorder) { onNavigate("favorite") }
                HomeWaterButton(
                    activeOption = activeOption,
                    onNavigate = onNavigate,
                    onHoldChange = onHoldChange,
                    buttonSize = buttonSize,
                    iconSize = iconSize,
                    borderAlpha = individualBorder
                )
                NavButton(iconUri = "files/score.svg", buttonSize = buttonSize,
                    iconSize = iconSize, borderAlpha = individualBorder) { onNavigate("score") }
                Spacer(Modifier.width(26.dp * (1f - progress)))
                NavButton(iconUri = "files/setting.svg", buttonSize = buttonSize,
                    iconSize = iconSize, borderAlpha = individualBorder) { onNavigate("settings") }
            }
        }
    }
}

@Composable
fun DictionaryWaterButton(
    activeOption: String = "dictionary",
    onNavigate: (String) -> Unit,
    onHoldChange: (Boolean) -> Unit = {},
    buttonSize: Dp = 50.dp,
    iconSize: Dp = 26.dp,
    borderAlpha: Float = 1f
) {
    var expanded by remember {
        mutableStateOf(false)
    }

    var selected by remember {
        mutableStateOf(false)
    }

    val learnActive = activeOption == "oracion"

    // El icono principal depende de la selección global.
    val mainIcon = if (learnActive) {
        "files/learn.svg"
    } else {
        "files/dicionary.svg"
    }

    val secondaryIcon = if (learnActive) {
        "files/dicionary.svg"
    } else {
        "files/learn.svg"
    }

    val mainRoute = if (learnActive) {
        "oracion"
    } else {
        "dictionary"
    }

    val secondaryRoute = if (learnActive) {
        "dictionary"
    } else {
        "oracion"
    }

    val navigateState by rememberUpdatedState(onNavigate)
    val holdState by rememberUpdatedState(onHoldChange)
    val mainRouteState by rememberUpdatedState(mainRoute)
    val secondaryRouteState by rememberUpdatedState(secondaryRoute)

    val density = LocalDensity.current
    val configuration = LocalViewConfiguration.current

    val buttonPx by rememberUpdatedState(with(density) { buttonSize.toPx() })
    val optionCenterPx by rememberUpdatedState(with(density) { (64.dp + buttonSize / 2f).toPx() })
    val optionRadiusPx by rememberUpdatedState(with(density) { (buttonSize / 2f).toPx() })

    val selectionProgress by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(150),
        label = "WaterSelection"
    )

    val dropProgress by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = tween(320),
        label = "WaterDropPosition"
    )

    Box(
        modifier = Modifier.size(buttonSize),
        contentAlignment = Alignment.TopCenter
    ) {

        // Partículas que salen continuamente durante la pulsación.
        WaterParticles(
            active = expanded,
            modifier = Modifier.align(Alignment.Center)
        )

        // BOTÓN SECUNDARIO
        // AnimatedVisibility evita que quede visible en reposo.
        AnimatedVisibility(
            visible = expanded,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 64.dp * dropProgress),
            enter = fadeIn(
                animationSpec = tween(240)
            ) + scaleIn(
                initialScale = 0.25f,
                animationSpec = tween(320)
            ),
            exit = fadeOut(
                animationSpec = tween(150)
            ) + scaleOut(
                targetScale = 0.25f,
                animationSpec = tween(200)
            )
        ) {
            Surface(
                modifier = Modifier.size(buttonSize),
                shape = CircleShape,
                color = CardDictionaryBackgroundColor.copy(
                    alpha = 0.25f + 0.75f * selectionProgress
                ),
                border = BorderStroke(
                    width = 1.dp,
                    brush = GlassBorder
                ),
                shadowElevation = if (selected) 6.dp else 0.dp
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    key(secondaryIcon) {
                        AsyncImage(
                            model = Res.getUri(secondaryIcon),
                            contentDescription = "Opción secundaria",
                            modifier = Modifier.size(iconSize),
                            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onBackground)
                        )
                    }
                }
            }
        }

        // BOTÓN PRINCIPAL
        Surface(
            modifier = Modifier
                .size(buttonSize)
                .clip(CircleShape)
                .pointerInput(
                    configuration.longPressTimeoutMillis
                ) {
                    awaitEachGesture {
                        val down = awaitFirstDown()

                        var quickTap = false
                        var cancelled = false

                        val completedBeforeHold = withTimeoutOrNull(
                            configuration.longPressTimeoutMillis
                        ) {
                            var finished = false

                            while (!finished) {
                                val event = awaitPointerEvent()

                                val change = event.changes
                                    .firstOrNull { it.id == down.id }

                                if (change == null) {
                                    cancelled = true
                                    finished = true
                                } else if (!change.pressed) {
                                    quickTap = !change.isConsumed
                                    finished = true
                                    change.consume()
                                } else {
                                    val dx =
                                        change.position.x - down.position.x
                                    val dy =
                                        change.position.y - down.position.y

                                    val distance = hypot(dx, dy)

                                    if (
                                        change.isConsumed ||
                                        distance > viewConfiguration.touchSlop
                                    ) {
                                        cancelled = true
                                        finished = true
                                    }
                                }
                            }

                            true
                        }

                        if (completedBeforeHold == true) {
                            if (quickTap && !cancelled) {
                                navigateState(mainRouteState)
                            }
                        } else {
                            // Pulsación prolongada.
                            expanded = true
                            selected = false
                            holdState(true)

                            var activateSecondary = false
                            var fingerDown = true

                            try {
                                while (fingerDown) {
                                    val event = awaitPointerEvent()

                                    val change = event.changes
                                        .firstOrNull { it.id == down.id }

                                    if (change == null) {
                                        fingerDown = false
                                    } else {
                                        val dx =
                                            change.position.x -
                                                    buttonPx / 2f

                                        val dy =
                                            change.position.y -
                                                    optionCenterPx

                                        // Detecta el círculo de la gota.
                                        selected =
                                            hypot(dx, dy) <= optionRadiusPx &&
                                                    dropProgress >= 0.8f

                                        if (!change.pressed) {
                                            activateSecondary =
                                                selected && !change.isConsumed

                                            fingerDown = false
                                        }

                                        change.consume()
                                    }
                                }
                            } finally {
                                expanded = false
                                selected = false
                                holdState(false)
                            }

                            if (activateSecondary) {
                                navigateState(secondaryRouteState)
                            }
                        }
                    }
                },
            shape = CircleShape,
            color = if (expanded) {
                NavbarWaterActiveGlowColor
            } else {
                Color.Transparent
            },
            border = buttonBorder(if (expanded) 1f else borderAlpha)
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                // Fuerza a Compose a actualizar el SVG
                // cuando cambie la opción principal.
                key(mainIcon) {
                    AsyncImage(
                        model = Res.getUri(mainIcon),
                        contentDescription = if (learnActive) {
                            "Learn"
                        } else {
                            "Diccionario"
                        },
                        modifier = Modifier.size(iconSize),
                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onBackground)
                    )
                }
            }
        }
    }
}

@Composable
fun HomeWaterButton(
    activeOption: String = "home",
    onNavigate: (String) -> Unit,
    onHoldChange: (Boolean) -> Unit = {},
    buttonSize: Dp = 50.dp,
    iconSize: Dp = 26.dp,
    borderAlpha: Float = 1f
) {
    var expanded by remember {
        mutableStateOf(false)
    }

    var selected by remember {
        mutableStateOf(false)
    }

    val leccionActive = activeOption == "leccionHome"

    val mainIcon = if (leccionActive) {
        "files/learn.svg"
    } else {
        "files/home.svg"
    }

    val secondaryIcon = if (leccionActive) {
        "files/home.svg"
    } else {
        "files/learn.svg"
    }

    val mainRoute = if (leccionActive) {
        "leccionHome"
    } else {
        "home"
    }

    val secondaryRoute = if (leccionActive) {
        "home"
    } else {
        "leccionHome"
    }

    val navigateState by rememberUpdatedState(onNavigate)
    val holdState by rememberUpdatedState(onHoldChange)
    val mainRouteState by rememberUpdatedState(mainRoute)
    val secondaryRouteState by rememberUpdatedState(secondaryRoute)

    val density = LocalDensity.current
    val configuration = LocalViewConfiguration.current

    val buttonPx by rememberUpdatedState(with(density) { buttonSize.toPx() })
    val optionCenterPx by rememberUpdatedState(with(density) { (64.dp + buttonSize / 2f).toPx() })
    val optionRadiusPx by rememberUpdatedState(with(density) { (buttonSize / 2f).toPx() })

    val selectionProgress by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(150),
        label = "WaterSelectionHome"
    )

    val dropProgress by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = tween(320),
        label = "WaterDropPositionHome"
    )

    Box(
        modifier = Modifier.size(buttonSize),
        contentAlignment = Alignment.TopCenter
    ) {

        // Partículas que salen continuamente durante la pulsación.
        WaterParticles(
            active = expanded,
            modifier = Modifier.align(Alignment.Center)
        )

        // BOTÓN SECUNDARIO
        AnimatedVisibility(
            visible = expanded,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 64.dp * dropProgress),
            enter = fadeIn(
                animationSpec = tween(240)
            ) + scaleIn(
                initialScale = 0.25f,
                animationSpec = tween(320)
            ),
            exit = fadeOut(
                animationSpec = tween(150)
            ) + scaleOut(
                targetScale = 0.25f,
                animationSpec = tween(200)
            )
        ) {
            Surface(
                modifier = Modifier.size(buttonSize),
                shape = CircleShape,
                color = CardDictionaryBackgroundColor.copy(
                    alpha = 0.25f + 0.75f * selectionProgress
                ),
                border = BorderStroke(
                    width = 1.dp,
                    brush = GlassBorder
                ),
                shadowElevation = if (selected) 6.dp else 0.dp
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    key(secondaryIcon) {
                        AsyncImage(
                            model = Res.getUri(secondaryIcon),
                            contentDescription = "Opción secundaria",
                            modifier = Modifier.size(iconSize),
                            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onBackground)
                        )
                    }
                }
            }
        }

        // BOTÓN PRINCIPAL
        Surface(
            modifier = Modifier
                .size(buttonSize)
                .clip(CircleShape)
                .pointerInput(
                    configuration.longPressTimeoutMillis
                ) {
                    awaitEachGesture {
                        val down = awaitFirstDown()

                        var quickTap = false
                        var cancelled = false

                        val completedBeforeHold = withTimeoutOrNull(
                            configuration.longPressTimeoutMillis
                        ) {
                            var finished = false

                            while (!finished) {
                                val event = awaitPointerEvent()

                                val change = event.changes
                                    .firstOrNull { it.id == down.id }

                                if (change == null) {
                                    cancelled = true
                                    finished = true
                                } else if (!change.pressed) {
                                    quickTap = !change.isConsumed
                                    finished = true
                                    change.consume()
                                } else {
                                    val dx =
                                        change.position.x - down.position.x
                                    val dy =
                                        change.position.y - down.position.y

                                    val distance = hypot(dx, dy)

                                    if (
                                        change.isConsumed ||
                                        distance > viewConfiguration.touchSlop
                                    ) {
                                        cancelled = true
                                        finished = true
                                    }
                                }
                            }

                            true
                        }

                        if (completedBeforeHold == true) {
                            if (quickTap && !cancelled) {
                                navigateState(mainRouteState)
                            }
                        } else {
                            // Pulsación prolongada.
                            expanded = true
                            selected = false
                            holdState(true)

                            var activateSecondary = false
                            var fingerDown = true

                            try {
                                while (fingerDown) {
                                    val event = awaitPointerEvent()

                                    val change = event.changes
                                        .firstOrNull { it.id == down.id }

                                    if (change == null) {
                                        fingerDown = false
                                    } else {
                                        val dx =
                                            change.position.x -
                                                    buttonPx / 2f

                                        val dy =
                                            change.position.y -
                                                    optionCenterPx

                                        selected =
                                            hypot(dx, dy) <= optionRadiusPx &&
                                                    dropProgress >= 0.8f

                                        if (!change.pressed) {
                                            activateSecondary =
                                                selected && !change.isConsumed

                                            fingerDown = false
                                        }

                                        change.consume()
                                    }
                                }
                            } finally {
                                expanded = false
                                selected = false
                                holdState(false)
                            }

                            if (activateSecondary) {
                                navigateState(secondaryRouteState)
                            }
                        }
                    }
                },
            shape = CircleShape,
            color = if (expanded) {
                NavbarWaterActiveGlowColor
            } else {
                Color.Transparent
            },
            border = buttonBorder(if (expanded) 1f else borderAlpha)
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                key(mainIcon) {
                    AsyncImage(
                        model = Res.getUri(mainIcon),
                        contentDescription = if (leccionActive) {
                            "Lección Home"
                        } else {
                            "Home"
                        },
                        modifier = Modifier.size(iconSize),
                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onBackground)
                    )
                }
            }
        }
    }
}

@Composable
fun NavButton(
    text: String? = null,
    iconUri: String? = null,
    buttonSize: Dp = 50.dp,
    iconSize: Dp = 26.dp,
    borderAlpha: Float = 1f,
    onClick: () -> Unit = {}
) {
    Surface(
        modifier = Modifier
            .size(buttonSize)
            .clip(CircleShape)
            .clickable { onClick() },
        shape = CircleShape,
        color = Color.Transparent,
        border = buttonBorder(borderAlpha)
    ) {
        Box(
            contentAlignment = Alignment.Center
        ) {
            if (iconUri != null) {
                AsyncImage(
                    model = Res.getUri(iconUri),
                    contentDescription = null,
                    modifier = Modifier.size(iconSize),
                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onBackground)
                )
            } else if (text != null) {
                Text(
                    text = text,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Preview(
    showBackground = true,
    widthDp = 400,
    heightDp = 180
)
@Composable
fun NavbarDictionaryPreview() {
    Navbar(activeOption = "dictionary")
}

@Preview(
    showBackground = true,
    widthDp = 400,
    heightDp = 180
)
@Composable
fun NavbarLearnPreview() {
    Navbar(activeOption = "oracion")
}

@Preview(showBackground = true, widthDp = 400, heightDp = 180)
@Composable
fun NavbarCompactPreview() {
    Navbar(scrollProgress = 1f)
}

@Preview(showBackground = true, widthDp = 400, heightDp = 180)
@Composable
fun NavbarMorphPreview() {
    Navbar(scrollProgress = 0.5f)
}

