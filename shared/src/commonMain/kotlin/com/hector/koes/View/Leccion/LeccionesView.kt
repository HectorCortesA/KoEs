package com.hector.koes.View.Leccion

import androidx.compose.runtime.saveable.rememberSaveable
import com.hector.koes.speech.rememberLessonSpeech

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import androidx.compose.ui.zIndex
import com.example.sakura.ui.components.ResponsiveWindSakuraProgressBar
import com.hector.koes.resources.Res
import com.hector.koes.resources.childwalk
import com.hector.koes.resources.flag_01
import com.hector.koes.resources.flag_02
import com.hector.koes.resources.flag_03
import com.hector.koes.resources.flag_04
import com.hector.koes.resources.flag_05
import com.hector.koes.resources.flag_06
import com.hector.koes.resources.flag_07
import com.hector.koes.resources.flag_08
import com.hector.koes.resources.frame_01
import com.hector.koes.resources.frame_02
import com.hector.koes.resources.frame_03
import com.hector.koes.resources.frame_04
import com.hector.koes.resources.frame_05
import com.hector.koes.resources.frame_06
import com.hector.koes.resources.frame_07
import com.hector.koes.resources.frame_08
import com.hector.koes.resources.frame_09
import com.hector.koes.resources.frame_10
import com.hector.koes.resources.frame_11
import com.hector.koes.resources.frame_12
import com.hector.koes.resources.frame_13
import com.hector.koes.resources.frame_14
import com.hector.koes.resources.frame_15
import com.hector.koes.resources.frame_16
import com.hector.koes.resources.soundicon
import coil3.compose.AsyncImage
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import kotlin.math.roundToInt
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.hazeEffect

private val Background = Color(0xFFAEC8D5)
private val WordBorder = Color(0xFF809BA3).copy(alpha = 0.55f)
private val WordShape = RoundedCornerShape(10.dp)
private val BankWordColor = Color(0xFFE3E9EC)
private val BankWordShadow = Shadow(
    radius = 10.dp,
    color = Color.Black.copy(alpha = 0.25f),
    spread = 0.dp,
    offset = DpOffset(0.dp, 0.dp)
)
private val SpeechGlass = Color(0xFFD9D9D9).copy(alpha = 0.20f)
private val Ink = Color(0xFF344B5D)
private val Line = Color(0xFF809BA3)
private val Glass = Color.White.copy(alpha = 0.13f)
private val Rim = Color.White.copy(alpha = 0.70f)
private val ModalCardShape = RoundedCornerShape(41.dp)
private val ModalButtonShape = RoundedCornerShape(20.dp)
private val ModalCardColor = Color(0x80FFFFFF)
private val ModalButtonColor = Color(0xFFB2CBD9)
private val ModalCardShadow = Shadow(
    radius = 20.dp,
    color = Color.Black.copy(alpha = 0.25f),
    spread = 0.dp,
    offset = DpOffset(0.dp, 0.dp)
)
private val ModalButtonShadow = Shadow(
    radius = 10.dp,
    color = Color.Black.copy(alpha = 0.25f),
    spread = 0.dp,
    offset = DpOffset(0.dp, 0.dp)
)

data class LessonQuestion(
    val id: Int,
    val question: String,
    val instruction: String,
    val words: List<String>,
    val correctAnswer: List<String>,
    val suggestionSpanish: String? = null
)

private data class LessonWord(val id: Int, val text: String)
private data class DraggingWord(
    val word: LessonWord,
    val position: Offset,
    val touchOffset: Offset,
    val size: IntSize
)
private enum class Validation { IDLE, CORRECT, INCORRECT }
private enum class LessonModalType { NONE, EXCELLENT, ACHIEVED, RETRY }

