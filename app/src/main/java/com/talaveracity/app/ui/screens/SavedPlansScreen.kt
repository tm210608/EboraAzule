package com.talaveracity.app.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.talaveracity.app.R
import com.talaveracity.app.domain.model.CulturalEvent
import com.talaveracity.app.domain.model.Plan
import com.talaveracity.app.domain.model.PlanCoste
import com.talaveracity.app.domain.model.PlanMomento
import com.talaveracity.app.domain.model.PlanOrigen
import com.talaveracity.app.domain.model.PlanVibra
import com.talaveracity.app.domain.model.ScheduledReminder
import com.talaveracity.app.domain.model.ZonaGuia
import com.talaveracity.app.ui.components.BrandTopBar
import com.talaveracity.app.ui.components.FloatingExpressiveNavBar
import com.talaveracity.app.ui.components.NavSection
import com.talaveracity.app.ui.components.SegmentedFanzineToggle
import com.talaveracity.app.ui.components.StampBadgeStyle
import com.talaveracity.app.ui.components.StampMonoBadge
import com.talaveracity.app.ui.theme.TuveraTheme
import com.talaveracity.app.ui.viewmodel.SavedPlansTab
import com.talaveracity.app.ui.viewmodel.SavedPlansUiState
import com.talaveracity.app.ui.viewmodel.SavedPlansViewModel
import com.talaveracity.app.util.IntentUtils
import kotlinx.coroutines.launch

@Composable
fun SavedPlansScreen(
    viewModel: SavedPlansViewModel,
    onNavigateSection: (NavSection) -> Unit,
    onPlanClick: (String) -> Unit,
    onPoiClick: (String) -> Unit,
    onEventClick: (String) -> Unit,
    onFeedbackClick: () -> Unit = {},
    onThemeToggleClick: (() -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val removedLabel = stringResource(R.string.snackbar_plan_removed)
    val undoLabel = stringResource(R.string.action_undo)

    SavedPlansContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onNavigateSection = onNavigateSection,
        onTabSelected = viewModel::selectTab,
        onOpenPlan = { plan ->
            if (plan.linkedPoiId != null) {
                onPoiClick(plan.linkedPoiId)
            } else {
                onPlanClick(plan.id)
            }
        },
        onOpenPlanMap = { plan ->
            val coords = plan.coordinates
            if (coords != null) {
                IntentUtils.openMapLocation(
                    context = context,
                    latitude = coords.latitude,
                    longitude = coords.longitude,
                    label = plan.title
                )
            }
        },
        onRemovePlan = { plan ->
            viewModel.removePlan(plan)
            coroutineScope.launch {
                val res = snackbarHostState.showSnackbar(
                    message = removedLabel,
                    actionLabel = undoLabel,
                    duration = SnackbarDuration.Short
                )
                if (res == SnackbarResult.ActionPerformed) {
                    viewModel.restorePlan(plan)
                }
            }
        },
        onEventClick = onEventClick,
        onRemoveReading = { event ->
            viewModel.removeReading(event)
            coroutineScope.launch {
                val res = snackbarHostState.showSnackbar(
                    message = removedLabel,
                    actionLabel = undoLabel,
                    duration = SnackbarDuration.Short
                )
                if (res == SnackbarResult.ActionPerformed) {
                    viewModel.restoreReading(event)
                }
            }
        },
        onOpenReminder = { reminder -> onPlanClick(reminder.planId) },
        onDismissReminder = viewModel::dismissReminder,
        onFeedbackClick = onFeedbackClick,
        onThemeToggleClick = onThemeToggleClick
    )
}

