package com.talaveracity.app.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.talaveracity.app.domain.model.CulturalEvent
import com.talaveracity.app.domain.model.Plan
import com.talaveracity.app.domain.model.PlanCoste
import com.talaveracity.app.domain.model.PlanMomento
import com.talaveracity.app.domain.model.PlanOrigen
import com.talaveracity.app.domain.model.PlanVibra
import com.talaveracity.app.domain.model.WeatherSummary
import com.talaveracity.app.domain.model.ZonaGuia
import com.talaveracity.app.ui.components.BrandTopBar
import com.talaveracity.app.ui.theme.LocalTuveraColors
import com.talaveracity.app.ui.theme.TuveraTheme
import com.talaveracity.app.ui.viewmodel.HoyUiState
import com.talaveracity.app.ui.viewmodel.HoyViewModel
import kotlinx.coroutines.launch

/**
 * Pantalla principal estrella de Tuverah: "¿Qué hago hoy?".
 */
@Composable
fun HoyScreen(
    onPlanClick: (String) -> Unit,
    onPoiClick: (String) -> Unit = {},
    onEventClick: (String) -> Unit = {},
    onNavigateToNewsServices: () -> Unit = {},
    onNavigateToExplorar: () -> Unit = {},
    onOpenFeedback: () -> Unit = {},
    onThemeToggleClick: (() -> Unit)? = null,
    isDarkTheme: Boolean = LocalTuveraColors.current.isDark,
    bottomBar: @Composable () -> Unit = {},
    viewModel: HoyViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    HoyContent(
        uiState = uiState,
        listState = listState,
        isDarkTheme = isDarkTheme,
        bottomBar = bottomBar,
        onLogoClick = {
            viewModel.resetFilters()
            coroutineScope.launch { listState.animateScrollToItem(0) }
        },
        onSearchToggle = viewModel::toggleSearchBar,
        onSearchQueryChange = viewModel::updateSearchQuery,
        onThemeToggleClick = onThemeToggleClick,
        onOpenFeedback = onOpenFeedback,
        onRefresh = viewModel::refresh,
        onSelectMomento = viewModel::selectMomento,
        onSelectVibra = viewModel::selectVibra,
        onSurpriseMe = viewModel::surpriseMe,
        onDismissSurprise = viewModel::dismissSurprise,
        onResetFilters = viewModel::resetFilters,
        onToggleSavePlan = viewModel::toggleSavePlan,
        onPlanClick = { plan ->
            if (plan.linkedPoiId != null && plan.origen == PlanOrigen.POI_COMARCA) {
                onPoiClick(plan.linkedPoiId)
            } else {
                onPlanClick(plan.id)
            }
        },
        onEventClick = onEventClick,
        onNavigateToNewsServices = onNavigateToNewsServices,
        onNavigateToExplorar = onNavigateToExplorar
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HoyContent(
    uiState: HoyUiState,
    onLogoClick: () -> Unit,
    onSearchToggle: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenFeedback: () -> Unit,
    onRefresh: () -> Unit,
    onSelectMomento: (PlanMomento?) -> Unit,
    onSelectVibra: (PlanVibra?) -> Unit,
    onSurpriseMe: () -> Unit,
    onDismissSurprise: () -> Unit,
    onResetFilters: () -> Unit,
    onToggleSavePlan: (Plan) -> Unit,
    onPlanClick: (Plan) -> Unit,
    onEventClick: (String) -> Unit,
    onNavigateToNewsServices: () -> Unit,
    onNavigateToExplorar: () -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    isDarkTheme: Boolean = LocalTuveraColors.current.isDark,
    onThemeToggleClick: (() -> Unit)? = null,
    bottomBar: @Composable () -> Unit = {}
) {
    val headerCopy = remember { resolveHoyHeaderCopy() }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            BrandTopBar(
                isOffline = uiState.isOffline,
                isDarkTheme = isDarkTheme,
                onLogoClick = onLogoClick,
                onSearchClick = onSearchToggle,
                onThemeToggleClick = onThemeToggleClick,
                onInboxClick = onOpenFeedback
            )
        },
        bottomBar = bottomBar
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(innerPadding)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = innerPadding.calculateTopPadding() + 14.dp,
                    bottom = innerPadding.calculateBottomPadding() + 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item(key = "header") {
                    HoyContextualHeader(
                        headerCopy = headerCopy,
                        weatherSummary = uiState.weatherSummary,
                        isOffline = uiState.isOffline,
                        isRefreshing = uiState.isRefreshing,
                        onRetry = onRefresh
                    )
                }

                item(key = "search_bar") {
                    HoyInlineSearchBar(
                        visible = uiState.isSearchVisible,
                        query = uiState.searchQuery,
                        onQueryChange = onSearchQueryChange,
                        onClose = onSearchToggle
                    )
                }

                item(key = "filters_and_surprise") {
                    HoyFilterAndSurpriseBar(
                        selectedMomento = uiState.selectedMomento,
                        hasCandidates = uiState.plans.isNotEmpty(),
                        onSelectMomento = onSelectMomento,
                        onSurpriseMe = onSurpriseMe
                    )
                }

                if (uiState.surprisePlan != null) {
                    item(key = "surprise_result") {
                        HoySurpriseResultCard(
                            plan = uiState.surprisePlan,
                            isSaved = uiState.surprisePlan.id in uiState.savedPlanIds,
                            canPickAnother = uiState.plans.size >= 2,
                            onOpenPlan = { onPlanClick(uiState.surprisePlan) },
                            onPickAnother = onSurpriseMe,
                            onToggleSave = { onToggleSavePlan(uiState.surprisePlan) },
                            onDismiss = onDismissSurprise
                        )
                    }
                }

                when {
                    uiState.isLoading && uiState.plans.isEmpty() -> {
                        item(key = "loading_skeleton") { HoyLoadingSkeleton() }
                    }

                    uiState.plans.isEmpty() -> {
                        item(key = "empty_state") {
                            HoyEmptyStateCard(
                                searchQuery = uiState.searchQuery,
                                onResetFilters = onResetFilters
                            )
                        }
                    }

                    else -> {
                        val headlineHero = uiState.featuredHeadline
                        val hero = uiState.featuredPlan
                        val activeHeadlineHero = headlineHero?.takeIf {
                            uiState.selectedMomento == null &&
                                uiState.searchQuery.isBlank() &&
                                (hero == null || (hero.origen != PlanOrigen.CURADO_REMOTO && hero.origen != PlanOrigen.RSS_OCIO))
                        }

                        if (activeHeadlineHero != null) {
                            item(key = "hero_headline_${activeHeadlineHero.id}") {
                                HoyHeroHeadlineCard(
                                    event = activeHeadlineHero,
                                    onClick = { onEventClick(activeHeadlineHero.id) }
                                )
                            }
                            if (hero != null) {
                                item(key = "demoted_hero_${hero.id}") {
                                    HoyPlanRowCard(
                                        plan = hero,
                                        isSaved = hero.id in uiState.savedPlanIds,
                                        onClick = { onPlanClick(hero) },
                                        onToggleSave = { onToggleSavePlan(hero) }
                                    )
                                }
                            }
                        } else if (hero != null) {
                            item(key = "hero_${hero.id}") {
                                HoyHeroBentoCard(
                                    plan = hero,
                                    isSaved = hero.id in uiState.savedPlanIds,
                                    onClick = { onPlanClick(hero) },
                                    onToggleSave = { onToggleSavePlan(hero) }
                                )
                            }
                        }

                        if (uiState.comarcaEscapes.isNotEmpty()) {
                            item(key = "comarca_escapes") {
                                HoyComarcaEscapesRow(
                                    escapes = uiState.comarcaEscapes,
                                    onPlanClick = onPlanClick,
                                    onNavigateToExplorar = onNavigateToExplorar
                                )
                            }
                        }

                        if (uiState.regularPlans.isNotEmpty()) {
                            item(key = "more_plans_header") {
                                HoySectionHeader(
                                    tag = "",
                                    title = "Más planes"
                                )
                            }
                            items(uiState.regularPlans, key = { it.id }) { plan ->
                                HoyPlanRowCard(
                                    plan = plan,
                                    isSaved = plan.id in uiState.savedPlanIds,
                                    onClick = { onPlanClick(plan) },
                                    onToggleSave = { onToggleSavePlan(plan) }
                                )
                            }
                        }
                    }
                }

                item(key = "support_press") {
                    Spacer(modifier = Modifier.height(4.dp))
                    HoySupportPressBlock(
                        headlines = uiState.supportHeadlines,
                        onEventClick = onEventClick,
                        onNavigateToNewsServices = onNavigateToNewsServices,
                        onOpenFeedback = onOpenFeedback
                    )
                }
            }
        }
    }
}

