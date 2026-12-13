package com.talaveracity.app.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.talaveracity.app.data.local.SettingsDataStore
import com.talaveracity.app.domain.model.CulturalEvent
import com.talaveracity.app.domain.model.Plan
import com.talaveracity.app.domain.model.PlanCoste
import com.talaveracity.app.domain.model.PlanMomento
import com.talaveracity.app.domain.model.PlanOrigen
import com.talaveracity.app.domain.model.PlanVibra
import com.talaveracity.app.domain.model.WeatherSummary
import com.talaveracity.app.domain.model.ZonaGuia
import com.talaveracity.app.domain.repository.CulturalRepository
import com.talaveracity.app.domain.repository.PlanRepository
import com.talaveracity.app.domain.repository.WeatherRepository
import com.talaveracity.app.domain.usecase.GetTodayPlansUseCase
import com.talaveracity.app.domain.usecase.PickRandomPlanUseCase
import io.mockk.coEvery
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
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.random.Random

@OptIn(ExperimentalCoroutinesApi::class)
class HoyViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val planRepository: PlanRepository = mockk(relaxed = true)
    private val weatherRepository: WeatherRepository = mockk(relaxed = true)
    private val culturalRepository: CulturalRepository = mockk(relaxed = true)
    private val settingsDataStore: SettingsDataStore = mockk(relaxed = true)

    private lateinit var getTodayPlansUseCase: GetTodayPlansUseCase
    private lateinit var pickRandomPlanUseCase: PickRandomPlanUseCase
    private lateinit var savedPlansFlow: MutableStateFlow<List<Plan>>

    private val samplePlans = listOf(
        plan(
            id = "p_hero",
            title = "Acústico en el Puente Romano",
            momento = PlanMomento.HOY,
            vibras = setOf(PlanVibra.GRATIS, PlanVibra.CON_COLEGAS),
            zona = ZonaGuia.TALAVERA_CIUDAD,
            isFeatured = true
        ),
        plan(
            id = "p_finde_free_1",
            title = "Atardecer en Embalse de Cazalegas",
            momento = PlanMomento.ESTE_FINDE,
            vibras = setOf(PlanVibra.GRATIS, PlanVibra.AIRE_LIBRE, PlanVibra.ESCAPADA_COMARCA),
            zona = ZonaGuia.SIERRA_SAN_VICENTE
        ),
        plan(
            id = "p_finde_free_2",
            title = "Ruta por Oropesa y Lagartera",
            momento = PlanMomento.ESTE_FINDE,
            vibras = setOf(PlanVibra.GRATIS, PlanVibra.ESCAPADA_COMARCA),
            zona = ZonaGuia.CAMPANA_OROPESA
        ),
        plan(
            id = "p_noche_paid",
            title = "Teatro Palenque nocturno",
            momento = PlanMomento.ESTA_NOCHE,
            vibras = setOf(PlanVibra.CULTURA_MUSICA),
            zona = ZonaGuia.TALAVERA_CIUDAD
        )
    )

    private val now = System.currentTimeMillis()
    private val sampleNews = (1..5).map { idx ->
        CulturalEvent(
            id = "news_$idx",
            title = "Titular local $idx",
            date = "Hoy",
            location = "Talavera",
            imageUrl = "",
            description = "Resumen $idx",
            sourceName = "La Voz del Tajo",
            publishedTimestamp = now - TimeUnit.HOURS.toMillis(idx.toLong())
        )
    }

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        getTodayPlansUseCase = GetTodayPlansUseCase(planRepository)
        pickRandomPlanUseCase = PickRandomPlanUseCase(Random(7))
        savedPlansFlow = MutableStateFlow(emptyList())

        every { planRepository.observePlans() } returns flowOf(samplePlans)
        every { planRepository.observeSavedPlans() } returns savedPlansFlow
        every { settingsDataStore.selectedInterests } returns flowOf(emptySet())
        every { settingsDataStore.preferredZone } returns flowOf("")
        coEvery { planRepository.refreshPlans() } returns Result.success(Unit)
        coEvery { weatherRepository.getTalaveraWeather() } returns WeatherSummary(
            temperatureCelsius = 21,
            conditionLabel = "Despejado",
            isOutdoorFriendly = true,
            recommendationHint = "Buen tiempo",
            fetchedAtMillis = now
        )
        coEvery { culturalRepository.getOfficialNews() } returns Result.success(sampleNews)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(savedStateHandle: SavedStateHandle = SavedStateHandle()): HoyViewModel {
        return HoyViewModel(
            planRepository = planRepository,
            getTodayPlansUseCase = getTodayPlansUseCase,
            pickRandomPlanUseCase = pickRandomPlanUseCase,
            weatherRepository = weatherRepository,
            culturalRepository = culturalRepository,
            settingsDataStore = settingsDataStore,
            savedStateHandle = savedStateHandle
        )
    }

    @Test
    fun `carga inicial expone plan destacado, escapadas de comarca, clima y maximo 3 titulares RSS`() =
        runTest(testDispatcher) {
            val viewModel = createViewModel()
            advanceUntilIdle()

            viewModel.uiState.test {
                val state = awaitItem()
                assertFalse(state.isLoading)
                assertFalse(state.isOffline)
                assertEquals("p_hero", state.featuredPlan?.id)
                assertEquals(2, state.comarcaEscapes.size)
                assertEquals(21, state.weatherSummary?.temperatureCelsius)
                assertEquals(3, state.supportHeadlines.size)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `combinar filtro temporal y vibra filtra estrictamente y Sorprendeme no repite consecutivo`() =
        runTest(testDispatcher) {
            val savedStateHandle = SavedStateHandle()
            val viewModel = createViewModel(savedStateHandle)
            advanceUntilIdle()

            viewModel.selectMomento(PlanMomento.ESTE_FINDE)
            viewModel.selectVibra(PlanVibra.GRATIS)
            advanceUntilIdle()

            val filteredState = viewModel.uiState.value
            assertEquals(setOf("p_finde_free_1", "p_finde_free_2"), filteredState.plans.map { it.id }.toSet())

            viewModel.surpriseMe()
            advanceUntilIdle()
            val firstSurprise = viewModel.uiState.value.surprisePlan
            assertNotNull(firstSurprise)
            assertTrue(firstSurprise!!.id in setOf("p_finde_free_1", "p_finde_free_2"))

            viewModel.surpriseMe()
            advanceUntilIdle()
            val secondSurprise = viewModel.uiState.value.surprisePlan
            assertNotNull(secondSurprise)
            assertNotEquals(firstSurprise.id, secondSurprise!!.id)
            assertEquals(secondSurprise.id, savedStateHandle.get<String>("hoy_last_random_id"))
        }

    @Test
    fun `busqueda normalizada se guarda en SavedStateHandle y resetFilters la limpia`() =
        runTest(testDispatcher) {
            val savedStateHandle = SavedStateHandle()
            val viewModel = createViewModel(savedStateHandle)
            advanceUntilIdle()

            viewModel.toggleSearchBar()
            viewModel.updateSearchQuery("acustico")
            advanceUntilIdle()

            assertTrue(viewModel.uiState.value.isSearchVisible)
            assertEquals(listOf("p_hero"), viewModel.uiState.value.plans.map { it.id })
            assertEquals("acustico", savedStateHandle.get<String>("hoy_search_query"))

            viewModel.resetFilters()
            advanceUntilIdle()

            assertFalse(viewModel.uiState.value.isSearchVisible)
            assertEquals("", viewModel.uiState.value.searchQuery)
            assertEquals(4, viewModel.uiState.value.plans.size)
        }

    @Test
    fun `si clima falla degrada silenciosamente a null y si red falla marca offline manteniendo planes locales`() =
        runTest(testDispatcher) {
            coEvery { weatherRepository.getTalaveraWeather() } returns null
            coEvery { planRepository.refreshPlans() } returns Result.failure(IOException("Sin red"))
            coEvery { culturalRepository.getOfficialNews() } returns Result.failure(IOException("Sin red"))

            val viewModel = createViewModel()
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertNull(state.weatherSummary)
            assertTrue(state.isOffline)
            assertEquals(4, state.plans.size)
        }

    @Test
    fun `toggleSavePlan invoca repositorio y actualiza savedPlanIds`() = runTest(testDispatcher) {
        val target = samplePlans.first()
        coEvery { planRepository.toggleSavePlan(target) } coAnswers {
            savedPlansFlow.value = listOf(target)
        }

        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.toggleSavePlan(target)
        advanceUntilIdle()

        coVerify(exactly = 1) { planRepository.toggleSavePlan(target) }
        assertTrue(target.id in viewModel.uiState.value.savedPlanIds)
    }

    private fun plan(
        id: String,
        title: String,
        momento: PlanMomento,
        vibras: Set<PlanVibra>,
        zona: ZonaGuia,
        isFeatured: Boolean = false
    ): Plan = Plan(
        id = id,
        title = title,
        summary = title,
        description = title,
        momento = momento,
        vibras = vibras,
        coste = PlanCoste.GRATIS,
        priceLabel = "Gratis",
        location = zona.label,
        zona = zona,
        durationLabel = "1h 30m",
        scheduleLabel = momento.label,
        sourceName = "Tuverah",
        origen = PlanOrigen.EVERGREEN,
        isFeatured = isFeatured
    )
}
