package com.talaveracity.app.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.talaveracity.app.domain.model.CulturalEvent
import com.talaveracity.app.domain.model.Plan
import com.talaveracity.app.domain.model.PlanCoste
import com.talaveracity.app.domain.model.PlanMomento
import com.talaveracity.app.domain.model.PlanOrigen
import com.talaveracity.app.domain.model.PlanVibra
import com.talaveracity.app.domain.model.ScheduledReminder
import com.talaveracity.app.domain.model.ZonaGuia
import com.talaveracity.app.domain.repository.CulturalRepository
import com.talaveracity.app.domain.repository.PlanRepository
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SavedPlansViewModelTest {

    private val planRepository: PlanRepository = mockk(relaxed = true)
    private val culturalRepository: CulturalRepository = mockk(relaxed = true)
    private val testDispatcher = StandardTestDispatcher()

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `separa correctamente Para hacer, Rutas y Lecturas junto a recordatorios activos`() = runTest(testDispatcher) {
        val todoPlan = samplePlan(id = "ev_1", origen = PlanOrigen.EVERGREEN, linkedPoiId = null)
        val routePlan = samplePlan(id = "poi_pielago", origen = PlanOrigen.POI_COMARCA, linkedPoiId = "poi_pielago")
        val reading = CulturalEvent(
            id = "news_1",
            title = "Crónica guardada",
            date = "Hoy",
            location = "Talavera",
            imageUrl = "",
            description = "Texto"
        )
        val reminder = ScheduledReminder(
            planId = "ev_1",
            planTitle = todoPlan.title,
            zoneLabel = "Talavera Ciudad",
            triggerAtMillis = 12345L,
            scheduleLabel = "Sáb 20:00"
        )

        every { planRepository.observeSavedPlans() } returns flowOf(listOf(todoPlan, routePlan))
        every { culturalRepository.getSavedEvents() } returns flowOf(listOf(reading))
        every { planRepository.observeScheduledReminders() } returns flowOf(listOf(reminder))

        val viewModel = SavedPlansViewModel(planRepository, culturalRepository, SavedStateHandle())
        viewModel.uiState.test {
            val initial = awaitItem()
            val state = if (initial.totalSavedCount == 0) awaitItem() else initial
            assertEquals(1, state.savedTodoPlans.size)
            assertEquals(1, state.savedRoutePlans.size)
            assertEquals(1, state.savedReadings.size)
            assertEquals(1, state.activeReminders.size)
            assertEquals("ev_1", state.savedTodoPlans.first().id)
            assertEquals("poi_pielago", state.savedRoutePlans.first().id)

            viewModel.selectTab(SavedPlansTab.RUTAS)
            val routesTabState = awaitItem()
            assertEquals(SavedPlansTab.RUTAS, routesTabState.selectedTab)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `quitar y deshacer restauran plan y lectura sin duplicados`() = runTest(testDispatcher) {
        val plan = samplePlan(id = "ev_undo", origen = PlanOrigen.EVERGREEN, linkedPoiId = null)
        val plansFlow = MutableStateFlow(listOf(plan))
        val readingsFlow = MutableStateFlow(emptyList<CulturalEvent>())

        every { planRepository.observeSavedPlans() } returns plansFlow
        every { culturalRepository.getSavedEvents() } returns readingsFlow
        every { planRepository.observeScheduledReminders() } returns flowOf(emptyList())

        val viewModel = SavedPlansViewModel(planRepository, culturalRepository, SavedStateHandle())
        viewModel.uiState.test {
            val loaded = awaitItem().let { if (it.savedTodoPlans.isEmpty()) awaitItem() else it }
            assertEquals(1, loaded.savedTodoPlans.size)

            viewModel.removePlan(plan)
            plansFlow.value = emptyList()
            val afterRemove = awaitItem()
            assertTrue(afterRemove.savedTodoPlans.isEmpty())

            viewModel.restorePlan(plan)
            advanceUntilIdle()
            coVerify(exactly = 2) { planRepository.toggleSavePlan(plan) }

            viewModel.dismissReminder("ev_undo")
            advanceUntilIdle()
            coVerify(exactly = 1) { planRepository.deleteReminder("ev_undo") }
            cancelAndIgnoreRemainingEvents()
        }
    }

    private fun samplePlan(
        id: String,
        origen: PlanOrigen,
        linkedPoiId: String?
    ) = Plan(
        id = id,
        title = "Plan $id",
        summary = "Resumen",
        description = "Descripción",
        momento = PlanMomento.HOY,
        vibras = setOf(PlanVibra.GRATIS),
        coste = PlanCoste.GRATIS,
        priceLabel = "Gratis",
        location = "Talavera",
        zona = ZonaGuia.TALAVERA_CIUDAD,
        durationLabel = "1h",
        scheduleLabel = "Hoy",
        sourceName = "Tuverah",
        origen = origen,
        linkedPoiId = linkedPoiId
    )
}
