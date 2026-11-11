package com.talaveracity.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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
 * Pantalla de Mapa y Guía Interactiva 2.0 de Talavera y su Comarca con OpenStreetMap.
 * Sincroniza marcadores, cámara animada, carrusel inferior de POIs y Mini-Player de audio.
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

    Box(modifier = modifier.fillMaxSize()) {
        OsmComarcaMap(
            puntos = uiState.puntosFiltrados,
            puntoSeleccionado = puntoSeleccionado,
            selectedZona = uiState.selectedZona,
            onPoiSelected = onPoiSelected
        )

        // Cabecera Superior con Selector de Zonas y atribución OpenStreetMap
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Volver",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Guía y Mapa (${uiState.puntosFiltrados.size} lugares)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Desliza las tarjetas o toca un marcador",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(ZonaGuia.values()) { zona ->
                    val isSelected = zona == uiState.selectedZona
                    FilterChip(
                        selected = isSelected,
                        onClick = { onZonaSelected(zona) },
                        label = {
                            Text(
                                text = "${zona.emoji} ${zona.label}",
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        shape = PillShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                        ),
                        border = null
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Surface(
                shape = PillShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.80f),
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(
                    text = stringResource(R.string.osm_attribution),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        // Ficha Completa del Punto de Interés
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

        // Vista inferior cuando la ficha está cerrada: Mini-Player + Carrusel + Barra Flotante
        if (puntoSeleccionado == null) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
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

                PoiMapCarousel(
                    puntos = uiState.puntosFiltrados,
                    onPoiClick = onPoiSelected
                )

                FloatingExpressiveNavBar(
                    currentSection = NavSection.MAPA,
                    onSectionSelected = onNavigateSection
                )
            }
        }
    }
}

@Preview(name = "Mapa OpenStreetMap Claro", showBackground = true, heightDp = 820)
@Composable
private fun ExplorationContentLightPreview() {
    TalaveraCityTheme(darkTheme = false) {
        ExplorationContent(
            uiState = ExploracionUiState(),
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

@Preview(name = "Mapa OpenStreetMap Oscuro", showBackground = true, heightDp = 820)
@Composable
private fun ExplorationContentDarkPreview() {
    TalaveraCityTheme(darkTheme = true) {
        ExplorationContent(
            uiState = ExploracionUiState(selectedZona = ZonaGuia.COMARCA_ESCAPADAS),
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
