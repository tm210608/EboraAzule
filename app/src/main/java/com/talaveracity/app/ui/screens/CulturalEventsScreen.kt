package com.talaveracity.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.talaveracity.app.domain.model.NewsCategoryFilter
import com.talaveracity.app.domain.model.PuntoInteres
import com.talaveracity.app.ui.components.FloatingExpressiveNavBar
import com.talaveracity.app.ui.components.NavSection
import com.talaveracity.app.ui.components.NewsEditorialCard
import com.talaveracity.app.ui.components.TalaGoAtmosphericBackground
import com.talaveracity.app.ui.components.TalaGoEditorialHeroWordmark
import com.talaveracity.app.ui.components.TalaGoGlassTokens
import com.talaveracity.app.ui.viewmodel.EventosUiState
import com.talaveracity.app.ui.viewmodel.EventsViewModel
import com.talaveracity.app.util.IntentUtils

/**
 * Pantalla Principal de TalaGo ("Hoy" / "Agenda").
 * Fusión elegida por el usuario:
 * - Encabezado: Opción 3 (TalaGo. Serif monumental con punto dorado, subtítulo espaciado y botones en cristal).
 * - Página entera: Opción 2 (Atardecer Cerámico Translúcido con fondo cobalto-ámbar del Tajo,
 *   tarjeta Hero de bitácora, carrusel de expediciones comarcales con sellos, crónicas locales y lema UNESCO).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CulturalEventsScreen(
    viewModel: EventsViewModel,
    onNavigateSection: (NavSection) -> Unit,
    onEventClick: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val listState = rememberLazyListState()
    var isSearchExpanded by rememberSaveable { mutableStateOf(false) }
    val regionalPuntos = remember { PuntoInteres.values().toList() }

    val activeNavSection = when ((uiState as? EventosUiState.Exito)?.selectedFilter) {
        NewsCategoryFilter.AGENDA -> NavSection.AGENDA
        else -> NavSection.HOY
    }

    TalaGoAtmosphericBackground {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            containerColor = Color.Transparent,
            bottomBar = {
                FloatingExpressiveNavBar(
                    currentSection = activeNavSection,
                    onSectionSelected = onNavigateSection
                )
            }
        ) { innerPadding ->
            when (val estado = uiState) {
                is EventosUiState.Cargando -> {
                    ExpressiveBentoShimmer(
                        modifier = Modifier.padding(innerPadding)
                    )
                }

                is EventosUiState.Error -> {
                    ErrorContent(
                        mensaje = estado.mensaje,
                        onRetry = { viewModel.recargarTodo() },
                        modifier = Modifier
                            .padding(innerPadding)
                            .align(Alignment.Center)
                    )
                }

                is EventosUiState.Exito -> {
                    val heroNews = estado.noticiasFiltradas.firstOrNull()
                    val remainingNews = if (estado.searchQuery.isBlank() && heroNews != null) {
                        estado.noticiasFiltradas.drop(1)
                    } else {
                        estado.noticiasFiltradas
                    }

                    PullToRefreshBox(
                        isRefreshing = estado.isRefreshing,
                        onRefresh = { viewModel.recargarTodo() },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                top = 8.dp,
                                bottom = 96.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // 1. Encabezado de la Opción 3 (TalaGo. Serif con punto dorado y botones de cristal)
                            item {
                                val subtitle = when (estado.selectedFilter) {
                                    NewsCategoryFilter.AGENDA -> "AGENDA CULTURAL • TALAVERA Y COMARCA"
                                    NewsCategoryFilter.COMARCA -> "EXPEDICIÓN POR LAS 3 COMARCAS"
                                    else -> "TIERRAS DE TALAVERA • ACTUALIDAD Y RUTAS"
                                }
                                TopHeaderBar(
                                    subtitle = subtitle,
                                    isRefreshing = estado.isRefreshing,
                                    onSearchToggle = { isSearchExpanded = !isSearchExpanded },
                                    onRefreshClick = { viewModel.recargarTodo() }
                                )
                            }

                            // 2. Buscador Desplegable en Cristal Translúcido
                            item {
                                AnimatedVisibility(visible = isSearchExpanded || estado.searchQuery.isNotBlank()) {
                                    SearchBarExpressive(
                                        query = estado.searchQuery,
                                        onQueryChange = { viewModel.actualizarBusqueda(it) }
                                    )
                                }
                            }

                            // 3. Tarjeta Hero Principal (Opción 2: Bitácora de los Jardines del Prado)
                            if (estado.searchQuery.isBlank() && heroNews != null) {
                                item {
                                    BentoDailySummary(
                                        heroNews = heroNews,
                                        onNewsClick = onEventClick
                                    )
                                }

                                // 4. Carrusel Horizontal: Expediciones por Comarcas con Sellos (Opción 2)
                                item {
                                    ComarcasExpeditionsCarousel(
                                        puntosComarca = regionalPuntos,
                                        onPoiClick = { onNavigateSection(NavSection.MAPA) },
                                        onViewMapClick = { onNavigateSection(NavSection.MAPA) }
                                    )
                                }
                            }

                            // 5. Cabecera y Filtros de Crónicas
                            item {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 18.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "Crónicas y Actualidad",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontFamily = FontFamily.Serif,
                                                    fontSize = 20.sp
                                                ),
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFF7E7CE)
                                            )
                                            Text(
                                                text = "Fuentes locales: La Voz del Tajo & LOVE Talavera",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFFD4A338).copy(alpha = 0.85f)
                                            )
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = Color(0xFFD4A338).copy(alpha = 0.15f),
                                            border = androidx.compose.foundation.BorderStroke(
                                                0.5.dp,
                                                Color(0xFFD4A338).copy(alpha = 0.40f)
                                            )
                                        ) {
                                            Text(
                                                text = "Actualizado hoy",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFD4A338),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    CategoryChipsRow(
                                        selectedFilter = estado.selectedFilter,
                                        onFilterSelected = { viewModel.seleccionarFiltro(it) }
                                    )
                                }
                            }

                            // 6. Feed de Crónicas y Noticias en Cristal Esmerilado (Opción 2)
                            if (estado.noticiasFiltradas.isEmpty()) {
                                item {
                                    EmptyFilteredState(
                                        onResetClick = {
                                            viewModel.actualizarBusqueda("")
                                            viewModel.seleccionarFiltro(NewsCategoryFilter.TODO)
                                        }
                                    )
                                }
                            } else {
                                items(remainingNews, key = { it.id }) { noticia ->
                                    Column(
                                        modifier = Modifier
                                            .animateItem()
                                            .padding(horizontal = 18.dp)
                                    ) {
                                        NewsEditorialCard(
                                            news = noticia,
                                            isSaved = estado.idsEventosGuardados.contains(noticia.id),
                                            onSaveToggle = { viewModel.conmutarGuardadoEvento(noticia) },
                                            onClick = { onEventClick(noticia.id) },
                                            context = context
                                        )
                                    }
                                }
                            }

                            // 7. Lema Cultural UNESCO de Talavera de la Reina (Opción 2)
                            item {
                                TalaveraUnescoBanner(
                                    modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Cabecera Superior (Opción 3 elegida):
 * - Wordmark TalaGo. en Serif con punto cerámico dorado.
 * - Subtítulo comarcal espaciado en mayúsculas.
 * - Botones circulares de cristal translúcido para búsqueda y refresco.
 */
@Composable
private fun TopHeaderBar(
    subtitle: String,
    isRefreshing: Boolean,
    onSearchToggle: () -> Unit,
    onRefreshClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TalaGoEditorialHeroWordmark(
            subtitle = subtitle,
            modifier = Modifier.weight(1f)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xFF0A2B5E).copy(alpha = 0.70f),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD4A338).copy(alpha = 0.35f)),
                shadowElevation = 3.dp,
                modifier = Modifier.size(40.dp)
            ) {
                IconButton(onClick = onSearchToggle) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Buscar crónicas o pueblos",
                        tint = Color(0xFFD4A338),
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = Color(0xFF0A2B5E).copy(alpha = 0.70f),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD4A338).copy(alpha = 0.35f)),
                shadowElevation = 3.dp,
                modifier = Modifier.size(40.dp)
            ) {
                IconButton(
                    onClick = onRefreshClick,
                    enabled = !isRefreshing
                ) {
                    if (isRefreshing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = Color(0xFFD4A338)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Actualizar noticias",
                            tint = Color(0xFFD4A338),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}
