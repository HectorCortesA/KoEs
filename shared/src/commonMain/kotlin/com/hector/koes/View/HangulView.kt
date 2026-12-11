package com.hector.koes.View

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.hector.koes.components.card.CardHangul
import com.hector.koes.components.navbar.Navbar
import com.hector.koes.components.navbar.rememberNavbarScrollState
import com.hector.koes.model.Hangul
import com.hector.koes.ui.theme.*
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

private val consonants = listOf(
    Hangul("ㄱ", "giyeok", "g/k"),
    Hangul("ㄴ", "nieun", "n"),
    Hangul("ㄷ", "digeut", "d/t"),
    Hangul("ㄹ", "rieul", "r/l"),
    Hangul("ㅁ", "mieum", "m"),
    Hangul("ㅂ", "bieup", "b/p"),
    Hangul("ㅅ", "siot", "s"),
    Hangul("ㅇ", "ieung", "ng"),
    Hangul("ㅈ", "jieut", "j"),
    Hangul("ㅊ", "chieut", "ch"),
    Hangul("ㅋ", "kieuk", "k"),
    Hangul("ㅌ", "tieut", "t")
)

private val vowelsVertical = listOf(
    Hangul("ㅏ", "a", "a"),
    Hangul("ㅑ", "ya", "ya"),
    Hangul("ㅓ", "eo", "eo"),
    Hangul("ㅕ", "yeo", "yeo"),
    Hangul("ㅣ", "i", "i")
)

private val vowelsHorizontal = listOf(
    Hangul("ㅗ", "o", "o"),
    Hangul("ㅛ", "yo", "yo"),
    Hangul("ㅜ", "u", "u"),
    Hangul("ㅠ", "yu", "yu"),
    Hangul("ㅡ", "eu", "eu")
)

private val vowelsVerticalDouble = listOf(
    Hangul("ㅐ", "ae", "ae"),
    Hangul("ㅒ", "yae", "yae"),
    Hangul("ㅔ", "e", "e"),
    Hangul("ㅖ", "ye", "ye")
)

private val vowelsDoubleMixed = listOf(
    Hangul("ㅘ", "wa", "wa"),
    Hangul("ㅙ", "wae", "wae"),
    Hangul("ㅚ", "oe", "oe"),
    Hangul("ㅝ", "wo", "wo"),
    Hangul("ㅞ", "we", "we"),
    Hangul("ㅟ", "wi", "wi"),
    Hangul("ㅢ", "ui", "ui")
)

@Composable
fun HangulView(
    onNavigate: (String) -> Unit = {},
    showNavbar: Boolean = true
) {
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
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Text(
                    text = "Hangul".uppercase(),
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(30.dp))

                consonants.chunked(3).forEach { rowItems ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        rowItems.forEach { item ->
                            CardHangul(
                                hangul = item.hangul,
                                romanization = item.romanization,
                                pronunciation = item.pronunciation
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }

                Spacer(modifier = Modifier.height(40.dp))

                Text(
                    text = "Vocales verticales".uppercase(),
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(30.dp))

                vowelsVertical.chunked(3).forEach { rowItems ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        rowItems.forEach { item ->
                            CardHangul(
                                hangul = item.hangul,
                                romanization = item.romanization,
                                pronunciation = item.pronunciation
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }

                Spacer(modifier = Modifier.height(40.dp))

                Text(
                    text = "Vocales horizontales".uppercase(),
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(30.dp))

                vowelsHorizontal.chunked(3).forEach { rowItems ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        rowItems.forEach { item ->
                            CardHangul(
                                hangul = item.hangul,
                                romanization = item.romanization,
                                pronunciation = item.pronunciation
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }

                Spacer(modifier = Modifier.height(40.dp))

                Text(
                    text = "Vocales verticales dobles".uppercase(),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(30.dp))

                vowelsVerticalDouble.chunked(3).forEach { rowItems ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        rowItems.forEach { item ->
                            CardHangul(
                                hangul = item.hangul,
                                romanization = item.romanization,
                                pronunciation = item.pronunciation
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }

                Spacer(modifier = Modifier.height(40.dp))

                Text(
                    text = "Vocales mixtas dobles".uppercase(),
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(30.dp))

                vowelsDoubleMixed.chunked(3).forEach { rowItems ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        rowItems.forEach { item ->
                            CardHangul(
                                hangul = item.hangul,
                                romanization = item.romanization,
                                pronunciation = item.pronunciation
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }

                Spacer(modifier = Modifier.height(40.dp))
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
                activeOption = "hangul",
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
fun HangulViewPreview() {
    HangulView()
}