private fun previewHoyState(): HoyUiState {
    val hero = Plan(
        id = "evergreen_tapeo_plaza_pan",
        title = "Tapeo y tardeo por la Plaza del Pan",
        summary = "Terrazas frente a la Colegiata, cañas y paseo por el casco antiguo.",
        description = "Arranca en la Plaza del Pan y sigue por calle Carnicerías.",
        momento = PlanMomento.HOY,
        vibras = setOf(PlanVibra.CON_COLEGAS, PlanVibra.TAPEO_GASTRO),
        coste = PlanCoste.LOW_COST,
        priceLabel = "10–18 €",
        location = "Casco Antiguo, Talavera",
        zona = ZonaGuia.TALAVERA_CIUDAD,
        durationLabel = "2h 30m",
        scheduleLabel = "HOY · 19:30",
        sourceName = "Selección Tuverah",
        origen = PlanOrigen.EVERGREEN,
        isFeatured = true
    )
    val escape = Plan(
        id = "evergreen_cazalegas",
        title = "Atardecer y piragua en Cazalegas",
        summary = "A 15 minutos con vista abierta a San Vicente.",
        description = "Paseo llano junto al embalse.",
        momento = PlanMomento.ESTE_FINDE,
        vibras = setOf(PlanVibra.GRATIS, PlanVibra.AIRE_LIBRE, PlanVibra.ESCAPADA_COMARCA),
        coste = PlanCoste.GRATIS,
        priceLabel = "Gratis",
        location = "Embalse de Cazalegas",
        zona = ZonaGuia.SIERRA_SAN_VICENTE,
        durationLabel = "2h",
        scheduleLabel = "FINDE · TARDE",
        sourceName = "Selección Tuverah",
        origen = PlanOrigen.EVERGREEN
    )
    val cityPlan = Plan(
        id = "evergreen_puente_romano",
        title = "Atardecer en el Puente Romano",
        summary = "Paseo fácil junto al Tajo.",
        description = "Senda fluvial de la Isla Grande.",
        momento = PlanMomento.HOY,
        vibras = setOf(PlanVibra.GRATIS, PlanVibra.AIRE_LIBRE),
        coste = PlanCoste.GRATIS,
        priceLabel = "Gratis",
        location = "Puente Viejo, Talavera",
        zona = ZonaGuia.TALAVERA_CIUDAD,
        durationLabel = "1h 15m",
        scheduleLabel = "HOY · OCASO",
        sourceName = "Selección Tuverah",
        origen = PlanOrigen.EVERGREEN
    )
    val headline = CulturalEvent(
        id = "n1",
        title = "Talavera acoge este sábado el encuentro de ilustradores jóvenes",
        date = "Hace 2 h",
        location = "Talavera de la Reina",
        imageUrl = "",
        description = "Cita cultural en el centro.",
        sourceName = "La Voz del Tajo"
    )
    return HoyUiState(
        isLoading = false,
        plans = listOf(hero, escape, cityPlan),
        featuredPlan = hero,
        comarcaEscapes = listOf(escape),
        regularPlans = listOf(cityPlan),
        savedPlanIds = setOf(hero.id),
        weatherSummary = WeatherSummary(22, "Despejado", true, "Buen tiempo", 0L),
        supportHeadlines = listOf(headline)
    )
}

