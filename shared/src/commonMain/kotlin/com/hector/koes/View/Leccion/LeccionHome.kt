package com.hector.koes.View.Leccion

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.hector.koes.components.Background.PlantaInteractiva
import com.hector.koes.components.Background.WaterBackground
import com.hector.koes.components.navbar.Navbar
import com.hector.koes.components.navbar.rememberNavbarScrollState
import com.hector.koes.resources.Res
import com.hector.koes.resources.water_texture
import com.hector.koes.ui.theme.GlassBackground
import com.hector.koes.ui.theme.GlassBorderColorEnd
import com.hector.koes.ui.theme.GlassBorderColorStart
import com.hector.koes.database.KoEsDatabase
import com.hector.koes.database.createDriver
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import org.jetbrains.compose.resources.imageResource

internal data class PlantaLeccionData(
    val lessonNumber: Long,
    val topic: String
)

private val leccionesAlignments = listOf(
    Alignment.Start,
    Alignment.CenterHorizontally,
    Alignment.End,
    Alignment.CenterHorizontally
)

// Reutiliza el mismo nombre de archivo SQLite y el driver existente de KoEs.
internal object LeccionesDataSource {
    private val database by lazy { KoEsDatabase(createDriver()) }
    private val queries get() = database.lessonsQueries

    fun getTopics(): List<PlantaLeccionData> =
        queries.getLessonTopics().executeAsList().map { row ->
            PlantaLeccionData(row.lessonNumber, row.topic)
        }

    fun getQuestions(lessonNumber: Long): List<LessonQuestion> =
        queries.getQuestionsByLessonNumber(lessonNumber).executeAsList().map { row ->
            LessonQuestion(
                id = row.id.toInt(),
                question = row.question,
                instruction = row.instruction,
                words = Json.decodeFromString<List<String>>(row.words),
                correctAnswer = Json.decodeFromString<List<String>>(row.correctAnswer),
                suggestionSpanish = row.suggestionSpanish
            )
        }
}

@Composable
fun LeccionHome(
    onNavigate: (String) -> Unit = {},
    showNavbar: Boolean = true,
    onLessonSelected: (Long) -> Unit = { onNavigate("leccionesView") }
) {
    val navbarScrollState = rememberNavbarScrollState(
        collapseDistance = 100.dp
    )
    val hazeState = rememberHazeState()
    var isHolding by remember { mutableStateOf(false) }
    var leccionesPath by remember { mutableStateOf<List<PlantaLeccionData>>(emptyList()) }
    var selectedLesson by remember { mutableStateOf<PlantaLeccionData?>(null) }
    var expanded by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        try {
            leccionesPath = LeccionesDataSource.getTopics()
            selectedLesson = leccionesPath.firstOrNull()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            loadError = true
            println("Error cargando lecciones: ${e.message}")
        } finally {
            loading = false
        }
    }

    WaterScreen(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(navbarScrollState.connection)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(hazeState),
            userScrollEnabled = !isHolding,
            contentPadding = PaddingValues(
                top = WindowInsets.statusBars
                    .asPaddingValues()
                    .calculateTopPadding() + 76.dp,
                bottom = 40.dp,
                start = 21.dp,
                end = 21.dp
            )
        ) {
            // 1. Selector de Tema
            item {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Tema:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .width(310.dp)
                            .height(51.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(GlassBackground)
                            .border(
                                border = BorderStroke(
                                    width = 1.dp,
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            GlassBorderColorStart,
                                            GlassBorderColorEnd
                                        )
                                    )
                                ),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable(enabled = leccionesPath.isNotEmpty()) { expanded = true }
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedLesson?.let { "${it.topic} - Lección ${it.lessonNumber}" }
                                    ?: if (loading) "Cargando lecciones..." else "Sin lecciones",
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "▾",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            leccionesPath.forEachIndexed { index, lesson ->
                                DropdownMenuItem(
                                    text = { Text("${lesson.topic} - Lección ${lesson.lessonNumber}") },
                                    onClick = {
                                        selectedLesson = lesson
                                        expanded = false
                                        scope.launch { listState.animateScrollToItem(index + 1) }
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))
            }

            // 2. Ruta de Plantas Interactivas (Zigzag)
            items(leccionesPath.size) { index ->
                val node = leccionesPath[index]
                PlantaNodoItem(
                    title = "Lección ${node.lessonNumber}",
                    alignment = leccionesAlignments[index % leccionesAlignments.size],
                    onClick = {
                        selectedLesson = node
                        onLessonSelected(node.lessonNumber)
                    }
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            if (!loading && leccionesPath.isEmpty()) {
                item {
                    Text(
                        text = if (loadError) "No se pudieron cargar las lecciones."
                        else "No hay lecciones disponibles.",
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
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
                activeOption = "learn",
                onNavigate = onNavigate,
                onHoldChange = { holding ->
                    isHolding = holding
                }
            )
        }
    }
}

@Composable
private fun PlantaNodoItem(
    title: String,
    alignment: Alignment.Horizontal,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = if (alignment == Alignment.Start) 16.dp else 0.dp,
                end = if (alignment == Alignment.End) 16.dp else 0.dp
            ),
        horizontalAlignment = alignment
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PlantaInteractiva(onClick = onClick)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun WaterScreen(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit = {}
) {
    val texture = imageResource(
        Res.drawable.water_texture
    )

    WaterBackground(
        texture = texture,
        modifier = modifier.fillMaxSize(),
        intensity = 0.85f,
        speed = 0.69f,
        ambientMotion = true,
        meshResolution = 48,
        content = content
    )
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    widthDp = 402,
    heightDp = 874
)
@Composable
fun LeccionHomePreview() {
    LeccionHome(showNavbar = true)
}