object LessonMockData {
    val questions = listOf(
        LessonQuestion(
            1,
            "¿Cómo se dice «Yo como arroz»?",
            "Ordena las palabras en coreano",
            listOf("먹어요", "저는", "학교에", "밥을", "가요", "오늘", "물을", "친구", "좋아요"),
            listOf("저는", "밥을", "먹어요"),
            suggestionSpanish = "Yo como arroz"
        ),
        LessonQuestion(
            2,
            "¿Cómo se dice «Voy a la escuela»?",
            "Completa la oración",
            listOf("학교에", "먹어요", "저는", "가요", "사과", "물을", "오늘", "책을", "친구"),
            listOf("저는", "학교에", "가요"),
            suggestionSpanish = "Voy a la escuela"
        ),
        LessonQuestion(
            3,
            "¿Cómo se dice «Bebo agua»?",
            "Ordena las palabras",
            listOf("마셔요", "책을", "저는", "학교에", "물을", "먹어요", "오늘", "사과", "가요"),
            listOf("저는", "물을", "마셔요"),
            suggestionSpanish = "Bebo agua"
        ),
        LessonQuestion(
            4,
            "¿Cómo se dice «Leo un libro»?",
            "Construye la oración",
            listOf("읽어요", "친구", "책을", "저는", "학교에", "가요", "물을", "오늘", "먹어요"),
            listOf("저는", "책을", "읽어요"),
            suggestionSpanish = "Leo un libro"
        ),
        LessonQuestion(
            5,
            "¿Cómo se dice «Como una manzana»?",
            "Completa la última oración",
            listOf("사과를", "저는", "가요", "물을", "학교에", "먹어요", "책을", "오늘", "친구"),
            listOf("저는", "사과를", "먹어요"),
            suggestionSpanish = "Como una manzana"
        )
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LeccionesView(
    modifier: Modifier = Modifier,
    questions: List<LessonQuestion> = LessonMockData.questions,
    onClose: () -> Unit = {},
    onSpeak: ((String) -> Unit)? = null,
    onCompleted: () -> Unit = {},
    speechIsPlaying: Boolean? = null,
    characterContent: (@Composable () -> Unit)? = null,
    modalFrameDurationMillis: Long = 150L
) {
    if (questions.isEmpty()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No hay lecciones disponibles")
        }
        return
    }

    require(questions.all { it.words.size in 1..9 && it.correctAnswer.isNotEmpty() })

    var currentIndex by remember(questions) { mutableIntStateOf(0) }
    var completed by remember(questions) { mutableIntStateOf(0) }
    var finished by remember(questions) { mutableStateOf(false) }
    var activeModal by remember(questions) { mutableStateOf(LessonModalType.NONE) }

    val question = questions[currentIndex]
    val speech = rememberLessonSpeech()
    var speedIndex by rememberSaveable { mutableIntStateOf(2) }
    var showSpeed by remember(questions, currentIndex) { mutableStateOf(false) }
    var characterPlaybackId by remember(questions, currentIndex) { mutableIntStateOf(0) }
    var showSuggestionSpanish by remember(questions, currentIndex) { mutableStateOf(false) }

    val words = remember(questions, currentIndex) {
        question.words.mapIndexed { index, text -> LessonWord(index, text) }
    }
    val selected = remember(questions, currentIndex) { mutableStateListOf<LessonWord>() }
    var dragging by remember(questions, currentIndex) { mutableStateOf<DraggingWord?>(null) }
    var validation by remember(questions, currentIndex) { mutableStateOf(Validation.IDLE) }
    var answerBounds by remember { mutableStateOf(Rect.Zero) }
    var bankBounds by remember { mutableStateOf(Rect.Zero) }
    var rootPosition by remember { mutableStateOf(Offset.Zero) }

    val enabled = !finished && activeModal == LessonModalType.NONE && validation == Validation.IDLE &&
            selected.size < question.correctAnswer.size
    val completedCallback by rememberUpdatedState(onCompleted)

    fun select(word: LessonWord) {
        if (enabled && selected.none { it.id == word.id }) selected.add(word)
    }

    fun proceedAfterExcellent() {
        activeModal = LessonModalType.NONE
        validation = Validation.IDLE
        selected.clear()
        if (currentIndex < questions.lastIndex) {
            currentIndex++
        }
    }

    fun retryAfterIncorrect() {
        if (activeModal != LessonModalType.RETRY) return
        // Las palabras regresan al banco sin cambiar de pregunta ni progreso.
        dragging = null
        selected.clear()
        showSuggestionSpanish = false
        validation = Validation.IDLE
        activeModal = LessonModalType.NONE
    }

    fun finishLesson() {
        activeModal = LessonModalType.NONE
        finished = true
        completedCallback()
    }

    LaunchedEffect(questions, currentIndex, selected.toList(), activeModal) {
        if (finished || activeModal != LessonModalType.NONE || selected.size != question.correctAnswer.size) {
            return@LaunchedEffect
        }

        if (selected.map { it.text } == question.correctAnswer) {
            validation = Validation.CORRECT
            completed = currentIndex + 1
            delay(300)
            activeModal = if (currentIndex < questions.lastIndex) {
                LessonModalType.EXCELLENT
            } else {
                LessonModalType.ACHIEVED
            }
        } else {
            validation = Validation.INCORRECT
            showSpeed = false
            showSuggestionSpanish = false
            activeModal = LessonModalType.RETRY
        }
    }

    val hazeState = remember { HazeState() }

    Box(modifier = modifier.fillMaxSize()) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = hazeState)
                .background(Background)
                .onGloballyPositioned { rootPosition = it.positionInRoot() }
        ) {
            val w = maxWidth
            val h = maxHeight
            val density = LocalDensity.current

            Row(
                Modifier.offset(x = w * 0.065f, y = h * 0.074f)
                    .width(w * 0.88f)
                    .height(h * 0.05f),
                horizontalArrangement = Arrangement.spacedBy(w * 0.025f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ResponsiveWindSakuraProgressBar(
                    progress = completed.toFloat() / questions.size,
                    modifier = Modifier.weight(1f).height(h * 0.029f)
                )
                GlassTextButton("×", "Cerrar lección", w * 0.105f, onClick = onClose)
            }

            if (!finished) {
                Box(
                    Modifier.offset(x = w * 0.075f, y = h * 0.155f)
                        .width(w * 0.235f)
                        .height(h * 0.12f),
                    contentAlignment = Alignment.Center
                ) {
                    if (characterContent != null) {
                        characterContent()
                    } else {
                        LessonCharacterAnimation(
                            playbackId = characterPlaybackId,
                            speechIsPlaying = if (onSpeak == null) speech.isPlaying else speechIsPlaying,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                val bubbleShape = RoundedCornerShape(
                    topStart = 27.dp,
                    topEnd = 27.dp,
                    bottomEnd = 27.dp,
                    bottomStart = 0.dp
                )

                // Globo de texto principal
                Box(
                    Modifier.offset(x = w * 0.36f, y = h * 0.17f)
                        .width(w * 0.56f)
                        .height(h * 0.10f)
                        .clip(bubbleShape)
                        .background(SpeechGlass)
                        .border(1.dp, Rim, bubbleShape)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (showSuggestionSpanish && !question.suggestionSpanish.isNullOrEmpty()) {
                            question.suggestionSpanish
                        } else {
                            question.question
                        },
                        color = Ink,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center
                    )
                }

                // Botón glass de Exclamación (!) a la izquierda superior del contenedor
                Box(Modifier.offset(x = w * 0.325f, y = h * 0.152f)) {
                    GlassTooltipButton(
                        symbol = "!",
                        description = "Ver sugerencia en español",
                        width = 34.dp,
                        height = 34.dp,
                        onPressStateChange = { isPressed ->
                            showSuggestionSpanish = isPressed
                        }
                    )
                }

                // Botón de audio a la derecha del contenedor
                Box(Modifier.offset(x = w * 0.85f, y = h * 0.158f)) {
                    GlassImageButton(
                        drawable = Res.drawable.soundicon,
                        description = "Pronunciar en coreano",
                        width = 36.dp,
                        height = 35.dp,
                        onLongClick = {
                            if (validation == Validation.IDLE && dragging == null) showSpeed = true
                        }
                    ) {
                        characterPlaybackId++
                        onSpeak?.invoke(question.question) ?: speech.speak(question.question, lessonRates[speedIndex])
                    }
                }

                val answerShape = RoundedCornerShape(28.dp)
                BoxWithConstraints(
                    Modifier.offset(x = w * 0.053f, y = h * 0.318f)
                        .width(w * 0.89f)
                        .height(h * 0.247f)
                        .clip(answerShape)
                        .background(Glass)
                        .border(1.dp, Rim, answerShape)
                        .onGloballyPositioned { answerBounds = it.boundsInRoot() }
                        .padding(horizontal = w * 0.05f)
                ) {
                    val areaHeight = maxHeight
                    listOf(0.32f, 0.56f, 0.80f).forEach { fraction ->
                        Box(
                            Modifier.offset(y = areaHeight * fraction)
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(Line)
                        )
                    }
                    FlowRow(
                        Modifier.fillMaxWidth().padding(top = areaHeight * 0.08f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Durante el modal de error solo quedan visibles las líneas del contenedor.
                        val visibleWords = if (activeModal == LessonModalType.RETRY) emptyList() else selected
                        visibleWords.forEach { word ->
                            key(word.id) {
                                WordCard(
                                    word.text,
                                    Modifier.widthIn(min = 56.dp)
                                        .height((areaHeight * 0.21f).coerceAtMost(42.dp))
                                        .clickable(
                                            enabled = validation == Validation.IDLE && activeModal == LessonModalType.NONE,
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) { selected.remove(word) }
                                )
                            }
                        }
                    }
                }

                LessonWordBank(
                    modifier = Modifier.align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .height(h * 0.31f)
                        .onGloballyPositioned { bankBounds = it.boundsInRoot() },
                    words = words,
                    selectedWords = selected,
                    draggingWordId = dragging?.word?.id,
                    enabled = enabled,
                    onTap = { select(it) },
                    onDragStart = { word, position, touch, size ->
                        dragging = DraggingWord(word, position, touch, size)
                    },
                    onDrag = { amount ->
                        dragging = dragging?.let { it.copy(position = it.position + amount) }
                    },
                    onDragEnd = {
                        dragging?.let {
                            if (answerBounds.contains(it.position)) select(it.word)
                        }
                        dragging = null
                    },
                    onDragCancel = { dragging = null }
                )
            }

            dragging?.let { drag ->
                val topLeft = drag.position - drag.touchOffset
                val point = topLeft - rootPosition
                val center = topLeft + Offset(drag.size.width / 2f, drag.size.height / 2f)
                val insideBank = bankBounds.contains(center)
                WordCard(
                    text = drag.word.text,
                    modifier = Modifier.offset {
                        IntOffset(point.x.roundToInt(), point.y.roundToInt())
                    }.size(
                        with(density) { drag.size.width.toDp() },
                        with(density) { drag.size.height.toDp() }
                    ).zIndex(10f),
                    inBank = insideBank
                )
            }

        }

        // Barra de navegación nativa inferior en color blanco (exclusivo de LeccionesView)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsBottomHeight(WindowInsets.navigationBars)
                .background(Color.White)
                .zIndex(20f)
        )

        if (showSpeed && activeModal == LessonModalType.NONE) {
            SpeechSpeedModal(hazeState, speedIndex, { speedIndex = it }, { showSpeed = false })
        }
        when (activeModal) {
            LessonModalType.RETRY -> LessonRetryModal(onDismiss = ::retryAfterIncorrect)
            LessonModalType.EXCELLENT, LessonModalType.ACHIEVED -> LessonResultModal(
                hazeState = hazeState,
                type = activeModal,
                frameDurationMillis = modalFrameDurationMillis,
                onButtonClick = {
                    when (activeModal) {
                        LessonModalType.EXCELLENT -> proceedAfterExcellent()
                        LessonModalType.ACHIEVED -> finishLesson()
                        LessonModalType.NONE, LessonModalType.RETRY -> Unit
                    }
                }
            )
            LessonModalType.NONE -> Unit
        }
    }
}

private val lessonCharacterFrames = listOf(
    Res.drawable.frame_01,
    Res.drawable.frame_02,
    Res.drawable.frame_03,
    Res.drawable.frame_04,
    Res.drawable.frame_05,
    Res.drawable.frame_06,
    Res.drawable.frame_07,
    Res.drawable.frame_08,
    Res.drawable.frame_09,
    Res.drawable.frame_10,
    Res.drawable.frame_11,
    Res.drawable.frame_12,
    Res.drawable.frame_13,
    Res.drawable.frame_14,
    Res.drawable.frame_15,
    Res.drawable.frame_16
)

private val flagFrames = listOf(
    Res.drawable.flag_01,
    Res.drawable.flag_02,
    Res.drawable.flag_03,
    Res.drawable.flag_04,
    Res.drawable.flag_05,
    Res.drawable.flag_06,
    Res.drawable.flag_07,
    Res.drawable.flag_08
)

@Composable
private fun LessonCharacterAnimation(
    playbackId: Int,
    speechIsPlaying: Boolean?,
    modifier: Modifier = Modifier,
    frameDurationMillis: Long = 150L
) {
    var frameIndex by remember { mutableIntStateOf(0) }
    val painters = lessonCharacterFrames.map { painterResource(it) }

    LaunchedEffect(playbackId, speechIsPlaying, frameDurationMillis) {
        frameIndex = 0
        if (playbackId == 0 || speechIsPlaying == false) return@LaunchedEffect
        do {
            for (index in painters.indices) {
                frameIndex = index
                delay(frameDurationMillis.coerceAtLeast(1L))
            }
        } while (speechIsPlaying == true)
        frameIndex = 0
    }

    Image(
        painter = painters[frameIndex],
        contentDescription = "Personaje de la lección",
        modifier = modifier,
        contentScale = ContentScale.Fit
    )
}

/**
 * Modal de error sobre el contenedor de respuesta. No revela la solución.
 * La capa ocupa la pantalla completa y recibe todos los toques de reintento.
 */
@Composable
private fun LessonRetryModal(onDismiss: () -> Unit) {
    // getUri() puede lanzar MissingResourceException antes de que Coil se inicie.
    // Buscar ambas ubicaciones evita que la composición se cierre por un SVG ausente.
    val svgUri = remember {
        listOf("files/modal_retry.svg", "drawable/modal_retry.svg")
            .firstNotNullOfOrNull { path ->
                runCatching { Res.getUri(path) }.getOrNull()
            }
    }
    val scale = remember { Animatable(0.10f) }
    // Si no existe el SVG, mostramos inmediatamente el modal de texto de respaldo.
    var imageReady by remember(svgUri) { mutableStateOf(svgUri == null) }
    var imageFailed by remember(svgUri) { mutableStateOf(svgUri == null) }
    var closing by remember { mutableStateOf(false) }
    val latestOnDismiss by rememberUpdatedState(onDismiss)
    val requestClose: () -> Unit = { closing = true }
    val readyOrClosing = imageReady || closing

    LaunchedEffect(closing, readyOrClosing) {
        if (closing) {
            // Se encoge en el mismo punto; hasta entonces se bloquean los toques.
            scale.animateTo(
                targetValue = 0f,
                animationSpec = tween(
                    durationMillis = 240,
                    easing = FastOutLinearInEasing
                )
            )
            latestOnDismiss()
        } else if (imageReady) {
            // Espera a que el SVG esté listo: 10 % a 100 %, con rebote suave.
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.72f,
                    stiffness = Spring.StiffnessMediumLow,
                    visibilityThreshold = 0.001f
                )
            )
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(30f)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClickLabel = "Volver a intentar",
                onClick = requestClose
            )
    ) {
        val w = maxWidth
        val h = maxHeight

        // Mismas proporciones y posición que el contenedor de respuesta.
        BoxWithConstraints(
            modifier = Modifier
                .offset(x = w * 0.053f, y = h * 0.318f)
                .width(w * 0.89f)
                .height(h * 0.247f)
                .graphicsLayer {
                    // El centro de la tarjeta no cambia; también se escala la X.
                    scaleX = scale.value
                    scaleY = scale.value
                    alpha = if (imageReady) (scale.value / 0.18f).coerceIn(0f, 1f) else 0f
                },
            contentAlignment = Alignment.Center
        ) {
            val areaWidth = maxWidth
            val areaHeight = maxHeight
            val closeSize = (w * 0.09f).coerceIn(36.dp, 52.dp)

            if (imageFailed) {
                // Si el archivo no se empaquetó, evita un modal vacío.
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.90f)
                        .fillMaxHeight(0.82f)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color.White)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Inténtalo de nuevo",
                        color = Color(0xFFFF5353),
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                AsyncImage(
                    model = svgUri,
                    contentDescription = "Inténtalo de nuevo",
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .fillMaxHeight(0.98f),
                    contentScale = ContentScale.Fit,
                    onSuccess = { imageReady = true },
                    onError = {
                        imageFailed = true
                        imageReady = true
                    }
                )
            }

            // X glass superpuesta sobre la parte superior derecha del letrero.
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(
                        x = areaWidth * 0.91f - closeSize / 2,
                        y = areaHeight * 0.30f - closeSize / 2
                    )
                    .size(closeSize)
                    .clip(CircleShape)
                    .background(Color(0xFFB2CBD9).copy(alpha = 0.65f))
                    .border(1.dp, Rim, CircleShape)
                    .semantics { contentDescription = "Cerrar y volver a intentar" }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = requestClose
                    ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.size(closeSize * 0.43f)) {
                    val stroke = 2.dp.toPx()
                    drawLine(
                        color = Ink,
                        start = Offset.Zero,
                        end = Offset(size.width, size.height),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Ink,
                        start = Offset(size.width, 0f),
                        end = Offset(0f, size.height),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

@Composable
private fun LessonResultModal(
    hazeState: HazeState,
    type: LessonModalType,
    frameDurationMillis: Long,
    onButtonClick: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize()
            .zIndex(30f),
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.matchParentSize().pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    awaitPointerEvent().changes.forEach { it.consume() }
                }
            }
        })
        Column(
            modifier = Modifier
                .dropShadow(shape = ModalCardShape, shadow = ModalCardShadow)
                .width(356.dp)
                .height(408.dp)
                .clip(ModalCardShape)
                .hazeEffect(
                    state = hazeState,
                    style = HazeStyle(
                        backgroundColor = Background,
                        tint = HazeTint(Color.White.copy(alpha = 0.45f)),
                        blurRadius = 4.dp,
                        noiseFactor = 0f
                    )
                )
                .padding(horizontal = 20.dp, vertical = 28.dp),

            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(Modifier.height(1.dp))

            when (type) {
                LessonModalType.EXCELLENT -> {
                    Image(
                        painter = painterResource(Res.drawable.childwalk),
                        contentDescription = "Excelente",
                        modifier = Modifier.size(width = 120.dp, height = 120.dp),
                        contentScale = ContentScale.Fit
                    )
                    Text(
                        text = "Excelente!!!!",
                        color = Color.Black,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                    LessonModalButton(text = "Continuar", onClick = onButtonClick)
                }

                LessonModalType.ACHIEVED -> {
                    FlagAnimation(
                        modifier = Modifier.size(width = 120.dp, height = 120.dp),
                        frameDurationMillis = frameDurationMillis
                    )
                    Text(
                        text = "Lo has logrado!!!",
                        color = Color.Black,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                    LessonModalButton(text = "Finalizar", onClick = onButtonClick)
                }

                LessonModalType.NONE, LessonModalType.RETRY -> Unit
            }
        }
    }
}

