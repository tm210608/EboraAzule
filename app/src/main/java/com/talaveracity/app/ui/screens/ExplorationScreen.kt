package com.talaveracity.app.ui.screens

import android.content.res.Configuration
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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
import com.talaveracity.app.ui.components.TalaGoTopBar
import com.talaveracity.app.ui.theme.PillShape
import com.talaveracity.app.ui.theme.TalaveraCityTheme
import com.talaveracity.app.ui.viewmodel.ExploracionUiState
import com.talaveracity.app.ui.viewmodel.ExplorationViewModel
import com.talaveracity.app.util.IntentUtils

/**
 * Pantalla de Rutas y Comarcas de TalaGo estilo Stitch Chronicle:
 * Mapa abierto en la parte superior con buscador/chips flotantes y BottomSheet compacto abajo.
 */
@Composable
fun ExplorationScreen(
    viewModel: ExplorationViewModel,
    onBack: () -> Unit,
    onNavigateSection: (NavSection) -> Unit = {},
    onOpenPoiDetail: (String) -> Unit = {},
    onFeedbackClick: () -> Unit = {}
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
        onNavigateSection = onNavigateSection,
        onOpenPoiDetail = onOpenPoiDetail,
        onFeedbackClick = onFeedbackClick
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
    modifier: Modifier = Modifier,
    onOpenPoiDetail: (String) -> Unit = {},
    onFeedbackClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val puntoSeleccionado = uiState.puntoInteresSeleccionado
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var isSearchExpanded by rememberSaveable { mutableStateOf(false) }

    val puntosVisibles = if (searchQuery.isBlank()) {
        uiState.puntosFiltrados
    } else {
        uiState.puntosFiltrados.filter {
            it.titulo.contains(searchQuery, ignoreCase = true) ||
                it.municipio.contains(searchQuery, ignoreCase = true) ||
                it.zona.label.contains(searchQuery, ignoreCase = true)
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TalaGoTopBar(
                subtitle = "COMARCAS • ${puntosVisibles.size} RUTAS ACTIVAS",
                isOffline = false,
                onLogoClick = {
                    searchQuery = ""
                    isSearchExpanded = false
                    onZonaSelected(ZonaGuia.TODAS)
                    onClosePoi()
                },
                onSearchClick = { isSearchExpanded = !isSearchExpanded },
                onFeedbackClick = onFeedbackClick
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
            // 1. Mapa Interactivo OpenStreetMap ocupando el área abierta
            OsmComarcaMap(
                puntos = puntosVisibles,
                puntoSeleccionado = puntoSeleccionado,
                selectedZona = uiState.selectedZona,
                onPoiSelected = onPoiSelected
            )

            // 2. Buscador y Chips Flotantes sobre el mapa
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AnimatedVisibility(visible = isSearchExpanded || searchQuery.isNotBlank()) {
                    SearchBarExpressive(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it }
                    )
                }

                ComarcasFloatingChips(
                    selectedZona = uiState.selectedZona,
                    onZonaSelected = onZonaSelected
                )

                Surface(
                    shape = PillShape,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(end = 16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.osm_attribution),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }

            // 3. BottomSheet Compacto estilo Stitch al seleccionar un punto de interés
            AnimatedVisibility(
                visible = puntoSeleccionado != null,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                puntoSeleccionado?.let { punto ->
                    CompactPoiBottomSheet(
                        punto = punto,
                        estaReproduciendo = uiState.estaReproduciendoAudio,
                        onClose = onClosePoi,
                        onToggleAudio = onToggleAudio,
                        onOpenDetail = { onOpenPoiDetail(punto.id) },
                        onShare = {
                            val shareText = IntentUtils.formatShareContent(
                                title = "${punto.titulo} (${punto.zona.label})",
                                text = "${punto.descripcion}\n\nMunicipio: ${punto.municipio} • Duración: ${punto.duracionRuta}",
                                url = IntentUtils.buildMapWebFallbackUrl(punto.coords.latitude, punto.coords.longitude)
                            )
                            IntentUtils.shareContent(
                                context = context,
                                title = punto.titulo,
                                text = shareText
                            )
                        },
                        onOpenExternalMaps = {
                            IntentUtils.openMapLocation(
                                context = context,
                                latitude = punto.coords.latitude,
                                longitude = punto.coords.longitude,
                                label = punto.titulo
                            )
                        }
                    )
                }
            }

            // 4. Panel Inferior compacto con carrusel de rutas cuando no hay POI abierto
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
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.96f),
                        shadowElevation = 10.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, bottom = 12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(38.dp)
                                    .height(4.dp)
                                    .background(MaterialTheme.colorScheme.outlineVariant, PillShape)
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
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${puntosVisibles.size} rutas",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            PoiMapCarousel(
                                puntos = puntosVisibles,
                                onPoiClick = onPoiSelected
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Comarcas Light", showBackground = true, heightDp = 820)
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

@Preview(
    name = "Comarcas Dark",
    showBackground = true,
    heightDp = 820,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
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
