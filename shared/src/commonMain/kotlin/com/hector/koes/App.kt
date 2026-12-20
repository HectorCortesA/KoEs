package com.hector.koes

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex

import com.hector.koes.View.CameraView
import com.hector.koes.View.DiccionaryView
import com.hector.koes.View.EditCameraView
import com.hector.koes.View.FavoriteView
import com.hector.koes.View.HangulView
import com.hector.koes.View.Home
import com.hector.koes.View.LearnView
import com.hector.koes.View.Leccion.LeccionHome
import com.hector.koes.View.Leccion.LeccionesView
import com.hector.koes.View.Leccion.LeccionesDataSource
import com.hector.koes.View.Leccion.LessonQuestion
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import kotlinx.coroutines.CancellationException
import com.hector.koes.View.OnBoardingName
import com.hector.koes.View.OnboardingPreferences
import com.hector.koes.View.ScoreView
import com.hector.koes.View.SettingsView

import com.hector.koes.components.StatusBarBlur
import com.hector.koes.components.navbar.Navbar
import com.hector.koes.components.navbar.rememberNavbarScrollState

import com.hector.koes.ui.theme.KoesTheme
import com.hector.koes.util.PreferencesStorage
import com.hector.koes.viewModel.UserProgressManager
import com.hector.koes.widgets.KoesWidgetSync

