package com.talaveracity.app.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.talaveracity.app.domain.model.CulturalEvent
import com.talaveracity.app.ui.components.FloatingExpressiveNavBar
import com.talaveracity.app.ui.components.NavSection
import com.talaveracity.app.ui.components.TalaGoTopBar
import com.talaveracity.app.ui.theme.PillShape
import com.talaveracity.app.ui.theme.TalaveraCityTheme
import com.talaveracity.app.ui.viewmodel.SavedViewModel
import com.talaveracity.app.util.ComarcaImageResolver
import kotlinx.coroutines.launch

private val QUICK_COLLECTIONS = listOf(
    "Sierra de San Vicente",
    "La Jara",
    "Campana de Oropesa"
)

/**
 * Pantalla de Crónicas Guardadas estilo Stitch Chronicle Travel Journal.
 * Incluye TalaGoTopBar, control segmentado píldora, colecciones rápidas y biblioteca offline.
 */
@Composable
fun SavedNewsScreen(
    viewModel: SavedViewModel,
    onNavigateSection: (NavSection) -> Unit,
    onEventClick: (String) -> Unit
) {
    val savedList by viewModel.savedEvents.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    SavedNewsContent(
        savedList = savedList,
        snackbarHostState = snackbarHostState,
        onNavigateSection = onNavigateSection,
        onEventClick = onEventClick,
        onRemoveEvent = { item ->
            viewModel.toggleSave(item)
            coroutineScope.launch {
                val result = snackbarHostState.showSnackbar(
                    message = "Crónica eliminada de guardados",
                    actionLabel = "Deshacer",
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) {
                    viewModel.toggleSave(item)
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedNewsContent(
    savedList: List<CulturalEvent>,
    snackbarHostState: SnackbarHostState,
    onNavigateSection: (NavSection) -> Unit,
    onEventClick: (String) -> Unit,
    onRemoveEvent: (CulturalEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSegment by rememberSaveable { mutableIntStateOf(0) }
    val segments = listOf("Todas (${savedList.size})", "Comarcas")

    val displayedList = remember(savedList, selectedSegment) {
        if (selectedSegment == 1) {
            savedList.filter { it.categoryTag == "COMARCA" || it.location.contains("Jara", true) || it.location.contains("Vicente", true) || it.location.contains("Oropesa", true) }
        } else {
            savedList
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TalaGoTopBar(
                subtitle = "GUARDADOS • ${savedList.size} OFFLINE",
                isOffline = true,
                onLogoClick = { onNavigateSection(NavSection.HOY) }
            )
        },
        bottomBar = {
            FloatingExpressiveNavBar(
                currentSection = NavSection.GUARDADOS,
                onSectionSelected = onNavigateSection
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Control segmentado píldora
            item {
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    segments.forEachIndexed { index, label ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = segments.size,
                                baseShape = PillShape
                            ),
                            selected = selectedSegment == index,
                            onClick = { selectedSegment = index },
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = MaterialTheme.colorScheme.primary,
                                activeContentColor = MaterialTheme.colorScheme.onPrimary,
                                inactiveContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Carrusel horizontal de colecciones rápidas por comarca
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Colecciones Comarcales",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(QUICK_COLLECTIONS) { comarca ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { onNavigateSection(NavSection.MAPA) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Terrain,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Text(
                                        text = comarca,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (displayedList.isEmpty()) {
                item {
                    SavedEmptyState(
                        onExploreClick = { onNavigateSection(NavSection.HOY) }
                    )
                }
            } else {
                items(displayedList, key = { it.id }) { item ->
                    SavedItemCard(
                        event = item,
                        onClick = { onEventClick(item.id) },
                        onRemove = { onRemoveEvent(item) },
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .animateItem()
                    )
                }
            }
        }
    }
}

@Preview(name = "SavedNews Light", showBackground = true)
@Composable
private fun SavedNewsLightPreview() {
    TalaveraCityTheme(darkTheme = false) {
        SavedNewsContent(
            savedList = listOf(
                CulturalEvent(
                    id = "1",
                    title = "Ruta por la Sierra de San Vicente y el Piélago",
                    date = "Hoy",
                    location = "Sierra de San Vicente",
                    imageUrl = "",
                    description = "Ruta natural.",
                    sourceName = "La Voz del Tajo",
                    categoryTag = "COMARCA"
                )
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onNavigateSection = {},
            onEventClick = {},
            onRemoveEvent = {}
        )
    }
}

@Preview(
    name = "SavedNews Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun SavedNewsDarkPreview() {
    TalaveraCityTheme(darkTheme = true) {
        SavedNewsContent(
            savedList = emptyList(),
            snackbarHostState = remember { SnackbarHostState() },
            onNavigateSection = {},
            onEventClick = {},
            onRemoveEvent = {}
        )
    }
}
