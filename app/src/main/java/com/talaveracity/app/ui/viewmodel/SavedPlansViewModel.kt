package com.talaveracity.app.ui.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.talaveracity.app.domain.model.CulturalEvent
import com.talaveracity.app.domain.model.Plan
import com.talaveracity.app.domain.model.PlanOrigen
import com.talaveracity.app.domain.model.ScheduledReminder
import com.talaveracity.app.domain.repository.CulturalRepository
import com.talaveracity.app.domain.repository.PlanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class SavedPlansTab(val label: String) {
    PARA_HACER("Para hacer"),
    RUTAS("Rutas"),
    LECTURAS("Lecturas")
}

@Immutable
data class SavedPlansUiState(
    val selectedTab: SavedPlansTab = SavedPlansTab.PARA_HACER,
    val savedTodoPlans: List<Plan> = emptyList(),
    val savedRoutePlans: List<Plan> = emptyList(),
    val savedReadings: List<CulturalEvent> = emptyList(),
    val activeReminders: List<ScheduledReminder> = emptyList()
) {
    val totalSavedCount: Int
        get() = savedTodoPlans.size + savedRoutePlans.size + savedReadings.size

    val isCurrentTabEmpty: Boolean
        get() = when (selectedTab) {
            SavedPlansTab.PARA_HACER -> savedTodoPlans.isEmpty()
            SavedPlansTab.RUTAS -> savedRoutePlans.isEmpty()
            SavedPlansTab.LECTURAS -> savedReadings.isEmpty()
        }
}

@HiltViewModel
class SavedPlansViewModel @Inject constructor(
    private val planRepository: PlanRepository,
    private val culturalRepository: CulturalRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    constructor(
        planRepository: PlanRepository,
        culturalRepository: CulturalRepository
    ) : this(planRepository, culturalRepository, SavedStateHandle())

    private val selectedTabFlow = MutableStateFlow(
        savedStateHandle.get<String>(KEY_TAB)
            ?.let { runCatching { SavedPlansTab.valueOf(it) }.getOrNull() }
            ?: SavedPlansTab.PARA_HACER
    )

    val uiState: StateFlow<SavedPlansUiState> = combine(
        selectedTabFlow,
        planRepository.observeSavedPlans(),
        culturalRepository.getSavedEvents(),
        planRepository.observeScheduledReminders()
    ) { tab, savedPlans, savedEvents, reminders ->
        val routes = savedPlans.filter(::isRoutePlan)
        val todos = savedPlans.filterNot(::isRoutePlan)
        SavedPlansUiState(
            selectedTab = tab,
            savedTodoPlans = todos,
            savedRoutePlans = routes,
            savedReadings = savedEvents,
            activeReminders = reminders
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SavedPlansUiState(selectedTab = selectedTabFlow.value)
    )

    fun selectTab(tab: SavedPlansTab) {
        savedStateHandle[KEY_TAB] = tab.name
        selectedTabFlow.value = tab
    }

    fun removePlan(plan: Plan) {
        viewModelScope.launch {
            planRepository.toggleSavePlan(plan)
        }
    }

    fun restorePlan(plan: Plan) {
        viewModelScope.launch {
            val alreadyPresent = uiState.value.savedTodoPlans.any { it.id == plan.id } ||
                uiState.value.savedRoutePlans.any { it.id == plan.id }
            if (!alreadyPresent) {
                planRepository.toggleSavePlan(plan)
            }
        }
    }

    fun removeReading(event: CulturalEvent) {
        viewModelScope.launch {
            culturalRepository.toggleSaveEvent(event)
        }
    }

    fun restoreReading(event: CulturalEvent) {
        viewModelScope.launch {
            val alreadyPresent = uiState.value.savedReadings.any { it.id == event.id }
            if (!alreadyPresent) {
                culturalRepository.toggleSaveEvent(event)
            }
        }
    }

    fun dismissReminder(planId: String) {
        viewModelScope.launch {
            planRepository.deleteReminder(planId)
        }
    }

    private fun isRoutePlan(plan: Plan): Boolean {
        return plan.origen == PlanOrigen.POI_COMARCA || plan.linkedPoiId != null
    }

    private companion object {
        const val KEY_TAB = "saved_plans_tab"
    }
}
