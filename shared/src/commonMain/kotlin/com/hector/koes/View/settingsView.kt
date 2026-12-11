package com.hector.koes.View

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil3.compose.AsyncImage
import com.hector.koes.backup.rememberBackupExporter
import com.hector.koes.backup.rememberBackupImporter
import com.hector.koes.components.Profile.ModaProfile
import com.hector.koes.components.navbar.Navbar
import com.hector.koes.components.navbar.rememberNavbarScrollState
import com.hector.koes.manager.BackupManager
import com.hector.koes.model.Profile
import com.hector.koes.ui.theme.*
import com.hector.koes.util.PreferencesStorage
import com.hector.koes.viewModel.SettingsManager
import com.hector.koes.viewModel.WritingMode
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@Composable
fun SettingsView(
    onNavigate: (String) -> Unit = {},
    showNavbar: Boolean = true
) {
    val viewModel = SettingsManager.instance

    var profileName by remember {
        mutableStateOf(
            PreferencesStorage.getUserName().ifEmpty { "Usuario" }
        )
    }

    var profilePhotoUrl by remember {
        mutableStateOf(PreferencesStorage.getUserPhotoUrl())
    }

    val exportBackup = rememberBackupExporter { success ->
        if (success) {
            println("Backup exportado con éxito")
        } else {
            println("Exportación cancelada o fallida")
        }
    }
    val importBackup = rememberBackupImporter { jsonString ->
        if (jsonString != null) {
            try {
                val profile = BackupManager.importFromJson(jsonString)
                profileName = profile.nameProfile
                profilePhotoUrl = profile.photoUrl
                PreferencesStorage.setUserName(profile.nameProfile)
                PreferencesStorage.setUserPhotoUrl(profile.photoUrl)
                println("Datos importados con éxito")
            } catch (e: Exception) {
                println("Error importando backup: ${e.message}")
            }
        }
    }

    var showProfileModal by remember {
        mutableStateOf(false)
    }

    val writingMode by viewModel.writingMode.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val categories by viewModel.categories.collectAsState()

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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .blur(if (showProfileModal) 16.dp else 0.dp)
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
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 21.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = profileName,
                                modifier = Modifier.width(220.dp),
                                fontSize = 36.sp,
                                fontWeight = FontWeight(600),
                                lineHeight = 38.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )

                            Spacer(modifier = Modifier.weight(1f))

                            Box(
                                modifier = Modifier
                                    .width(104.dp)
                                    .height(106.dp)
                                    .clip(CircleShape)
                                    .background(
                                        color = GlassBackground,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (profilePhotoUrl.isNotEmpty()) {
                                    AsyncImage(
                                        model = profilePhotoUrl,
                                        contentDescription = "Foto de perfil",
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Text(
                                        text = "IMG",
                                        fontSize = 12.sp,
                                        color = ModalDetailDropdownIconColor
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(40.dp))

                        SettingsOption(
                            text = "Perfil",
                            onClick = { showProfileModal = true }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        SettingsWritingOption(
                            palabrasActivas = writingMode == WritingMode.PALABRAS,
                            onPalabrasChange = {
                                if (it) {
                                    viewModel.setWritingMode(WritingMode.PALABRAS)
                                }
                            },
                            oracionesActivas = writingMode == WritingMode.ORACIONES,
                            onOracionesChange = {
                                if (it) {
                                    viewModel.setWritingMode(WritingMode.ORACIONES)
                                }
                            },
                            selectedCategory = selectedCategory,
                            categories = categories,
                            onCategorySelected = {
                                viewModel.setCategory(it)
                            }
                        )

                        Spacer(modifier = Modifier.height(30.dp))

                        SettingsOption(
                            text = "Guardado de datos",
                            onClick = {
                                val profile = Profile(
                                    nameProfile = profileName,
                                    photoUrl = profilePhotoUrl
                                )
                                val json = BackupManager.exportToJson(profile)
                                exportBackup(json, "KoEs.data")
                            }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        SettingsOption(
                            text = "Importar datos",
                            onClick = {
                                importBackup()
                            }
                        )

                        Spacer(modifier = Modifier.height(40.dp))
                    }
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
                activeOption = "settings",
                onNavigate = onNavigate,
                onHoldChange = { holding ->
                    isHolding = holding
                }
            )
        }

        if (showProfileModal) {
            ModaProfile(
                nameProfile = profileName,
                photoUrl = profilePhotoUrl,
                onBack = {
                    showProfileModal = false
                },
                onUpdateProfileWithPhoto = { newName, newPhoto ->
                    profileName = newName
                    profilePhotoUrl = newPhoto

                    PreferencesStorage.setUserName(newName)
                    PreferencesStorage.setUserPhotoUrl(newPhoto)

                    showProfileModal = false
                }
            )
        }
    }
}

@Composable
fun SettingsOption(
    text: String,
    onClick: () -> Unit = {}
) {
    val isDark = isSystemInDarkTheme()
    val bgColor = if (isDark) Color(0xFF303030) else SurfaceLight
    val textColor = MaterialTheme.colorScheme.onSurface

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(49.dp)
            .background(
                color = bgColor,
                shape = RoundedCornerShape(30.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Text(
            text = text,
            fontSize = 16.sp,
            color = textColor
        )
    }
}

@Composable
fun SettingsClosetOption(
    text: String
) {
    val bgColor = SurfaceGray
    val textColor = MaterialTheme.colorScheme.onSurface

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(49.dp)
            .background(
                color = bgColor,
                shape = RoundedCornerShape(30.dp)
            )
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Text(
            text = text,
            fontSize = 16.sp,
            color = textColor
        )
    }
}

@Composable
fun SettingsWritingOption(
    palabrasActivas: Boolean,
    onPalabrasChange: (Boolean) -> Unit,
    oracionesActivas: Boolean,
    onOracionesChange: (Boolean) -> Unit,
    selectedCategory: String,
    categories: List<String>,
    onCategorySelected: (String) -> Unit
) {
    var expanded by remember {
        mutableStateOf(false)
    }

    var selectorWidthDp by remember {
        mutableStateOf(0.dp)
    }

    val density = LocalDensity.current
    val isDark = isSystemInDarkTheme()
    val bgColor = if (isDark) Color(0xFF353535) else SettingsOptionBackgroundColor
    val textColor = MaterialTheme.colorScheme.onSurface

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = bgColor,
                shape = RoundedCornerShape(30.dp)
            )
            .padding(
                horizontal = 24.dp,
                vertical = 18.dp
            )
    ) {

        Text(
            text = "Escritura",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Palabras",
                fontSize = 16.sp,
                color = textColor
            )

            Spacer(modifier = Modifier.width(8.dp))

            CustomSmallCheckbox(
                checked = palabrasActivas,
                onCheckedChange = onPalabrasChange
            )

            Spacer(modifier = Modifier.width(35.dp))

            Text(
                text = "Oraciones",
                fontSize = 16.sp,
                color = textColor
            )

            Spacer(modifier = Modifier.width(8.dp))

            CustomSmallCheckbox(
                checked = oracionesActivas,
                onCheckedChange = onOracionesChange
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Categoría",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )

        Spacer(modifier = Modifier.height(10.dp))

        val dropdownBg = if (isDark) Color(0xF2292929) else GlassDropdownBackground

        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(43.dp)
                    .onGloballyPositioned { coordinates ->
                        selectorWidthDp = with(density) {
                            coordinates.size.width.toDp()
                        }
                    }
                    .background(
                        color = if (isDark) Color(0x80202020) else GlassBackground,
                        shape = RoundedCornerShape(20.dp)
                    )
                    .clickable {
                        expanded = !expanded
                    }
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = selectedCategory,
                        fontSize = 14.sp,
                        color = textColor
                    )

                    Text(
                        text = if (expanded) "▲" else "▼",
                        fontSize = 12.sp,
                        color = textColor
                    )
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = {
                    expanded = false
                },
                offset = DpOffset(x = 0.dp, y = 4.dp),
                containerColor = dropdownBg,
                shadowElevation = 0.dp,
                modifier = Modifier
                    .width(
                        if (selectorWidthDp > 0.dp) {
                            selectorWidthDp
                        } else {
                            280.dp
                        }
                    )
                    .heightIn(max = 240.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        color = dropdownBg,
                        shape = RoundedCornerShape(20.dp)
                    )
            ) {

                var visibleCount by remember {
                    mutableStateOf(10)
                }

                val menuScrollState = rememberScrollState()

                val shouldLoadMore by remember {
                    derivedStateOf {
                        menuScrollState.maxValue > 0 &&
                                menuScrollState.value >=
                                (menuScrollState.maxValue - 150)
                    }
                }

                LaunchedEffect(shouldLoadMore) {
                    if (
                        shouldLoadMore &&
                        visibleCount < categories.size
                    ) {
                        visibleCount = (visibleCount + 10)
                            .coerceAtMost(categories.size)
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 240.dp)
                        .verticalScroll(menuScrollState)
                ) {
                    val currentVisibleCategories =
                        categories.take(visibleCount)

                    currentVisibleCategories.forEach { category ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = category,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = textColor
                                )
                            },
                            onClick = {
                                onCategorySelected(category)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CustomSmallCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Box(
        modifier = Modifier
            .width(15.dp)
            .height(15.dp)
            .background(
                color = if (checked) {
                    ButtonDarkGray
                } else {
                    ButtonDarkGray.copy(alpha = 0.2f)
                },
                shape = RoundedCornerShape(size = 100.dp)
            )
            .clickable {
                onCheckedChange(!checked)
            }
    )
}

@Preview(showBackground = true)
@Composable
fun SettingsViewPreview() {
    SettingsView()
}