@Preview(name = "HoyScreen Light", showBackground = true, heightDp = 920)
@Composable
private fun HoyScreenLightPreview() {
    TuveraTheme(darkTheme = false) {
        HoyContent(
            uiState = previewHoyState(),
            onLogoClick = {}, onSearchToggle = {}, onSearchQueryChange = {},
            onOpenFeedback = {}, onRefresh = {}, onSelectMomento = {}, onSelectVibra = {},
            onSurpriseMe = {}, onDismissSurprise = {}, onResetFilters = {},
            onToggleSavePlan = {}, onPlanClick = {}, onEventClick = {},
            onNavigateToNewsServices = {}, onNavigateToExplorar = {}
        )
    }
}

@Preview(
    name = "HoyScreen Dark",
    showBackground = true,
    heightDp = 920,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun HoyScreenDarkPreview() {
    TuveraTheme(darkTheme = true) {
        HoyContent(
            uiState = previewHoyState().copy(isOffline = true),
            onLogoClick = {}, onSearchToggle = {}, onSearchQueryChange = {},
            onOpenFeedback = {}, onRefresh = {}, onSelectMomento = {}, onSelectVibra = {},
            onSurpriseMe = {}, onDismissSurprise = {}, onResetFilters = {},
            onToggleSavePlan = {}, onPlanClick = {}, onEventClick = {},
            onNavigateToNewsServices = {}, onNavigateToExplorar = {}
        )
    }
}