@Composable
fun SavedPlansContent(
    uiState: SavedPlansUiState,
    snackbarHostState: SnackbarHostState,
    onNavigateSection: (NavSection) -> Unit,
    onTabSelected: (SavedPlansTab) -> Unit,
    onOpenPlan: (Plan) -> Unit,
    onOpenPlanMap: (Plan) -> Unit,
    onRemovePlan: (Plan) -> Unit,
    onEventClick: (String) -> Unit,
    onRemoveReading: (CulturalEvent) -> Unit,
    onOpenReminder: (ScheduledReminder) -> Unit,
    onDismissReminder: (String) -> Unit,
    modifier: Modifier = Modifier,
    onFeedbackClick: () -> Unit = {},
    onThemeToggleClick: (() -> Unit)? = null
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            BrandTopBar(
                subtitle = "MIS PLANES · ${uiState.totalSavedCount} GUARDADOS",
                isOffline = true,
                onLogoClick = { onNavigateSection(NavSection.HOY) },
                onThemeToggleClick = onThemeToggleClick,
                onInboxClick = onFeedbackClick
            )
        },
        bottomBar = {
            FloatingExpressiveNavBar(
                currentSection = NavSection.MIS_PLANES,
                onSectionSelected = onNavigateSection
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
            contentPadding = PaddingValues(top = 12.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.nav_mis_planes),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    StampMonoBadge(
                        text = stringResource(R.string.saved_offline_badge),
                        style = StampBadgeStyle.COPPER_GREEN
                    )
                }
            }

            item {
                SegmentedFanzineToggle(
                    options = SavedPlansTab.entries,
                    selectedOption = uiState.selectedTab,
                    onOptionSelected = onTabSelected,
                    labelProvider = { it.label },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            if (uiState.activeReminders.isNotEmpty()) {
                items(uiState.activeReminders, key = { "rem_${it.planId}" }) { reminder ->
                    ActiveReminderBanner(
                        reminder = reminder,
                        onOpenPlan = { onOpenReminder(reminder) },
                        onDismiss = { onDismissReminder(reminder.planId) }
                    )
                }
            }

            if (uiState.isCurrentTabEmpty) {
                item {
                    SavedPlansEmptyState(
                        onExploreClick = { onNavigateSection(NavSection.HOY) }
                    )
                }
            } else {
                when (uiState.selectedTab) {
                    SavedPlansTab.PARA_HACER -> {
                        items(uiState.savedTodoPlans, key = { it.id }) { plan ->
                            SavedPlanCard(
                                plan = plan,
                                onOpenPlan = { onOpenPlan(plan) },
                                onOpenMap = plan.coordinates?.let { { onOpenPlanMap(plan) } },
                                onRemove = { onRemovePlan(plan) },
                                modifier = Modifier.animateItem()
                            )
                        }
                    }

                    SavedPlansTab.RUTAS -> {
                        items(uiState.savedRoutePlans, key = { it.id }) { plan ->
                            SavedPlanCard(
                                plan = plan,
                                onOpenPlan = { onOpenPlan(plan) },
                                onOpenMap = plan.coordinates?.let { { onOpenPlanMap(plan) } },
                                onRemove = { onRemovePlan(plan) },
                                modifier = Modifier.animateItem()
                            )
                        }
                    }

                    SavedPlansTab.LECTURAS -> {
                        items(uiState.savedReadings, key = { it.id }) { event ->
                            SavedReadingCard(
                                event = event,
                                onClick = { onEventClick(event.id) },
                                onRemove = { onRemoveReading(event) },
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                }
            }
        }
    }
}

private val PreviewSavedPlan = Plan(
    id = "evergreen_murales",
    title = "Ruta de Murales Cerámicos + Tapeo",
    summary = "Paseo por el casco y tapas en Plaza del Pan",
    description = "Murales gigantes de cerámica y tapeo tranquilo.",
    momento = PlanMomento.HOY,
    vibras = setOf(PlanVibra.GRATIS, PlanVibra.TAPEO_GASTRO),
    coste = PlanCoste.GRATIS,
    priceLabel = "Gratis",
    location = "Talavera Centro",
    zona = ZonaGuia.TALAVERA_CIUDAD,
    durationLabel = "2h",
    scheduleLabel = "Todo el día",
    sourceName = "Guía Tuverah",
    origen = PlanOrigen.EVERGREEN
)

@Preview(name = "Mis Planes Light", showBackground = true, heightDp = 820)
@Composable
private fun SavedPlansLightPreview() {
    TuveraTheme(darkTheme = false) {
        SavedPlansContent(
            uiState = SavedPlansUiState(
                selectedTab = SavedPlansTab.PARA_HACER,
                savedTodoPlans = listOf(PreviewSavedPlan),
                activeReminders = listOf(
                    ScheduledReminder(
                        planId = "evergreen_acustico",
                        planTitle = "Acústico en el Puente Romano",
                        zoneLabel = "Talavera Ciudad",
                        triggerAtMillis = 0L,
                        scheduleLabel = "Sáb 20:00"
                    )
                )
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onNavigateSection = {},
            onTabSelected = {},
            onOpenPlan = {},
            onOpenPlanMap = {},
            onRemovePlan = {},
            onEventClick = {},
            onRemoveReading = {},
            onOpenReminder = {},
            onDismissReminder = {}
        )
    }
}

@Preview(
    name = "Mis Planes Dark Empty",
    showBackground = true,
    heightDp = 820,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun SavedPlansDarkPreview() {
    TuveraTheme(darkTheme = true) {
        SavedPlansContent(
            uiState = SavedPlansUiState(selectedTab = SavedPlansTab.RUTAS),
            snackbarHostState = remember { SnackbarHostState() },
            onNavigateSection = {},
            onTabSelected = {},
            onOpenPlan = {},
            onOpenPlanMap = {},
            onRemovePlan = {},
            onEventClick = {},
            onRemoveReading = {},
            onOpenReminder = {},
            onDismissReminder = {}
        )
    }
}
