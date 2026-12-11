package com.hector.koes.View

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.hector.koes.components.card.CardDictionary
import com.hector.koes.components.card.ModalDictionary
import com.hector.koes.components.navbar.Navbar
import com.hector.koes.components.navbar.rememberNavbarScrollState
import com.hector.koes.model.DictionaryItem
import com.hector.koes.resources.Res
import com.hector.koes.ui.theme.*
import com.hector.koes.viewModel.DictionaryViewModel
import com.hector.koes.viewModel.FavoritesManager
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiccionaryView(
    onNavigate: (String) -> Unit = {},
    showNavbar: Boolean = true,
    placeholder: String = "Busca la palabra",
    viewModel: DictionaryViewModel = viewModel { DictionaryViewModel() }
) {
    val words by viewModel.words.collectAsState()
    val query by viewModel.query.collectAsState()

    val listState = rememberLazyListState()

    val shouldLoadMore = remember {
        derivedStateOf {
            val totalItemsCount = listState.layoutInfo.totalItemsCount
            val lastVisibleItemIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0

            lastVisibleItemIndex >= totalItemsCount - 5 && totalItemsCount > 0
        }
    }

    LaunchedEffect(shouldLoadMore.value) {
        if (shouldLoadMore.value) {
            viewModel.loadNextPage()
        }
    }

    var showModal by remember { mutableStateOf(false) }
    var selectedItem by remember { mutableStateOf<DictionaryItem?>(null) }
    val sheetState = rememberModalBottomSheetState()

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
        LazyColumn(
            state = listState,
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
                BasicTextField(
                    value = query,
                    onValueChange = { viewModel.onSearch(it) },
                    singleLine = true,
                    cursorBrush = SolidColor(TextPrimary),
                    textStyle = TextStyle(
                        color = TextPrimary,
                        fontSize = 16.sp
                    ),
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .width(362.dp)
                        .height(43.dp)
                        .background(
                            color = GlassBackground,
                            shape = RoundedCornerShape(size = 10.dp)
                        )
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
                            shape = RoundedCornerShape(size = 10.dp)
                        )
                        .padding(horizontal = 16.dp),
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (query.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    color = TextPlaceholderColor,
                                    fontSize = 16.sp
                                )
                            }
                            innerTextField()
                        }
                    }
                )

                Spacer(modifier = Modifier.height(20.dp))
            }

            if (words.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            AsyncImage(
                                model = Res.getUri("files/error.svg"),
                                contentDescription = "No hay palabra encontrada",
                                modifier = Modifier
                                    .width(196.dp)
                                    .height(196.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "No hay palabra encontrada",
                                color = DictionaryViewErrorTextColor,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            } else {
                items(words) { item ->
                    CardDictionary(
                        wordSpanish = item.spanish,
                        wordCorea = item.korean,
                        pronunciation = item.romanization,
                        onClick = {
                            selectedItem = item
                            showModal = true
                        }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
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
                activeOption = "dictionary",
                onNavigate = onNavigate,
                onHoldChange = { holding ->
                    isHolding = holding
                }
            )
        }

        if (showModal && selectedItem != null) {
            val item = selectedItem!!
            val favoritesList by FavoritesManager.favorites.collectAsState()
            val isFav = favoritesList.any { it.spanish == item.spanish && it.korean == item.korean }

            ModalBottomSheet(
                onDismissRequest = { showModal = false },
                sheetState = sheetState,
                containerColor = GlassSheetContainerColor,
                dragHandle = null,
                tonalElevation = 0.dp,
                scrimColor = ModalBottomSheetScrimColor,
                shape = RoundedCornerShape(topStart = 50.dp, topEnd = 50.dp),
            ) {
                Box(modifier = Modifier.fillMaxWidth().background(GlassSheetContainerColor)) {
                    ModalDictionary(
                        wordSpanish = item.spanish,
                        wordCorea = item.korean,
                        romanization = item.romanization,
                        pronunciation = item.pronunciation,
                        ejemploSpanish = item.ejemploSpanish,
                        ejemploKoreano = item.ejemploKoreano,
                        isFavorite = isFav,
                        onToggleFavorite = {
                            FavoritesManager.toggleFavorite(item)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DiccionaryViewPreview() {
    DiccionaryView()
}