@Composable
private fun FlagAnimation(
    modifier: Modifier = Modifier,
    frameDurationMillis: Long = 150L
) {
    var frameIndex by remember { mutableIntStateOf(0) }
    val painters = flagFrames.map { painterResource(it) }

    LaunchedEffect(frameDurationMillis) {
        while (true) {
            for (index in painters.indices) {
                frameIndex = index
                delay(frameDurationMillis.coerceAtLeast(1L))
            }
        }
    }

    Image(
        painter = painters[frameIndex],
        contentDescription = "Lo has logrado",
        modifier = modifier,
        contentScale = ContentScale.Fit
    )
}

@Composable
private fun LessonModalButton(
    text: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .dropShadow(shape = ModalButtonShape, shadow = ModalButtonShadow)
            .width(259.dp)
            .height(59.dp)
            .background(color = ModalButtonColor, shape = ModalButtonShape)
            .clip(ModalButtonShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.Black,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

private val slotX = listOf(
    0.10f, 0.34f, 0.60f,
    0.16f, 0.46f, 0.73f,
    0.07f, 0.36f, 0.63f
)

@Composable
private fun LessonWordBank(
    modifier: Modifier,
    words: List<LessonWord>,
    selectedWords: List<LessonWord>,
    draggingWordId: Int?,
    enabled: Boolean,
    onTap: (LessonWord) -> Unit,
    onDragStart: (LessonWord, Offset, Offset, IntSize) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit
) {
    BoxWithConstraints(
        modifier.clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
            .background(Color.White)
    ) {
        val w = maxWidth
        val h = maxHeight
        val cardHeight = h * 0.19f
        val rowY = listOf(0.145f, 0.395f, 0.645f)

        words.forEachIndexed { index, word ->
            key(word.id) {
                val used = selectedWords.any { it.id == word.id }
                val moving = draggingWordId == word.id
                val nextX = if (index % 3 == 2) 0.97f else slotX[index + 1]
                val maxCardWidth = (w * (nextX - slotX[index]) - 8.dp).coerceAtLeast(1.dp)
                val minCardWidth = (w * 0.17f).coerceAtMost(maxCardWidth)
                var position by remember { mutableStateOf(Offset.Zero) }
                var cardSize by remember { mutableStateOf(IntSize.Zero) }
                val latestPosition by rememberUpdatedState(position)
                val latestSize by rememberUpdatedState(cardSize)
                val start by rememberUpdatedState(onDragStart)
                val move by rememberUpdatedState(onDrag)
                val end by rememberUpdatedState(onDragEnd)
                val cancel by rememberUpdatedState(onDragCancel)
                val tap by rememberUpdatedState(onTap)

                Box(
                    Modifier.offset(x = w * slotX[index], y = h * rowY[index / 3])
                        .widthIn(min = minCardWidth, max = maxCardWidth)
                        .height(cardHeight)
                        .onGloballyPositioned {
                            position = it.positionInRoot()
                            cardSize = it.size
                        }
                        .then(
                            if (!used && enabled) {
                                Modifier.pointerInput(word.id) {
                                    detectDragGestures(
                                        onDragStart = { touch ->
                                            start(word, latestPosition + touch, touch, latestSize)
                                        },
                                        onDrag = { change, amount ->
                                            change.consume()
                                            move(amount)
                                        },
                                        onDragEnd = { end() },
                                        onDragCancel = { cancel() }
                                    )
                                }.clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { tap(word) }
                            } else {
                                Modifier
                            }
                        )
                ) {
                    WordCard(
                        word.text,
                        Modifier.widthIn(min = minCardWidth, max = maxCardWidth)
                            .fillMaxHeight()
                            .alpha(if (used || moving) 0f else 1f),
                        inBank = true
                    )
                }
            }
        }
    }
}

@Composable
private fun WordCard(
    text: String,
    modifier: Modifier = Modifier,
    inBank: Boolean = false
) {
    val style = if (inBank) {
        Modifier.dropShadow(shape = WordShape, shadow = BankWordShadow)
            .background(BankWordColor, WordShape)
    } else {
        Modifier.background(Color.Transparent, WordShape)
            .border(1.dp, WordBorder, WordShape)
    }

    Box(
        modifier.then(style).padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = Ink,
            fontSize = 17.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

@Composable
private fun GlassTextButton(
    symbol: String,
    description: String,
    size: Dp,
    height: Dp = size,
    onClick: () -> Unit
) {
    Box(
        Modifier.size(size, height)
            .clip(CircleShape)
            .background(SpeechGlass)
            .border(1.dp, Rim, CircleShape)
            .semantics { contentDescription = description }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(symbol, color = Ink, fontSize = if (symbol == "×") 24.sp else 16.sp)
    }
}

@Composable
private fun GlassTooltipButton(
    symbol: String,
    description: String,
    width: Dp,
    height: Dp,
    onPressStateChange: (Boolean) -> Unit
) {
    val latestOnPressStateChange by rememberUpdatedState(onPressStateChange)
    Box(
        Modifier.size(width, height)
            .clip(CircleShape)
            .background(SpeechGlass)
            .border(1.dp, Rim, CircleShape)
            .semantics { contentDescription = description }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        latestOnPressStateChange(true)
                        try { tryAwaitRelease() } finally { latestOnPressStateChange(false) }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol,
            color = Color(0xFF4A90E2),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun GlassImageButton(
    drawable: DrawableResource,
    description: String,
    width: Dp,
    height: Dp,
    onLongClick: () -> Unit,
    onClick: () -> Unit
) {
    Box(
        Modifier.size(width, height)
            .clip(CircleShape)
            .background(SpeechGlass)
            .border(1.dp, Rim, CircleShape)
            .semantics { contentDescription = description }
            .combinedClickable(
                onLongClickLabel = "Ajustar velocidad de voz",
                onLongClick = onLongClick,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(drawable),
            contentDescription = description,
            modifier = Modifier.size(18.dp),
            contentScale = ContentScale.Fit
        )
    }
}

@Preview
@Composable
fun LeccionesViewPreview() {
    LeccionesView()
}

