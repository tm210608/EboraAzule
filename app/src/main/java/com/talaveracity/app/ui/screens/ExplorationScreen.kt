package com.talaveracity.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.talaveracity.app.R
import com.talaveracity.app.domain.model.PuntoInteres
import com.talaveracity.app.domain.model.ZonaGuia
import com.talaveracity.app.ui.components.FloatingExpressiveNavBar
import com.talaveracity.app.ui.components.NavSection
import com.talaveracity.app.ui.components.OsmComarcaMap
import com.talaveracity.app.ui.theme.PillShape
import com.talaveracity.app.ui.theme.TalaveraCityTheme
import com.talaveracity.app.ui.viewmodel.ExploracionUiState
import com.talaveracity.app.ui.viewmodel.ExplorationViewModel

/**
 * Pantalla de Rutas y Comarcas de TalaGO (inspirada en Stitch "Contemporary Exploration").
 * Explora Sierra de San Vicente, La Jara, Campana de Oropesa y Talavera Ciudad con OpenStreetMap.
 */
@Composable
fun ExplorationScreen(
    viewModel: ExplorationViewModel,
    onBack: () -> Unit,
    onNavigateSection: (NavSection) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ExplorationContent(
        uiState = uiState,
        onBack = onBack,
        onZonaSelected = viewModel::seleccionarZona,
        onPoiSelected = viewModel::seleccionarPuntoInteres,
        onClosePoi = viewModel::minimizarFichaPoi,
        onToggleAudio = viewModel::conmutarAudio,
        onStopAudio = viewModel::detenerAudio,
        onNavigateSection = onNavigateSection
    )
}

@Composable
fun ExplorationContent(
    uiState: ExploracionUiState,
    onBack: () -> Unit,
    onZonaSelected: (ZonaGuia) -> Unit,
    onPoiSelected: (PuntoInteres) -> Unit,
    onClosePoi: () -> Unit,
    onToggleAudio: () -> Unit,
    onStopAudio: () -> Unit,
    onNavigateSection: (NavSection) -> Unit,
    modifier: Modifier = Modifier
) {
    val puntoSeleccionado = uiState.puntoInteresSeleccionado

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ComarcasTopHeader(
                selectedZona = uiState.selectedZona,
                totalLugares = uiState.puntosFiltrados.size,
                onZonaSelected = onZonaSelected,
                onResetFilter = { onZonaSelected(ZonaGuia.TODAS) }
            )
        },
        bottomBar = {
            FloatingExpressiveNavBar(
                currentSection = NavSection.MAPA,
                onSectionSelected = onNavigateSection
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 1. Mapa Interactivo OpenStreetMap a pantalla completa bajo la cabecera
            OsmComarcaMap(
                puntos = uiState.puntosFiltrados,
                puntoSeleccionado = puntoSeleccionado,
                selectedZona = uiState.selectedZona,
                onPoiSelected = onPoiSelected
            )

            // Atribución discreta OpenStreetMap en esquina superior derecha del mapa
            Surface(
                shape = PillShape,
                color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.90f),
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                ),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 10.dp, end = 14.dp)
            ) {
                Text(
                    text = stringResource(R.string.osm_attribution),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            // 2. Ficha Detallada cuando el usuario selecciona un punto de interés
            AnimatedVisibility(
                visible = puntoSeleccionado != null,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                puntoSeleccionado?.let { punto ->
                    InfoPanel(
                        punto = punto,
                        onClose = onClosePoi,
                        estaReproduciendo = uiState.estaReproduciendoAudio,
                        progreso = uiState.progresoAudio,
                        onToggleAudio = onToggleAudio
                    )
                }
            }

            // 3. Panel Inferior Editorial con las Rutas de la Comarca Seleccionada
            if (puntoSeleccionado == null) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    uiState.puntoAudioActivo?.let { audioPoi ->
                        FloatingAudioMiniPlayer(
                            punto = audioPoi,
                            estaReproduciendo = uiState.estaReproduciendoAudio,
                            progreso = uiState.progresoAudio,
                            onExpand = { onPoiSelected(audioPoi) },
                            onToggleAudio = onToggleAudio,
                            onStop = onStopAudio
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.98f),
                        shadowElevation = 10.dp,
                        border = BorderStroke(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp, bottom = 14.dp)
                        ) {
                            // Tirador visual superior
                            Box(
                                modifier = Modifier
                                    .width(42.dp)
                                    .height(4.dp)
                                    .background(
                                        MaterialTheme.colorScheme.outlineVariant,
                                        PillShape
                                    )
                                    .align(Alignment.CenterHorizontally)
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "COMARCA SELECCIONADA • ${uiState.selectedZona.label.uppercase()}",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.6.sp),
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            PoiMapCarousel(
                                puntos = uiState.puntosFiltrados,
                                onPoiClick = onPoiSelected
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ComarcasTopHeader(
    selectedZona: ZonaGuia,
    totalLugares: Int,
    onZonaSelected: (ZonaGuia) -> Unit,
    onResetFilter: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Rutas y Comarcas",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$totalLugares rutas y destinos patrimoniales",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(onClick = onResetFilter) {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = "Ver todas las comarcas",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(ZonaGuia.values()) { zona ->
                    val isSelected = zona == selectedZona
                    FilterChip(
                        selected = isSelected,
                        onClick = { onZonaSelected(zona) },
                        label = {
                            Text(
                                text = zona.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                            )
                        },
                        shape = PillShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f),
                            labelColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = Color.Transparent,
                            selectedBorderColor = Color.Transparent
                        )
                    )
                }
            }

            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
            )
        }
    }
}

@Preview(name = "Rutas y Comarcas Claro", showBackground = true, heightDp = 820)
@Composable
private fun ExplorationContentLightPreview() {
    TalaveraCityTheme(darkTheme = false) {
        ExplorationContent(
            uiState = ExploracionUiState(selectedZona = ZonaGuia.SIERRA_SAN_VICENTE),
            onBack = {},
            onZonaSelected = {},
            onPoiSelected = {},
            onClosePoi = {},
            onToggleAudio = {},
            onStopAudio = {},
            onNavigateSection = {}
        )
    }
}

@Preview(name = "Rutas y Comarcas Oscuro", showBackground = true, heightDp = 820)
@Composable
private fun ExplorationContentDarkPreview() {
    TalaveraCityTheme(darkTheme = true) {
        ExplorationContent(
            uiState = ExploracionUiState(selectedZona = ZonaGuia.LA_JARA),
            onBack = {},
            onZonaSelected = {},
            onPoiSelected = {},
            onClosePoi = {},
            onToggleAudio = {},
            onStopAudio = {},
            onNavigateSection = {}
        )
    }
}
