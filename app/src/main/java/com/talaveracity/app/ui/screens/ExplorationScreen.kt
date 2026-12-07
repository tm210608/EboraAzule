package com.talaveracity.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.Configuration
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.location.LocationServices
import com.talaveracity.app.R
import com.talaveracity.app.domain.model.CoordenadaGeo
import com.talaveracity.app.domain.model.DurationBucket
import com.talaveracity.app.domain.model.PlanExperienceType
import com.talaveracity.app.domain.model.PuntoInteres
import com.talaveracity.app.domain.model.ZonaGuia
import com.talaveracity.app.ui.components.BrandTopBar
import com.talaveracity.app.ui.components.FloatingExpressiveNavBar
import com.talaveracity.app.ui.components.NavSection
import com.talaveracity.app.ui.components.OsmComarcaMap
import com.talaveracity.app.ui.components.SegmentedFanzineToggle
import com.talaveracity.app.ui.components.StampBadgeStyle
import com.talaveracity.app.ui.components.StampMonoBadge
import com.talaveracity.app.ui.theme.CobaltoOutlineWidth
import com.talaveracity.app.ui.theme.LocalTuveraColors
import com.talaveracity.app.ui.theme.MonoTagStyle
import com.talaveracity.app.ui.theme.PillShape
import com.talaveracity.app.ui.theme.TuveraTheme
import com.talaveracity.app.ui.viewmodel.ExploracionUiState
import com.talaveracity.app.ui.viewmodel.ExplorationViewMode
import com.talaveracity.app.ui.viewmodel.ExplorationViewModel
import com.talaveracity.app.ui.viewmodel.suggestedNextPoi
import com.talaveracity.app.util.IntentUtils

