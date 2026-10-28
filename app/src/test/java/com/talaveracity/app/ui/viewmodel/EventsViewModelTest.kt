package com.talaveracity.app.ui.viewmodel

import com.talaveracity.app.domain.model.CulturalEvent
import com.talaveracity.app.domain.model.NewsCategoryFilter
import com.talaveracity.app.domain.repository.CulturalRepository
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
class EventsViewModelTest {

    private val repository: CulturalRepository = mockk(relaxed = true)
    private val testDispatcher = StandardTestDispatcher()

    private val mockNews = listOf(
        CulturalEvent(
            id = "news-1",
            title = "Inauguración de la Plaza del Pan",
            date = "Hoy, 10:00",
            location = "Talavera de la Reina",
            imageUrl = "https://example.com/img1.jpg",
            description = "Obras finalizadas en el centro histórico.",
            sourceName = "La Voz del Tajo",
            categoryTag = "CIUDAD"
        ),
        CulturalEvent(
            id = "news-2",
            title = "Cazalegas abre su temporada náutica",
            date = "Hoy, 11:30",
            location = "Cazalegas",
            imageUrl = "https://example.com/img2.jpg",
            description = "Actividades en el embalse comarcal.",
            sourceName = "LOVE Talavera",
            categoryTag = "COMARCA"
        ),
        CulturalEvent(
            id = "news-3",
            title = "Teatro Palenque presenta nueva obra",
            date = "Ayer, 20:00",
            location = "Talavera de la Reina",
            imageUrl = "https://example.com/img3.jpg",
            description = "Espectáculo cultural de fin de semana.",
            sourceName = "Cover Talavera",
            categoryTag = "CULTURA"
        )
    )

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        coEvery { repository.getOfficialNews() } returns Result.success(mockNews)
        coEvery { repository.getEvents() } returns Result.success(emptyList())
        every { repository.getSavedEvents() } returns flowOf(emptyList())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `cuando carga con exito, el estado contiene todas las noticias oficiales`() = runTest(testDispatcher) {
        val viewModel = EventsViewModel(repository)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is EventosUiState.Exito)
        val exito = state as EventosUiState.Exito
        assertEquals(3, exito.noticiasOficiales.size)
        assertEquals(3, exito.noticiasFiltradas.size)
    }

    @Test
    fun `cuando se filtra por COMARCA, noticiasFiltradas solo devuelve elementos comarcales`() = runTest(testDispatcher) {
        val viewModel = EventsViewModel(repository)
        advanceUntilIdle()

        viewModel.seleccionarFiltro(NewsCategoryFilter.COMARCA)
        advanceUntilIdle()

        val state = viewModel.uiState.value as EventosUiState.Exito
        assertEquals(1, state.noticiasFiltradas.size)
        assertEquals("news-2", state.noticiasFiltradas.first().id)
        assertEquals("COMARCA", state.noticiasFiltradas.first().categoryTag)
    }

    @Test
    fun `cuando se busca texto sin tildes, filtra insensible a mayusculas y acentos`() = runTest(testDispatcher) {
        val viewModel = EventsViewModel(repository)
        advanceUntilIdle()

        // Buscar "inauguracion" sin tilde debe coincidir con "Inauguración"
        viewModel.actualizarBusqueda("inauguracion")
        advanceUntilIdle()

        val state = viewModel.uiState.value as EventosUiState.Exito
        assertEquals(1, state.noticiasFiltradas.size)
        assertEquals("news-1", state.noticiasFiltradas.first().id)
    }
}
