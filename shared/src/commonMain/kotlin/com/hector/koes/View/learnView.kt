package com.hector.koes.View

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.hector.koes.components.card.ModalOracion
import com.hector.koes.components.navbar.Navbar
import com.hector.koes.components.navbar.rememberNavbarScrollState
import com.hector.koes.data.OracionData
import com.hector.koes.model.Oracion
import com.hector.koes.ui.theme.LearnItemBackgroundColor
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@Composable
fun LearnView(
    onNavigate: (String) -> Unit = {},
    showNavbar: Boolean = true
) {
    var selectedOracion by remember {
        mutableStateOf<Oracion?>(null)
    }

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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Formación de palabras",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 21.dp, top = 10.dp, bottom = 12.dp)
                )
            }

            items(
                items = OracionData.oraciones,
                key = { it.id }
            ) { oracion ->
                OracionItem(
                    titulo = oracion.titulo,
                    onClick = {
                        selectedOracion = oracion
                    }
                )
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

        selectedOracion?.let { oracion ->
            ModalOracion(
                oracion = oracion,
                onDismiss = {
                    selectedOracion = null
                }
            )
        }
    }
}

@Composable
fun OracionItem(
    titulo: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val isDark = isSystemInDarkTheme()
    val cardBg = if (isDark) Color(0xFF333333) else LearnItemBackgroundColor
    val textColor = MaterialTheme.colorScheme.onSurface

    Row(
        modifier = modifier
            .widthIn(max = 362.dp)
            .fillMaxWidth()
            .height(60.dp)
            .background(
                color = cardBg,
                shape = RoundedCornerShape(5.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = titulo,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = textColor
        )
    }
}

@Preview(
    showBackground = true,
    widthDp = 400,
    heightDp = 800
)
@Composable
fun LearnViewPreview() {
    LearnView(showNavbar = false)
}
