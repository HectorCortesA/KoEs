package com.hector.koes.View

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hector.koes.components.KoreanKeyboard.KoreanKeyboard
import com.hector.koes.components.loading.BouncingDotsLoadingAnimation
import com.hector.koes.components.navbar.Navbar
import com.hector.koes.components.navbar.rememberNavbarScrollState
import com.hector.koes.ui.theme.*
import com.hector.koes.util.HangulUtils
import com.hector.koes.viewModel.HomeViewModel
import com.hector.koes.viewModel.WritingMode
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@Composable
fun Home(
    onNavigate: (String) -> Unit = {},
    showNavbar: Boolean = true,
    viewModel: HomeViewModel = viewModel {
        HomeViewModel()
    },
    enableNavbarScroll: Boolean = showNavbar
) {

    val currentItem by viewModel.currentItem.collectAsState()

    val writingMode by viewModel.writingMode.collectAsState()

    var textFieldValue by remember {
        mutableStateOf(TextFieldValue(""))
    }

    var showTooltip by remember {
        mutableStateOf(false)
    }

    var showCustomKeyboard by remember {
        mutableStateOf(true)
    }

    // PALABRA U ORACIÓN OBJETIVO

    val suggestion = if (
        writingMode == WritingMode.PALABRAS
    ) {
        currentItem?.wordCoreano ?: ""
    } else {
        currentItem?.ejemploKoreano ?: ""
    }

    // TRADUCCIÓN AL ESPAÑOL

    val displaySpanish = if (
        writingMode == WritingMode.PALABRAS
    ) {
        currentItem?.wordSpanish
    } else {
        currentItem?.ejemploSpanish
    }

    // LIMPIAR TEXTO CUANDO CAMBIA LA PALABRA

    LaunchedEffect(currentItem) {
        textFieldValue = TextFieldValue("")
    }

    val isDark = isSystemInDarkTheme()

    val textColor = if (isDark) {
        Color.White
    } else {
        TextPrimary
    }

    // ESTADO DE LA NAVBAR

    val collapseDistance = 100.dp

    val navbarScrollState = rememberNavbarScrollState(
        collapseDistance = collapseDistance
    )

    // ESTADO DEL EFECTO GLASS

    val hazeState = rememberHazeState()

    // CONTROL DE PULSACIÓN PROLONGADA

    var isHolding by remember {
        mutableStateOf(false)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .nestedScroll(
                navbarScrollState.connection
            )
    ) {

        // CONTENIDO DESPLAZABLE

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(hazeState)
                .background(
                    MaterialTheme.colorScheme.background
                ),
            userScrollEnabled = !isHolding,
            contentPadding = PaddingValues(
                top = 76.dp,
                bottom = 24.dp
            )
        ) {

            item {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (enableNavbarScroll) {
                                Modifier.fillParentMaxHeight()
                            } else {
                                Modifier
                            }
                        )
                        .padding(top = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    // PALABRA EN ESPAÑOL

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.height(60.dp)
                    ) {

                        if (displaySpanish != null) {

                            Text(
                                text = displaySpanish,
                                color = textColor,
                                fontSize = 18.sp,
                                modifier = if (
                                    showTooltip &&
                                    writingMode == WritingMode.PALABRAS
                                ) {

                                    Modifier.blur(5.dp)

                                } else {

                                    Modifier
                                }
                            )

                        } else {

                            BouncingDotsLoadingAnimation(
                                dotSize = 10.dp,
                                dotColorActive = ButtonActiveBlue,
                                dotColorInactive = CardBackground
                            )
                        }

                        // TOOLTIP DE ROMANIZACIÓN

                        if (
                            showTooltip &&
                            writingMode == WritingMode.PALABRAS
                        ) {

                            Box(
                                modifier = Modifier
                                    .width(162.dp)
                                    .height(39.dp)
                                    .clip(
                                        RoundedCornerShape(10.dp)
                                    )
                                    .background(
                                        GlassBackgroundLight
                                    ),
                                contentAlignment = Alignment.Center
                            ) {

                                Text(
                                    text = currentItem?.romanization ?: "",
                                    color = textColor,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                    // PALABRA EN COREANO

                    Text(
                        text = suggestion,
                        color = textColor,
                        fontSize = 18.sp,
                        modifier = Modifier.pointerInput(Unit) {

                            detectTapGestures(
                                onPress = {

                                    showTooltip = true

                                    tryAwaitRelease()

                                    showTooltip = false
                                }
                            )
                        }
                    )

                    Spacer(
                        modifier = Modifier.height(20.dp)
                    )

                    // CAMPO DE ESCRITURA

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        val visualText = remember(
                            textFieldValue.text,
                            suggestion,
                            isDark
                        ) {

                            buildAnnotatedString {

                                val text = textFieldValue.text

                                val isWordFullyComplete =
                                    text.isNotEmpty() &&
                                            suggestion.isNotEmpty() &&
                                            (
                                                    text.trim() == suggestion.trim() ||
                                                            HangulUtils.decomposeToJamos(
                                                                text.trim()
                                                            ) ==
                                                            HangulUtils.decomposeToJamos(
                                                                suggestion.trim()
                                                            )
                                                    )

                                val validation =
                                    HangulUtils.getCharacterValidation(
                                        text,
                                        suggestion
                                    )

                                for (i in text.indices) {

                                    val isCorrect =
                                        isWordFullyComplete ||
                                                validation.getOrElse(i) {
                                                    false
                                                }

                                    withStyle(
                                        style = SpanStyle(
                                            color = if (isCorrect) {
                                                textColor
                                            } else {
                                                TextRed
                                            }
                                        )
                                    ) {

                                        append(text[i])
                                    }
                                }

                                // TEXTO RESTANTE

                                if (
                                    text.length < suggestion.length &&
                                    !isWordFullyComplete
                                ) {

                                    withStyle(
                                        style = SpanStyle(
                                            color = TextGhostAlphaColor
                                        )
                                    ) {

                                        append(
                                            suggestion.substring(
                                                text.length
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        BasicTextField(
                            value = textFieldValue,

                            onValueChange = { newValue ->

                                if (!showCustomKeyboard) {

                                    textFieldValue = newValue

                                    viewModel.checkCompletion(
                                        newValue.text
                                    ) {

                                        textFieldValue =
                                            TextFieldValue("")
                                    }
                                }
                            },

                            readOnly = showCustomKeyboard,

                            textStyle = TextStyle(

                                color = if (isDark) {
                                    Color.White.copy(
                                        alpha = 0.1f
                                    )
                                } else {
                                    Color.Transparent
                                },

                                textAlign = TextAlign.Center,

                                fontSize = if (
                                    writingMode == WritingMode.PALABRAS
                                ) {
                                    40.sp
                                } else {
                                    24.sp
                                },

                                fontWeight = FontWeight.Bold
                            ),

                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = 20.dp
                                )
                                .pointerInput(Unit) {

                                    detectTapGestures(
                                        onTap = {
                                            showCustomKeyboard = true
                                        }
                                    )
                                },

                            cursorBrush = SolidColor(
                                TextPrimary
                            ),

                            singleLine =
                                writingMode == WritingMode.PALABRAS,

                            decorationBox = { innerTextField ->

                                Box(
                                    contentAlignment = Alignment.Center
                                ) {

                                    Text(
                                        text = visualText,

                                        style = TextStyle(

                                            textAlign = TextAlign.Center,

                                            fontSize = if (
                                                writingMode == WritingMode.PALABRAS
                                            ) {
                                                40.sp
                                            } else {
                                                24.sp
                                            },

                                            fontWeight = FontWeight.Bold
                                        ),

                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    innerTextField()
                                }
                            }
                        )
                    }
                }
            }

            // RECORRIDO MÍNIMO PARA LA NAVBAR
            // Permite hacer scroll cuando hay poco contenido.

            if (showNavbar) {

                item {

                    Spacer(
                        modifier = Modifier.height(
                            collapseDistance
                        )
                    )
                }
            }
        }

        // TECLADO COREANO FIJO

        if (showCustomKeyboard) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter),
                contentAlignment = Alignment.Center
            ) {

                KoreanKeyboard(

                    onKeyClick = { key ->

                        val newText = if (key == " ") {

                            textFieldValue.text + " "

                        } else {

                            HangulUtils.compose(
                                textFieldValue.text,
                                key
                            )
                        }

                        textFieldValue = TextFieldValue(
                            text = newText,
                            selection = TextRange(
                                newText.length
                            )
                        )

                        viewModel.checkCompletion(
                            newText
                        ) {

                            textFieldValue =
                                TextFieldValue("")
                        }
                    },

                    onShiftClick = {},

                    onDeleteClick = {

                        val newText = HangulUtils.backspace(
                            textFieldValue.text
                        )

                        textFieldValue = TextFieldValue(
                            text = newText,
                            selection = TextRange(
                                newText.length
                            )
                        )

                        viewModel.checkCompletion(
                            newText
                        ) {}
                    },

                    onNumberClick = {},

                    onSettingsClick = {},

                    onNativeKeyboardClick = {

                        showCustomKeyboard = false
                    }
                )
            }
        }

        // NAVBAR FLOTANTE
        // Debe permanecer fuera del LazyColumn.

        if (showNavbar) {

            Navbar(

                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 8.dp)
                    .zIndex(10f),

                scrollProgress =
                    navbarScrollState.progress,

                hazeState = hazeState,

                activeOption = "home",

                onNavigate = onNavigate,

                onHoldChange = { holding ->

                    isHolding = holding
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomePreview() {

    Home()
}