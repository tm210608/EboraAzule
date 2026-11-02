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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import com.talaveracity.app.R
import com.talaveracity.app.domain.model.ZonaGuia
import com.talaveracity.app.ui.components.FloatingExpressiveNavBar
import com.talaveracity.app.ui.components.NavSection
import com.talaveracity.app.ui.theme.PillShape
import com.talaveracity.app.ui.viewmodel.ExplorationViewModel

/**
 * Pantalla de Mapa y Guía Interactiva 2.0 de Talavera y su Comarca.
 * Sincroniza la cámara del mapa con los chips de comarca, carrusel inferior de POIs y Mini-Player de audio.
 */
@Composable
fun ExplorationScreen(
    viewModel: ExplorationViewModel,
    onBack: () -> Unit,
    onNavigateSection: (NavSection) -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val puntoSeleccionado = uiState.puntoInteresSeleccionado

    val centroComarca = LatLng(39.9583, -4.8322)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(centroComarca, 11f)
    }

    // Animar cámara automáticamente al cambiar de ZonaGuia
    LaunchedEffect(uiState.selectedZona) {
        runCatching {
            cameraPositionState.animate(
                CameraUpdateFactory.newLatLngZoom(
                    uiState.selectedZona.centerCoords,
                    uiState.selectedZona.defaultZoom
                ),
                durationMs = 700
            )
        }
    }

    // Animar cámara automáticamente al seleccionar un Punto de Interés
    LaunchedEffect(puntoSeleccionado) {
        puntoSeleccionado?.let { punto ->
            runCatching {
                cameraPositionState.animate(
                    CameraUpdateFactory.newLatLngZoom(punto.coords, 14.8f),
                    durationMs = 650
                )
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(
                mapStyleOptions = runCatching {
                    MapStyleOptions.loadRawResourceStyle(context, R.raw.map_style)
                }.getOrNull(),
                isMyLocationEnabled = false
            ),
            uiSettings = MapUiSettings(
                zoomControlsEnabled = false,
                myLocationButtonEnabled = false,
                compassEnabled = true
            )
        ) {
            uiState.puntosFiltrados.forEach { punto ->
                val markerState = rememberMarkerState(key = punto.id, position = punto.coords)
                Marker(
                    state = markerState,
                    title = punto.titulo,
                    snippet = "${punto.municipio} • Toca para ver audio-guía",
                    onClick = {
                        viewModel.seleccionarPuntoInteres(punto)
                        false
                    }
                )
            }
        }

        // Cabecera Superior con Selector de Zonas
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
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
                        onClick = { viewModel.seleccionarZona(zona) },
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
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                        ),
                        border = null
                    )
                }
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
                    onClose = { viewModel.minimizarFichaPoi() },
                    estaReproduciendo = uiState.estaReproduciendoAudio,
                    progreso = uiState.progresoAudio,
                    onToggleAudio = { viewModel.conmutarAudio() }
                )
            }
        }

        // Vista inferior cuando la ficha está cerrada: Mini-Player + Carrusel Sincronizado + Barra Flotante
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
                        onExpand = { viewModel.seleccionarPuntoInteres(audioPoi) },
                        onToggleAudio = { viewModel.conmutarAudio() },
                        onStop = { viewModel.detenerAudio() }
                    )
                }

                PoiMapCarousel(
                    puntos = uiState.puntosFiltrados,
                    onPoiClick = { viewModel.seleccionarPuntoInteres(it) }
                )

                FloatingExpressiveNavBar(
                    currentSection = NavSection.MAPA,
                    onSectionSelected = onNavigateSection
                )
            }
        }
    }
}
