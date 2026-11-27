package com.talaveracity.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import kotlinx.coroutines.launch
import com.talaveracity.app.ui.components.NewsEditorialCard
import com.talaveracity.app.ui.components.TalaGoTopBar
import com.talaveracity.app.ui.viewmodel.EventosUiState
import com.talaveracity.app.ui.viewmodel.EventsViewModel

/**
 * Pantalla Principal de TalaGo ("Hoy" / "Agenda") estilo Stitch Chronicle Travel Journal.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CulturalEventsScreen(
    viewModel: EventsViewModel,
    onNavigateSection: (NavSection) -> Unit,
    onEventClick: (String) -> Unit,
    onPoiClick: (String) -> Unit = {},
    onFeedbackClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    var isSearchExpanded by rememberSaveable { mutableStateOf(false) }
    val regionalPuntos = remember { PuntoInteres.values().toList() }

    val activeNavSection = when ((uiState as? EventosUiState.Exito)?.selectedFilter) {
        NewsCategoryFilter.AGENDA -> NavSection.AGENDA
        else -> NavSection.HOY
    }

    val topSubtitle = when ((uiState as? EventosUiState.Exito)?.selectedFilter) {
        NewsCategoryFilter.AGENDA -> "AGENDA CULTURAL • TALAVERA Y COMARCA"
        NewsCategoryFilter.COMARCA -> "EXPEDICIÓN POR LAS 3 COMARCAS"
        NewsCategoryFilter.DEPORTES -> "DEPORTES • TALAVERA Y COMARCA"
        else -> "HOY • TALAVERA Y COMARCA"
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TalaGoTopBar(
                subtitle = topSubtitle,
                isOffline = false,
                isRefreshing = (uiState as? EventosUiState.Exito)?.isRefreshing == true,
                onLogoClick = {
                    viewModel.resetFilters()
                    isSearchExpanded = false
                    coroutineScope.launch {
                        listState.animateScrollToItem(0)
                    }
                },
                onSearchClick = { isSearchExpanded = !isSearchExpanded },
                onRefreshClick = { viewModel.recargarTodo() },
                onFeedbackClick = onFeedbackClick
            )
        },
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
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    ErrorContent(
                        mensaje = estado.mensaje,
                        onRetry = { viewModel.recargarTodo() }
                    )
                }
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
                            top = 10.dp,
                            bottom = 96.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            AnimatedVisibility(visible = isSearchExpanded || estado.searchQuery.isNotBlank()) {
                                SearchBarExpressive(
                                    query = estado.searchQuery,
                                    onQueryChange = { viewModel.actualizarBusqueda(it) }
                                )
                            }
                        }

                        item {
                            CategoryChipsRow(
                                selectedFilter = estado.selectedFilter,
                                onFilterSelected = { viewModel.seleccionarFiltro(it) }
                            )
                        }

                        if (estado.searchQuery.isBlank() && heroNews != null) {
                            item {
                                BentoDailySummary(
                                    heroNews = heroNews,
                                    onNewsClick = onEventClick
                                )
                            }

                            item {
                                ComarcasExpeditionsCarousel(
                                    puntosComarca = regionalPuntos,
                                    onPoiClick = { punto -> onPoiClick(punto.id) },
                                    onViewMapClick = { onNavigateSection(NavSection.MAPA) }
                                )
                            }
                        }

                        if (estado.noticiasFiltradas.isEmpty()) {
                            item {
                                EmptyFilteredState(
                                    onResetClick = { viewModel.resetFilters() }
                                )
                            }
                        } else {
                            items(remainingNews, key = { it.id }) { noticia ->
                                Column(
                                    modifier = Modifier
                                        .animateItem()
                                        .padding(horizontal = 16.dp)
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