import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@Composable
@Preview
fun App() {

    // ----------------------------------------
    // 1. ONBOARDING
    // ----------------------------------------

    val isCompleted = remember {
        PreferencesStorage.isOnboardingCompleted()
    }

    var currentScreen by remember {
        mutableStateOf(
            if (isCompleted) "home"
            else "onboardingName"
        )
    }

    // ----------------------------------------
    // 2. CÁMARA
    // ----------------------------------------

    var selectedLessonNumber by remember { mutableStateOf(1L) }

    var capturedPhotoBytes by remember {
        mutableStateOf<ByteArray?>(null)
    }

    // ----------------------------------------
    // 3. BOTÓN PRINCIPAL DEL NAVBAR
    // ----------------------------------------

    var activeNavbarOption by remember {
        mutableStateOf("dictionary")
    }

    // ----------------------------------------
    // 4. ESTADO GLOBAL DEL SCROLL
    // ----------------------------------------

    val navbarScrollState = rememberNavbarScrollState(
        collapseDistance = 100.dp
    )

    // ----------------------------------------
    // 5. ESTADO GLOBAL DEL EFECTO GLASS
    // ----------------------------------------

    val hazeState = rememberHazeState()

    // ----------------------------------------
    // 6. EFECTO BLUR POR PULSACIÓN PROLONGADA
    // ----------------------------------------

    var isNavbarHolding by remember {
        mutableStateOf(false)
    }

    val blurRadius by animateDpAsState(
        targetValue = if (isNavbarHolding) {
            15.dp
        } else {
            0.dp
        },
        animationSpec = tween(
            durationMillis = 250
        ),
        label = "GlobalNavbarBlur"
    )

    // ----------------------------------------
    // 7. PANTALLAS CON NAVBAR
    // ----------------------------------------

    val showGlobalNavbar = currentScreen in setOf(
        "home",
        "leccionHome",
        "dictionary",
        "oracion",
        "hangul",
        "score",
        "settings",
        "favorite",
        "favorites",
        "favoriteView"
    )

    // ----------------------------------------
    // 8. NAVEGACIÓN
    // ----------------------------------------

    val navigate: (String) -> Unit = { route ->

        isNavbarHolding = false

        // Recuperar la forma original al cambiar
        // de pantalla.

        if (currentScreen != route) {
            navbarScrollState.reset()
        }

        // Intercambiar Diccionario, Learn, Home y LeccionHome.

        if (
            route == "dictionary" ||
            route == "oracion" ||
            route == "home" ||
            route == "leccionHome"
        ) {
            activeNavbarOption = route
        }

        currentScreen = route
    }

    // ----------------------------------------
    // 9. SINCRONIZACIÓN DE WIDGETS
    // ----------------------------------------

    val dailyWordCounts by
    UserProgressManager.dailyWordCounts.collectAsState()

    KoesWidgetSync(dailyWordCounts)

    // ----------------------------------------
    // 10. INTERFAZ PRINCIPAL
    // ----------------------------------------

    KoesTheme {

        StatusBarBlur(
            background = MaterialTheme.colorScheme.background
        ) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        MaterialTheme.colorScheme.background
                    )
            ) {

                // --------------------------------
                // CONTENIDO GLOBAL
                // --------------------------------

                Box(
                    modifier = Modifier
                        .fillMaxSize()

                        // Detecta el scroll de todas
                        // las pantallas hijas.

                        .then(
                            if (showGlobalNavbar) {
                                Modifier.nestedScroll(
                                    navbarScrollState.connection
                                )
                            } else {
                                Modifier
                            }
                        )

                        // Fuente del efecto glass.

                        .hazeSource(hazeState)

                        .background(
                            MaterialTheme.colorScheme.background
                        )

                        // Blur de pulsación prolongada.
                        // No afecta al Navbar global.

                        .blur(
                            radius = if (showGlobalNavbar) {
                                blurRadius
                            } else {
                                0.dp
                            }
                        )
                ) {

                    when (currentScreen) {

                        // ------------------------
                        // ONBOARDING
                        // ------------------------

                        "onboardingName" -> {

                            OnBoardingName(
                                onNext = {
                                    navigate(
                                        "onboardingPreferences"
                                    )
                                }
                            )
                        }

                        "onboardingPreferences" -> {

                            OnboardingPreferences(
                                onFinalize = {
                                    navigate("home")
                                }
                            )
                        }

                        // ------------------------
                        // HOME / TYPE
                        // ------------------------

                        "home" -> {

                            Home(
                                onNavigate = navigate,
                                showNavbar = false,
                                enableNavbarScroll = true
                            )
                        }

                        // ------------------------
                        // LECCION HOME
                        // ------------------------

                        "leccionHome" -> {

                            LeccionHome(
                                onNavigate = navigate,
                                showNavbar = false,
                                onLessonSelected = { lessonNumber ->
                                    selectedLessonNumber = lessonNumber
                                    navigate("leccionesView")
                                }
                            )
                        }

                        // ------------------------
                        // LECCIONES DETALLE
                        // ------------------------

                        "leccionesView",
                        "lecciones" -> {

                            var questions by remember(selectedLessonNumber) {
                                mutableStateOf<List<LessonQuestion>?>(null)
                            }
                            var loadError by remember(selectedLessonNumber) {
                                mutableStateOf(false)
                            }

                            LaunchedEffect(selectedLessonNumber) {
                                try {
                                    questions = LeccionesDataSource.getQuestions(selectedLessonNumber)
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    loadError = true
                                    println("Error cargando preguntas: ${e.message}")
                                }
                            }

                            val loadedQuestions = questions
                            when {
                                loadError || loadedQuestions?.isEmpty() == true -> {
                                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(if (loadError) "No se pudo cargar la lección." else "No hay preguntas disponibles.")
                                            TextButton(onClick = { navigate("leccionHome") }) {
                                                Text("Regresar")
                                            }
                                        }
                                    }
                                }
                                loadedQuestions == null -> {
                                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator()
                                    }
                                }
                                else -> LeccionesView(
                                    questions = loadedQuestions,
                                    onClose = { navigate("leccionHome") },
                                    onCompleted = { navigate("leccionHome") }
                                )
                            }
                        }

                        // ------------------------
                        // DICCIONARIO
                        // ------------------------

                        "dictionary" -> {

                            DiccionaryView(
                                onNavigate = navigate,
                                showNavbar = false
                            )
                        }

                        // ------------------------
                        // LEARN / ORACIONES
                        // ------------------------

                        "oracion" -> {

                            LearnView(
                                onNavigate = navigate,
                                showNavbar = false
                            )
                        }

                        // ------------------------
                        // HANGUL
                        // ------------------------

                        "hangul" -> {

                            HangulView(
                                onNavigate = navigate,
                                showNavbar = false
                            )
                        }

                        // ------------------------
                        // SCORE
                        // ------------------------

                        "score" -> {

                            ScoreView(
                                onNavigate = navigate,
                                showNavbar = false
                            )
                        }

                        // ------------------------
                        // SETTINGS
                        // ------------------------

                        "settings" -> {

                            SettingsView(
                                onNavigate = navigate,
                                showNavbar = false
                            )
                        }

                        // ------------------------
                        // FAVORITOS
                        // ------------------------

                        "favorite",
                        "favorites",
                        "favoriteView" -> {

                            FavoriteView(
                                onNavigate = navigate,
                                showNavbar = false
                            )
                        }

                        // ------------------------
                        // CÁMARA
                        // ------------------------

                        "camera",
                        "cameraView" -> {

                            CameraView(
                                onNavigate = navigate,
                                onPhotoApproved = { photo ->

                                    capturedPhotoBytes = photo

                                    navigate("editCamera")
                                }
                            )
                        }

                        // ------------------------
                        // EDITAR FOTOGRAFÍA
                        // ------------------------

                        "editCamera",
                        "editCameraView" -> {

                            EditCameraView(
                                onNavigate = navigate,
                                photoBytes = capturedPhotoBytes
                            )
                        }

                        // ------------------------
                        // PANTALLA PREDETERMINADA
                        // ------------------------

                        else -> {

                            Home(
                                onNavigate = navigate
                            )
                        }
                    }
                }

                // --------------------------------
                // 11. NAVBAR GLOBAL
                // --------------------------------

                if (showGlobalNavbar) {

                    Navbar(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(top = 10.dp)
                            .zIndex(10f),

                        activeOption = activeNavbarOption,

                        // ANIMACIÓN PROGRESIVA GLOBAL

                        scrollProgress =
                            navbarScrollState.progress,

                        // GLASS GLOBAL

                        hazeState = hazeState,

                        // NAVEGACIÓN

                        onNavigate = navigate,

                        // PULSACIÓN PROLONGADA

                        onHoldChange = { holding ->
                            isNavbarHolding = holding
                        }
                    )
                }
            }
        }
    }
}
