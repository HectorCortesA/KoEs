package com.hector.koes.View

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil3.compose.AsyncImage
import com.hector.koes.components.Calendar.HeatCalendar
import com.hector.koes.components.modal.SharedModal
import com.hector.koes.components.navbar.Navbar
import com.hector.koes.components.navbar.rememberNavbarScrollState
import com.hector.koes.components.share.rememberShareLauncher
import com.hector.koes.components.share.rememberShareTemplateCompositor
import com.hector.koes.resources.Res
import com.hector.koes.ui.theme.*
import com.hector.koes.util.PreferencesStorage
import com.hector.koes.viewModel.UserProgressManager
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.ExperimentalResourceApi

@OptIn(ExperimentalResourceApi::class)
@Composable
fun ScoreView(
    onNavigate: (String) -> Unit = {},
    showNavbar: Boolean = true
) {
    val isPreview = LocalInspectionMode.current
    var showShareModal by remember { mutableStateOf(false) }

    val streak by UserProgressManager.currentStreak.collectAsState()
    val wordsLearned by UserProgressManager.wordsLearnedCount.collectAsState()
    val dailyWordCounts by UserProgressManager.dailyWordCounts.collectAsState()

    val templateCompositor = rememberShareTemplateCompositor()
    val shareLauncher = rememberShareLauncher()
    val coroutineScope = rememberCoroutineScope()

    val navbarScrollState = rememberNavbarScrollState(
        collapseDistance = 100.dp
    )
    val hazeState = rememberHazeState()
    var isHolding by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(navbarScrollState.connection)
    ) {
        // Imagen peopleHappy.svg en la mera esquina izquierda abajo con sombra
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomStart
        ) {
            AsyncImage(
                model = Res.getUri("files/peopleHappy.svg"),
                contentDescription = "Mascota feliz",
                modifier = Modifier.fillMaxWidth(0.70f)
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(hazeState)
                .background(
                    MaterialTheme.colorScheme.background
                ),
            userScrollEnabled = !isHolding,
            contentPadding = PaddingValues(
                top = WindowInsets.statusBars
                    .asPaddingValues()
                    .calculateTopPadding() + 76.dp,
                bottom = 24.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    // Tarjeta Racha
                    Box(
                        modifier = Modifier
                            .width(145.dp)
                            .height(179.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(14.dp)
                            )
                    ) {
                        Text(
                            text = "Racha",
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 16.dp),
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Normal
                        )

                        Text(
                            text = streak.toString(),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 50.dp, end = 35.dp),
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Bold
                        )

                        if (!isPreview) {
                            AsyncImage(
                                model = Res.getUri("files/mask_fire.svg"),
                                contentDescription = "Racha",
                                modifier = Modifier
                                    .width(115.dp)
                                    .height(140.dp)
                                    .align(Alignment.BottomStart),
                                contentScale = ContentScale.FillBounds
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(40.dp))

                    // Tarjeta Palabras aprendidas
                    Box(
                        modifier = Modifier
                            .width(145.dp)
                            .height(179.dp)
                            .background(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = wordsLearned.toString(),
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 34.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Palabras aprendidas",
                                modifier = Modifier.padding(top = 10.dp),
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Normal,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Calendario
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 21.dp, vertical = 20.dp)
                ) {
                    HeatCalendar(
                        modifier = Modifier.fillMaxWidth(),
                        wordCounts = dailyWordCounts
                    )
                }

                // Botón glass para abrir cámara / compartir
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(111.dp)
                            .height(35.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(color = GlassBackground)
                            .border(
                                width = 1.dp,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        GlassGradientStart,
                                        GlassGradientEnd
                                    )
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                showShareModal = !showShareModal
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Compartir",
                            color = if (isSystemInDarkTheme()) Color.White else TextSecondary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))
            }
        }

        if (showNavbar) {
            Navbar(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 8.dp)
                    .zIndex(10f),
                scrollProgress = navbarScrollState.progress,
                hazeState = hazeState,
                activeOption = "score",
                onNavigate = onNavigate,
                onHoldChange = { holding ->
                    isHolding = holding
                }
            )
        }

        if (showShareModal) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { showShareModal = false },
                contentAlignment = Alignment.BottomCenter
            ) {
                Box(
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                ) {
                    SharedModal(
                        onCameraClick = {
                            showShareModal = false
                            onNavigate("cameraView")
                        },
                        onOptionAClick = {
                            showShareModal = false
                            coroutineScope.launch {
                                val rawName = PreferencesStorage.getUserName().ifEmpty { "Hector Cortes" }
                                val userName = rawName.substringBefore("android.graphics")
                                val imageBytes = templateCompositor(
                                    userName,
                                    wordsLearned,
                                    streak,
                                    dailyWordCounts
                                )
                                if (imageBytes != null) {
                                    shareLauncher("¡Mira mi avance en KoEs! 🇰🇷✨", imageBytes)
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Preview(
    showBackground = true,
    widthDp = 390,
    heightDp = 844
)
@Composable
fun ScorePreview() {
    ScoreView()
}
