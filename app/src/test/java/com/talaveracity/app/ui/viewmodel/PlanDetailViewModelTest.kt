package com.talaveracity.app.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.talaveracity.app.domain.model.CoordenadaGeo
import com.talaveracity.app.domain.model.Plan
import com.talaveracity.app.domain.model.PlanCoste
import com.talaveracity.app.domain.model.PlanMomento
import com.talaveracity.app.domain.model.PlanOrigen
import com.talaveracity.app.domain.model.PlanVibra
import com.talaveracity.app.domain.model.ScheduledReminder
import com.talaveracity.app.domain.model.ZonaGuia
import com.talaveracity.app.domain.repository.PlanRepository
import com.talaveracity.app.util.NotificationHelper
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PlanDetailViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val planRepository: PlanRepository = mockk(relaxed = true)
    private val notificationHelper: NotificationHelper = mockk(relaxed = true)

    private lateinit var savedPlansFlow: MutableStateFlow<List<Plan>>
    private lateinit var remindersFlow: MutableStateFlow<List<ScheduledReminder>>

    private val samplePlan = Plan(
        id = "evergreen_puente",
        title = "Atardecer en el Puente Romano",
        summary = "Paseo fácil junto al Tajo.",
        description = "Cruza el Puente Viejo y disfruta del atardecer junto al río.",
        momento = PlanMomento.HOY,
        vibras = setOf(PlanVibra.GRATIS, PlanVibra.AIRE_LIBRE),
        coste = PlanCoste.GRATIS,
        priceLabel = "Gratis",
        location = "Puente Romano, Talavera",
        zona = ZonaGuia.TALAVERA_CIUDAD,
        durationLabel = "1h 15m",
        scheduleLabel = "HOY · 20:00",
        coordinates = CoordenadaGeo(39.9575, -4.8315),
        sourceName = "Selección Tuverah",
        sourceUrl = "https://example.com/plan",
        origen = PlanOrigen.EVERGREEN
    )

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        savedPlansFlow = MutableStateFlow(emptyList())
        remindersFlow = MutableStateFlow(emptyList())

        every { planRepository.observeSavedPlans() } returns savedPlansFlow
        every { planRepository.observeScheduledReminders() } returns remindersFlow
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadPlan carga el plan y sincroniza estado guardado y recordatorio`() = runTest(testDispatcher) {
        coEvery { planRepository.getPlanById(samplePlan.id) } returns samplePlan
        coEvery { planRepository.isPlanSaved(samplePlan.id) } returns true
        savedPlansFlow.value = listOf(samplePlan)
        remindersFlow.value = listOf(
            ScheduledReminder(
                planId = samplePlan.id,
                planTitle = samplePlan.title,
                zoneLabel = samplePlan.zona.label,
                triggerAtMillis = 9_999_999L,
                scheduleLabel = samplePlan.scheduleLabel
            )
        )

        val viewModel = PlanDetailViewModel(planRepository, notificationHelper, SavedStateHandle())
        viewModel.loadPlan(samplePlan.id)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(samplePlan.id, state.plan?.id)
        assertTrue(state.isSaved)
        assertTrue(state.isReminderSet)
        assertNull(state.errorMessage)
    }

    @Test
    fun `loadPlan con id inexistente devuelve error claro sin bloquear`() = runTest(testDispatcher) {
        coEvery { planRepository.getPlanById("unknown") } returns null

        val viewModel = PlanDetailViewModel(planRepository, notificationHelper, SavedStateHandle())
        viewModel.loadPlan("unknown")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.plan)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun `toggleSave alterna guardado en repositorio y emite evento de feedback`() = runTest(testDispatcher) {
        coEvery { planRepository.getPlanById(samplePlan.id) } returns samplePlan
        coEvery { planRepository.isPlanSaved(samplePlan.id) } returnsMany listOf(false, true, false)
        coEvery { planRepository.toggleSavePlan(samplePlan) } coAnswers {
            savedPlansFlow.value = if (savedPlansFlow.value.isEmpty()) listOf(samplePlan) else emptyList()
        }

        val viewModel = PlanDetailViewModel(planRepository, notificationHelper, SavedStateHandle())
        viewModel.loadPlan(samplePlan.id)
        advanceUntilIdle()

        viewModel.feedbackEvents.test {
            viewModel.toggleSave()
            advanceUntilIdle()
            assertTrue(viewModel.uiState.value.isSaved)
            assertEquals(PlanDetailFeedback.SAVED, awaitItem())

            viewModel.toggleSave()
            advanceUntilIdle()
            assertFalse(viewModel.uiState.value.isSaved)
            assertEquals(PlanDetailFeedback.REMOVED, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 2) { planRepository.toggleSavePlan(samplePlan) }
    }

    @Test
    fun `toggleReminder programa notificacion y guarda recordatorio o lo elimina si ya estaba activo`() =
        runTest(testDispatcher) {
            coEvery { planRepository.getPlanById(samplePlan.id) } returns samplePlan
            coEvery { planRepository.isPlanSaved(samplePlan.id) } returns false
            coEvery { planRepository.scheduleReminder(any()) } coAnswers {
                val reminder = firstArg<ScheduledReminder>()
                remindersFlow.value = listOf(reminder)
            }
            coEvery { planRepository.deleteReminder(samplePlan.id) } coAnswers {
                remindersFlow.value = emptyList()
            }

            val viewModel = PlanDetailViewModel(planRepository, notificationHelper, SavedStateHandle())
            viewModel.loadPlan(samplePlan.id)
            advanceUntilIdle()

            viewModel.feedbackEvents.test {
                viewModel.toggleReminder(delayMillis = 5_000L)
                advanceUntilIdle()

                assertTrue(viewModel.uiState.value.isReminderSet)
                assertEquals(PlanDetailFeedback.REMINDER_SET, awaitItem())
                coVerify(exactly = 1) { planRepository.scheduleReminder(match { it.planId == samplePlan.id }) }
                verify(exactly = 1) {
                    notificationHelper.scheduleNotification(
                        title = "En un rato tienes plan",
                        message = match { it.contains(samplePlan.title) },
                        delayMillis = 5_000L
                    )
                }

                viewModel.toggleReminder()
                advanceUntilIdle()

                assertFalse(viewModel.uiState.value.isReminderSet)
                assertEquals(PlanDetailFeedback.REMINDER_REMOVED, awaitItem())
                coVerify(exactly = 1) { planRepository.deleteReminder(samplePlan.id) }
                cancelAndIgnoreRemainingEvents()
            }
        }
}
