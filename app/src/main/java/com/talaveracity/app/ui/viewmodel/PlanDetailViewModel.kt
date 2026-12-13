package com.talaveracity.app.ui.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.talaveracity.app.domain.model.Plan
import com.talaveracity.app.domain.model.ScheduledReminder
import com.talaveracity.app.domain.repository.PlanRepository
import com.talaveracity.app.util.NotificationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

enum class PlanDetailFeedback {
    SAVED,
    REMOVED,
    REMINDER_SET,
    REMINDER_REMOVED
}

@Immutable
data class PlanDetailUiState(
    val isLoading: Boolean = true,
    val plan: Plan? = null,
    val isSaved: Boolean = false,
    val isReminderSet: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class PlanDetailViewModel @Inject constructor(
    private val planRepository: PlanRepository,
    private val notificationHelper: NotificationHelper,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    companion object {
        const val ARG_PLAN_ID = "planId"
        val DEFAULT_REMINDER_DELAY_MILLIS: Long = TimeUnit.MINUTES.toMillis(30)
    }

    private val _uiState = MutableStateFlow(PlanDetailUiState())
    val uiState: StateFlow<PlanDetailUiState> = _uiState.asStateFlow()

    private val _feedbackEvents = Channel<PlanDetailFeedback>(Channel.BUFFERED)
    val feedbackEvents = _feedbackEvents.receiveAsFlow()

    private var loadedPlanId: String? = null
    private var observerJob: Job? = null

    init {
        val initialPlanId = savedStateHandle.get<String>(ARG_PLAN_ID)
        if (!initialPlanId.isNullOrBlank()) {
            loadPlan(initialPlanId)
        }
    }

    fun loadPlan(planId: String) {
        if (planId.isBlank()) {
            _uiState.value = PlanDetailUiState(
                isLoading = false,
                errorMessage = "No se pudo identificar este plan."
            )
            return
        }

        if (loadedPlanId == planId && _uiState.value.plan != null) return
        loadedPlanId = planId
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val plan = runCatching { planRepository.getPlanById(planId) }.getOrNull()
            if (plan == null) {
                _uiState.value = PlanDetailUiState(
                    isLoading = false,
                    errorMessage = "Plan no encontrado en Tuverah."
                )
                return@launch
            }

            val saved = runCatching { planRepository.isPlanSaved(planId) }.getOrDefault(false)
            _uiState.value = PlanDetailUiState(
                isLoading = false,
                plan = plan,
                isSaved = saved,
                isReminderSet = false,
                errorMessage = null
            )

            startObservingLocalFlags(planId)
        }
    }

    private fun startObservingLocalFlags(planId: String) {
        observerJob?.cancel()
        observerJob = viewModelScope.launch {
            combine(
                planRepository.observeSavedPlans().catch { emit(emptyList()) },
                planRepository.observeScheduledReminders().catch { emit(emptyList()) }
            ) { savedPlans, reminders ->
                val isSavedNow = savedPlans.any { it.id == planId }
                val hasReminderNow = reminders.any { it.planId == planId }
                isSavedNow to hasReminderNow
            }.collect { (isSavedNow, hasReminderNow) ->
                _uiState.update { current ->
                    current.copy(
                        isSaved = isSavedNow,
                        isReminderSet = hasReminderNow
                    )
                }
            }
        }
    }

    fun toggleSave() {
        val plan = _uiState.value.plan ?: return
        val wasSaved = _uiState.value.isSaved
        viewModelScope.launch {
            planRepository.toggleSavePlan(plan)
            val nowSaved = runCatching { planRepository.isPlanSaved(plan.id) }
                .getOrDefault(!wasSaved)
            _uiState.update { it.copy(isSaved = nowSaved) }
            _feedbackEvents.send(
                if (nowSaved) PlanDetailFeedback.SAVED else PlanDetailFeedback.REMOVED
            )
        }
    }

    fun toggleReminder(delayMillis: Long = DEFAULT_REMINDER_DELAY_MILLIS) {
        val state = _uiState.value
        val plan = state.plan ?: return

        viewModelScope.launch {
            if (state.isReminderSet) {
                planRepository.deleteReminder(plan.id)
                _uiState.update { it.copy(isReminderSet = false) }
                _feedbackEvents.send(PlanDetailFeedback.REMINDER_REMOVED)
            } else {
                val triggerAt = System.currentTimeMillis() + delayMillis
                val reminder = ScheduledReminder(
                    planId = plan.id,
                    planTitle = plan.title,
                    zoneLabel = plan.zona.label,
                    triggerAtMillis = triggerAt,
                    scheduleLabel = plan.scheduleLabel
                )
                planRepository.scheduleReminder(reminder)
                notificationHelper.scheduleNotification(
                    title = "En un rato tienes plan",
                    message = "${plan.title} empieza pronto en ${plan.zona.label}.",
                    delayMillis = delayMillis
                )
                _uiState.update { it.copy(isReminderSet = true) }
                _feedbackEvents.send(PlanDetailFeedback.REMINDER_SET)
            }
        }
    }
}
