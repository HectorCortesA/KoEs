package com.hector.koes.View

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil3.compose.AsyncImage
import com.hector.koes.components.card.CardDictionary
import com.hector.koes.components.card.ModalDictionary
import com.hector.koes.components.navbar.Navbar
import com.hector.koes.components.navbar.rememberNavbarScrollState
import com.hector.koes.model.DictionaryItem
import com.hector.koes.resources.Res
import com.hector.koes.ui.theme.*
import com.hector.koes.viewModel.FavoritesManager
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoriteView(
    onNavigate: (String) -> Unit = {},
    showNavbar: Boolean = true,
) {
    val favoritesList by FavoritesManager.favorites.collectAsState()
    var visibleCount by remember { mutableStateOf(20) }

    val listState = rememberLazyListState()

    val shouldLoadMore = remember {
        derivedStateOf {
            val total = listState.layoutInfo.totalItemsCount
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            total > 0 && lastVisible >= total - 3
        }
    }

    LaunchedEffect(shouldLoadMore.value) {
        if (shouldLoadMore.value && visibleCount < favoritesList.size) {
            visibleCount = (visibleCount + 20).coerceAtMost(favoritesList.size)
        }
    }

    var showModal by remember { mutableStateOf(false) }
    var selectedItem by remember { mutableStateOf<DictionaryItem?>(null) }
    val sheetState = rememberModalBottomSheetState()

    val currentVisibleFavorites = favoritesList.take(visibleCount)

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
                Text(
                    text = "Favoritos",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 21.dp, top = 10.dp, bottom = 20.dp)
                )
            }

            if (favoritesList.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = Res.getUri("files/fav.svg"),
                            contentDescription = "Sin favoritos",
                            modifier = Modifier.fillMaxWidth(0.45f)
                        )
                    }
                }
            } else {
                items(currentVisibleFavorites) { item ->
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
                activeOption = "favorite",
                onNavigate = onNavigate,
                onHoldChange = { holding ->
                    isHolding = holding
                }
            )
        }

        if (showModal && selectedItem != null) {
            val item = selectedItem!!
            val isFav = FavoritesManager.isFavorite(item)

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
fun FavoritePreview() {
    FavoriteView()
}
