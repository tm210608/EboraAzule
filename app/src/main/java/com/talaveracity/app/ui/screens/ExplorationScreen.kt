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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.talaveracity.app.ui.components.TalaGoAtmosphericBackground
import com.talaveracity.app.ui.components.TalaGoGlassTokens
import com.talaveracity.app.ui.theme.PillShape
import com.talaveracity.app.ui.theme.TalaveraCityTheme
import com.talaveracity.app.ui.viewmodel.ExploracionUiState
import com.talaveracity.app.ui.viewmodel.ExplorationViewModel

/**
 * Pantalla de Rutas y Comarcas de TalaGO con diseño editorial translúcido ("Atardecer Cerámico").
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

    TalaGoAtmosphericBackground(modifier = modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            containerColor = Color.Transparent,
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
                // 1. Mapa Interactivo OpenStreetMap
                OsmComarcaMap(
                    puntos = uiState.puntosFiltrados,
                    puntoSeleccionado = puntoSeleccionado,
                    selectedZona = uiState.selectedZona,
                    onPoiSelected = onPoiSelected
                )

                // Atribución discreta OpenStreetMap en esquina superior derecha
                Surface(
                    shape = PillShape,
                    color = Color(0xCC08101E),
                    border = BorderStroke(1.dp, TalaGoGlassTokens.GlassBorderSubtle),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 10.dp, end = 14.dp)
                ) {
                    Text(
                        text = stringResource(R.string.osm_attribution),
                        style = MaterialTheme.typography.labelSmall,
                        color = TalaGoGlassTokens.TextWarmIvory.copy(alpha = 0.75f),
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

                // 3. Panel Inferior Editorial con Carrusel de Rutas cuando no hay POI abierto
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
                            color = Color(0xF2081220),
                            shadowElevation = 14.dp,
                            border = BorderStroke(1.dp, TalaGoGlassTokens.GlassBorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp, bottom = 12.dp)
                            ) {
                                // Tirador sutil
                                Box(
                                    modifier = Modifier
                                        .width(36.dp)
                                        .height(3.dp)
                                        .background(
                                            TalaGoGlassTokens.GoldAmberOchre.copy(alpha = 0.5f),
                                            PillShape
                                        )
                                        .align(Alignment.CenterHorizontally)
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "EXPEDICIONES • ${uiState.selectedZona.label.uppercase()}",
                                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                                        fontWeight = FontWeight.ExtraBold,
                                        color = TalaGoGlassTokens.GoldAmberOchre
                                    )
                                    Text(
                                        text = "${uiState.puntosFiltrados.size} rutas",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = TalaGoGlassTokens.TextWarmIvory.copy(alpha = 0.6f)
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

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
}

@Preview(name = "Rutas y Comarcas Atardecer Cerámico", showBackground = true, heightDp = 820)
@Composable
private fun ExplorationContentPreview() {
    TalaveraCityTheme(darkTheme = true) {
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