@Composable
fun ExplorationScreen(
    viewModel: ExplorationViewModel,
    onBack: () -> Unit,
    onNavigateSection: (NavSection) -> Unit = {},
    onOpenPoiDetail: (String) -> Unit = {},
    onFeedbackClick: () -> Unit = {},
    onThemeToggleClick: (() -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    fun resolveLastLocation() {
        runCatching {
            LocationServices.getFusedLocationProviderClient(context).lastLocation
                .addOnSuccessListener { loc ->
                    viewModel.onLocationPermissionResult(true, loc?.let { CoordenadaGeo(it.latitude, it.longitude) })
                }
                .addOnFailureListener { viewModel.onLocationPermissionResult(true, null) }
        }.onFailure { viewModel.onLocationPermissionResult(true, null) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true || perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) resolveLastLocation() else viewModel.onLocationPermissionResult(false)
    }

    val onRequestLocation: () -> Unit = {
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) resolveLastLocation()
        else permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }

    ExplorationContent(
        uiState = uiState,
        onBack = onBack,
        onViewModeSelected = viewModel::cambiarVista,
        onZonaSelected = viewModel::seleccionarZona,
        onDurationSelected = viewModel::seleccionarDuracion,
        onExperienceSelected = viewModel::seleccionarExperiencia,
        onSearchQueryChange = viewModel::actualizarBusqueda,
        onResetFilters = viewModel::resetFiltros,
        onPoiSelected = viewModel::seleccionarPuntoInteres,
        onClosePoi = viewModel::minimizarFichaPoi,
        onToggleAudio = viewModel::conmutarAudio,
        onStopAudio = viewModel::detenerAudio,
        onRequestLocation = onRequestLocation,
        onDismissLocationBanner = viewModel::dismissLocationBanner,
        onNavigateSection = onNavigateSection,
        onOpenPoiDetail = onOpenPoiDetail,
        onFeedbackClick = onFeedbackClick,
        onThemeToggleClick = onThemeToggleClick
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
    onViewModeSelected: (ExplorationViewMode) -> Unit = {},
    onDurationSelected: (DurationBucket) -> Unit = {},
    onExperienceSelected: (PlanExperienceType) -> Unit = {},
    onSearchQueryChange: (String) -> Unit = {},
    onResetFilters: () -> Unit = {},
    onRequestLocation: () -> Unit = {},
    onDismissLocationBanner: () -> Unit = {},
    onOpenPoiDetail: (String) -> Unit = {},
    onFeedbackClick: () -> Unit = {},
    onThemeToggleClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val puntosVisibles = remember(
        uiState.selectedZona, uiState.selectedDuration, uiState.selectedExperienceType, uiState.searchQuery
    ) { uiState.puntosFiltrados }
    var isSearchExpanded by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            BrandTopBar(
                onLogoClick = { isSearchExpanded = false; onResetFilters() },
                onSearchClick = { isSearchExpanded = !isSearchExpanded },
                onThemeToggleClick = onThemeToggleClick,
                onInboxClick = onFeedbackClick
            )
        },
        bottomBar = { FloatingExpressiveNavBar(currentSection = NavSection.EXPLORAR, onSectionSelected = onNavigateSection) }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).consumeWindowInsets(innerPadding)) {
            Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SegmentedFanzineToggle(options = ExplorationViewMode.entries, selectedOption = uiState.viewMode, onOptionSelected = onViewModeSelected, labelProvider = { it.label }, modifier = Modifier.weight(1f))
                    StampMonoBadge(text = "${puntosVisibles.size} ENCLAVES", style = StampBadgeStyle.ENAMEL_YELLOW)
                }
                AnimatedVisibility(visible = isSearchExpanded || uiState.searchQuery.isNotBlank()) {
                    ExplorationSearchField(query = uiState.searchQuery, onQueryChange = onSearchQueryChange)
                }
                ComarcasFilterChips(selectedZona = uiState.selectedZona, onZonaSelected = onZonaSelected)
                AnimatedVisibility(visible = uiState.showLocationBanner) {
                    LocationPermissionNoticeBanner(onRequestPermission = onRequestLocation, onDismiss = onDismissLocationBanner)
                }
            }

            AnimatedContent(
                targetState = uiState.viewMode,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier.weight(1f).clipToBounds(),
                label = "explorationViewMode"
            ) { mode ->
                when (mode) {
                    ExplorationViewMode.MAPA -> ExplorationMapPane(
                        uiState = uiState,
                        puntosVisibles = puntosVisibles,
                        onPoiSelected = onPoiSelected,
                        onClosePoi = onClosePoi,
                        onToggleAudio = onToggleAudio,
                        onStopAudio = onStopAudio,
                        onRequestLocation = onRequestLocation,
                        onOpenPoiDetail = onOpenPoiDetail,
                        onSharePoi = { punto ->
                            val text = IntentUtils.formatPlanShareText(punto.titulo, punto.zona.label, punto.duracionRuta)
                            IntentUtils.shareContent(context = context, title = punto.titulo, text = text)
                        },
                        onOpenMaps = { punto ->
                            IntentUtils.openMapLocation(context, punto.coords.latitude, punto.coords.longitude, punto.titulo)
                        }
                    )

                    ExplorationViewMode.LISTA -> ExplorationListView(
                        puntos = puntosVisibles,
                        puntoAudioActivo = uiState.puntoAudioActivo,
                        estaReproduciendoAudio = uiState.estaReproduciendoAudio,
                        onPoiClick = { onOpenPoiDetail(it.id) },
                        onOpenMaps = { IntentUtils.openMapLocation(context, it.coords.latitude, it.coords.longitude, it.titulo) },
                        onToggleAudio = { punto ->
                            if (uiState.puntoAudioActivo == punto && uiState.estaReproduciendoAudio) onStopAudio()
                            else { onPoiSelected(punto); onToggleAudio() }
                        },
                        onResetFilters = onResetFilters
                    )
                }
            }
        }
    }
}

