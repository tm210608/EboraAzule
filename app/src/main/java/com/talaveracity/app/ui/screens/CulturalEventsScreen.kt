package com.talaveracity.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.talaveracity.app.domain.model.NewsCategoryFilter
import com.talaveracity.app.ui.components.FloatingExpressiveNavBar
import com.talaveracity.app.ui.components.NavSection
import com.talaveracity.app.ui.components.NewsEditorialCard
import com.talaveracity.app.ui.theme.ExpressiveMotion
import com.talaveracity.app.ui.theme.PillShape
import com.talaveracity.app.ui.viewmodel.EventosUiState
import com.talaveracity.app.ui.viewmodel.EventsViewModel
import com.talaveracity.app.util.IntentUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Pantalla Principal Informativa de TalaveraCity ("Hoy").
 * Diseñada para consultar en segundos la actualidad diaria de Talavera de la Reina y su Comarca.
 * Oculta suavemente la barra de navegación inferior al deslizar hacia abajo para no tapar noticias.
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
    var isNavBarVisible by rememberSaveable { mutableStateOf(true) }

    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < -8f) {
                    isNavBarVisible = false
                } else if (available.y > 8f) {
                    isNavBarVisible = true
                }
                return Offset.Zero
            }
        }
    }

    val isAtTop by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset <= 10
        }
    }
    val showNavBar = isNavBarVisible || isAtTop

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        when (val estado = uiState) {
            is EventosUiState.Cargando -> {
                ExpressiveBentoShimmer()
            }

            is EventosUiState.Error -> {
                ErrorContent(
                    mensaje = estado.mensaje,
                    onRetry = { viewModel.recargarTodo() },
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            is EventosUiState.Exito -> {
                val heroNews = estado.noticiasOficiales.firstOrNull()
                val comarcaNews = estado.noticiasOficiales.find { it.categoryTag == "COMARCA" }
                    ?: estado.noticiasOficiales.getOrNull(1)

                val isDefaultView = estado.searchQuery.isBlank() &&
                        estado.selectedFilter == NewsCategoryFilter.TODO

                PullToRefreshBox(
                    isRefreshing = estado.isRefreshing,
                    onRefresh = { viewModel.recargarTodo() },
                    modifier = Modifier.fillMaxSize()
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .nestedScroll(nestedScrollConnection),
                        contentPadding = PaddingValues(
                            top = 8.dp,
                            bottom = 110.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Cabecera Editorial Superior
                        item {
                            TopHeaderBar(
                                isRefreshing = estado.isRefreshing,
                                onRefreshClick = { viewModel.recargarTodo() }
                            )
                        }

                        // Buscador Instantáneo
                        item {
                            SearchBarExpressive(
                                query = estado.searchQuery,
                                onQueryChange = { viewModel.actualizarBusqueda(it) }
                            )
                        }

                        // Chips de Categoría
                        item {
                            CategoryChipsRow(
                                selectedFilter = estado.selectedFilter,
                                onFilterSelected = { viewModel.seleccionarFiltro(it) }
                            )
                        }

                        // Bento Grid Diario + Pulso Diario (visible en portada inicial sin búsqueda)
                        if (isDefaultView && estado.noticiasOficiales.isNotEmpty()) {
                            item {
                                DailyPulseBar(
                                    onPharmaciesClick = {
                                        IntentUtils.openWebUrl(
                                            context,
                                            "https://www.coftoledo.com/guardias.asp"
                                        )
                                    },
                                    onTajoGuideClick = { onNavigateSection(NavSection.MAPA) },
                                    onAgendaClick = { viewModel.seleccionarFiltro(NewsCategoryFilter.AGENDA) }
                                )
                            }
                            item {
                                BentoDailySummary(
                                    heroNews = heroNews,
                                    comarcaNews = comarcaNews,
                                    totalSaved = estado.idsEventosGuardados.size,
                                    onNewsClick = onEventClick,
                                    onSavedClick = { onNavigateSection(NavSection.GUARDADOS) }
                                )
                            }
                        }

                        // Título de la Sección de Noticias
                        item {
                            val sectionTitle = when {
                                estado.searchQuery.isNotBlank() -> "Resultados de búsqueda"
                                estado.selectedFilter != NewsCategoryFilter.TODO -> "Noticias: ${estado.selectedFilter.label}"
                                else -> "Últimas Noticias del Día"
                            }
                            Text(
                                text = sectionTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                            )
                        }

                        // Listado Editorial de Noticias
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
                            items(estado.noticiasFiltradas, key = { it.id }) { noticia ->
                                NewsEditorialCard(
                                    news = noticia,
                                    isSaved = estado.idsEventosGuardados.contains(noticia.id),
                                    onSaveToggle = { viewModel.conmutarGuardadoEvento(noticia) },
                                    onClick = { onEventClick(noticia.id) },
                                    context = context,
                                    modifier = Modifier
                                        .animateItem()
                                        .padding(horizontal = 20.dp)
                                    )
                            }
                        }
                    }
                }
            }
        }

        // Barra Flotante de Navegación M3 Expressive con animación de auto-ocultación al deslizar
        AnimatedVisibility(
            visible = showNavBar,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = ExpressiveMotion.SnappyOffsetSpring
            ) + fadeIn(),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = ExpressiveMotion.SnappyOffsetSpring
            ) + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            FloatingExpressiveNavBar(
                currentSection = NavSection.HOY,
                onSectionSelected = onNavigateSection
            )
        }
    }
}

@Composable
private fun TopHeaderBar(
    isRefreshing: Boolean,
    onRefreshClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormat = SimpleDateFormat("EEEE, d 'de' MMMM", Locale.forLanguageTag("es-ES"))
    val todayText = dateFormat.format(Date()).replaceFirstChar { it.uppercase() }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = todayText,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = PillShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "TC",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "TalaveraCity",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        IconButton(
            onClick = onRefreshClick,
            enabled = !isRefreshing,
            modifier = Modifier
                .size(42.dp)
                .background(MaterialTheme.colorScheme.surfaceContainer, CircleShape)
        ) {
            if (isRefreshing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Actualizar noticias",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