@Composable
private fun ExplorationMapPane(
    uiState: ExploracionUiState,
    puntosVisibles: List<PuntoInteres>,
    onPoiSelected: (PuntoInteres) -> Unit,
    onClosePoi: () -> Unit,
    onToggleAudio: () -> Unit,
    onStopAudio: () -> Unit,
    onRequestLocation: () -> Unit,
    onOpenPoiDetail: (String) -> Unit,
    onSharePoi: (PuntoInteres) -> Unit,
    onOpenMaps: (PuntoInteres) -> Unit
) {
    val puntoSeleccionado = uiState.puntoInteresSeleccionado
    val nextPoi = remember(puntoSeleccionado, puntosVisibles) { puntoSeleccionado?.let { suggestedNextPoi(it, puntosVisibles) } }

    Box(modifier = Modifier.fillMaxSize().clipToBounds()) {
        OsmComarcaMap(
            puntos = puntosVisibles,
            puntoSeleccionado = puntoSeleccionado,
            selectedZona = uiState.selectedZona,
            onPoiSelected = onPoiSelected,
            modifier = Modifier.fillMaxSize().zIndex(0f)
        )

        Row(
            modifier = Modifier.align(Alignment.TopEnd).zIndex(1f).padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = PillShape, color = LocalTuveraColors.current.cardSurface.copy(alpha = 0.94f), border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline)) {
                Text(stringResource(R.string.osm_attribution), style = MonoTagStyle, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
            }
            Surface(onClick = onRequestLocation, shape = CircleShape, color = LocalTuveraColors.current.cardSurface, border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline), modifier = Modifier.size(48.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.MyLocation, contentDescription = stringResource(R.string.btn_allow_location), tint = MaterialTheme.colorScheme.primary) }
            }
        }

        AnimatedVisibility(
            visible = puntoSeleccionado != null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter).zIndex(1f)
        ) {
            puntoSeleccionado?.let { punto ->
                CompactPoiBottomSheet(
                    punto = punto,
                    suggestedNext = nextPoi,
                    estaReproduciendo = uiState.estaReproduciendoAudio,
                    onClose = onClosePoi,
                    onToggleAudio = onToggleAudio,
                    onOpenDetail = { onOpenPoiDetail(punto.id) },
                    onShare = { onSharePoi(punto) },
                    onOpenExternalMaps = { onOpenMaps(punto) },
                    onSelectNext = onPoiSelected
                )
            }
        }

        if (puntoSeleccionado == null && puntosVisibles.isNotEmpty()) {
            Column(modifier = Modifier.align(Alignment.BottomCenter).zIndex(1f).fillMaxWidth().padding(bottom = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                uiState.puntoAudioActivo?.let { audioPoi ->
                    FloatingAudioMiniPlayer(audioPoi, uiState.estaReproduciendoAudio, uiState.progresoAudio, { onPoiSelected(audioPoi) }, onToggleAudio, onStopAudio)
                }
                PoiMapCarousel(puntos = puntosVisibles, onPoiClick = onPoiSelected)
            }
        }
    }
}

@Preview(name = "Explorar Light", showBackground = true, heightDp = 820)
@Composable
private fun ExplorationContentLightPreview() {
    TuveraTheme(darkTheme = false) {
        ExplorationContent(
            uiState = ExploracionUiState(selectedZona = ZonaGuia.SIERRA_SAN_VICENTE, puntoInteresSeleccionado = PuntoInteres.PielagoSanVicente),
            onBack = {}, onZonaSelected = {}, onPoiSelected = {}, onClosePoi = {}, onToggleAudio = {}, onStopAudio = {}, onNavigateSection = {}
        )
    }
}

@Preview(name = "Explorar Dark", showBackground = true, heightDp = 820, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ExplorationContentDarkPreview() {
    TuveraTheme(darkTheme = true) {
        ExplorationContent(
            uiState = ExploracionUiState(selectedZona = ZonaGuia.LA_JARA, viewMode = ExplorationViewMode.LISTA),
            onBack = {}, onZonaSelected = {}, onPoiSelected = {}, onClosePoi = {}, onToggleAudio = {}, onStopAudio = {}, onNavigateSection = {}
        )
    }
}
