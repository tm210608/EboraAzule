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
import java.util.concurrent.TimeUnit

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
            categoryTag = "CIUDAD",
            publishedTimestamp = System.currentTimeMillis() - TimeUnit.HOURS.toMillis(2)
        ),
        CulturalEvent(
            id = "news-2",
            title = "Cazalegas abre su temporada náutica",
            date = "Hoy, 11:30",
            location = "Cazalegas",
            imageUrl = "https://example.com/img2.jpg",
            description = "Actividades en el embalse comarcal.",
            sourceName = "LOVE Talavera",
            categoryTag = "COMARCA",
            publishedTimestamp = System.currentTimeMillis() - TimeUnit.HOURS.toMillis(3)
        ),
        CulturalEvent(
            id = "news-3",
            title = "Teatro Palenque presenta nueva obra",
            date = "Ayer, 20:00",
            location = "Talavera de la Reina",
            imageUrl = "https://example.com/img3.jpg",
            description = "Espectáculo cultural de fin de semana.",
            sourceName = "Cover Talavera",
            categoryTag = "CULTURA",
            publishedTimestamp = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(1)
        ),
        CulturalEvent(
            id = "news-4",
            title = "El CF Talavera suma tres puntos en El Prado",
            date = "Hoy, 13:00",
            location = "Talavera de la Reina",
            imageUrl = "https://example.com/img4.jpg",
            description = "Victoria local en liga.",
            sourceName = "La Voz del Tajo",
            categoryTag = "DEPORTES",
            publishedTimestamp = System.currentTimeMillis() - TimeUnit.HOURS.toMillis(1)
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
        assertEquals(4, exito.noticiasOficiales.size)
        assertEquals(4, exito.noticiasFiltradas.size)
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

    @Test
    fun `cuando se filtra por DEPORTES, noticiasFiltradas solo devuelve elementos deportivos`() = runTest(testDispatcher) {
        val viewModel = EventsViewModel(repository)
        advanceUntilIdle()

        viewModel.seleccionarFiltro(NewsCategoryFilter.DEPORTES)
        advanceUntilIdle()

        val state = viewModel.uiState.value as EventosUiState.Exito
        assertEquals(1, state.noticiasFiltradas.size)
        assertEquals("news-4", state.noticiasFiltradas.first().id)
        assertEquals("DEPORTES", state.noticiasFiltradas.first().categoryTag)
    }

    @Test
    fun `cuando se llama a resetFilters tras filtrar y buscar, vuelve a TODO sin busqueda`() = runTest(testDispatcher) {
        val viewModel = EventsViewModel(repository)
        advanceUntilIdle()

        viewModel.seleccionarFiltro(NewsCategoryFilter.DEPORTES)
        viewModel.actualizarBusqueda("Prado")
        advanceUntilIdle()

        viewModel.resetFilters()
        advanceUntilIdle()

        val state = viewModel.uiState.value as EventosUiState.Exito
        assertEquals(NewsCategoryFilter.TODO, state.selectedFilter)
        assertEquals("", state.searchQuery)
        assertEquals(4, state.noticiasFiltradas.size)
    }

    @Test
    fun `noticias con menos de 15 dias de antiguedad se incluyen en noticiasFiltradas`() = runTest(testDispatcher) {
        val now = System.currentTimeMillis()
        val mixedNews = listOf(
            CulturalEvent(
                id = "recent-1",
                title = "Noticia de hace 5 días",
                date = "Hace 5 días",
                location = "Talavera de la Reina",
                imageUrl = "https://example.com/img.jpg",
                description = "Contenido reciente.",
                sourceName = "La Voz del Tajo",
                categoryTag = "CIUDAD",
                publishedTimestamp = now - TimeUnit.DAYS.toMillis(5)
            ),
            CulturalEvent(
                id = "recent-2",
                title = "Noticia de hace 14 días",
                date = "Hace 14 días",
                location = "Sierra de San Vicente",
                imageUrl = "https://example.com/img.jpg",
                description = "Contenido dentro del límite.",
                sourceName = "LOVE Talavera",
                categoryTag = "COMARCA",
                publishedTimestamp = now - TimeUnit.DAYS.toMillis(14)
            )
        )
        coEvery { repository.getOfficialNews() } returns Result.success(mixedNews)

        val viewModel = EventsViewModel(repository)
        advanceUntilIdle()

        val state = viewModel.uiState.value as EventosUiState.Exito
        assertEquals(2, state.noticiasFiltradas.size)
        assertTrue(state.noticiasFiltradas.any { it.id == "recent-1" })
        assertTrue(state.noticiasFiltradas.any { it.id == "recent-2" })
    }

    @Test
    fun `noticias con mas de 15 dias de antiguedad se excluyen de noticiasFiltradas`() = runTest(testDispatcher) {
        val now = System.currentTimeMillis()
        val mixedNews = listOf(
            CulturalEvent(
                id = "recent-ok",
                title = "Noticia reciente",
                date = "Hoy",
                location = "Talavera",
                imageUrl = "https://example.com/img.jpg",
                description = "Reciente.",
                sourceName = "La Voz del Tajo",
                categoryTag = "CIUDAD",
                publishedTimestamp = now - TimeUnit.HOURS.toMillis(4)
            ),
            CulturalEvent(
                id = "old-16-days",
                title = "Noticia de hace 16 días",
                date = "Hace 16 días",
                location = "Talavera",
                imageUrl = "https://example.com/img.jpg",
                description = "Expirada.",
                sourceName = "LOVE Talavera",
                categoryTag = "CIUDAD",
                publishedTimestamp = now - TimeUnit.DAYS.toMillis(16)
            ),
            CulturalEvent(
                id = "old-30-days",
                title = "Noticia de hace un mes",
                date = "Hace 30 días",
                location = "Talavera",
                imageUrl = "https://example.com/img.jpg",
                description = "Muy antigua.",
                sourceName = "Cover Talavera",
                categoryTag = "CIUDAD",
                publishedTimestamp = now - TimeUnit.DAYS.toMillis(30)
            )
        )
        coEvery { repository.getOfficialNews() } returns Result.success(mixedNews)

        val viewModel = EventsViewModel(repository)
        advanceUntilIdle()

        val state = viewModel.uiState.value as EventosUiState.Exito
        assertEquals(3, state.noticiasOficiales.size)
        assertEquals(1, state.noticiasFiltradas.size)
        assertEquals("recent-ok", state.noticiasFiltradas.first().id)
    }

    @Test
    fun `noticias guardadas antiguas se conservan en noticiasFiltradas bajo filtro GUARDADOS`() = runTest(testDispatcher) {
        val now = System.currentTimeMillis()
        val oldSavedNews = CulturalEvent(
            id = "saved-old-news",
            title = "Noticia de hace 25 días guardada por el usuario",
            date = "Hace 25 días",
            location = "Talavera",
            imageUrl = "https://example.com/img.jpg",
            description = "Guardada.",
            sourceName = "La Voz del Tajo",
            categoryTag = "CIUDAD",
            publishedTimestamp = now - TimeUnit.DAYS.toMillis(25)
        )
        coEvery { repository.getOfficialNews() } returns Result.success(listOf(oldSavedNews))
        every { repository.getSavedEvents() } returns flowOf(listOf(oldSavedNews))

        val viewModel = EventsViewModel(repository)
        advanceUntilIdle()

        // En filtro TODO se filtra por tener > 15 días
        val stateTodo = viewModel.uiState.value as EventosUiState.Exito
        assertEquals(0, stateTodo.noticiasFiltradas.size)

        // En filtro GUARDADOS se preserva porque el usuario la guardó explícitamente
        viewModel.seleccionarFiltro(NewsCategoryFilter.GUARDADOS)
        advanceUntilIdle()

        val stateGuardados = viewModel.uiState.value as EventosUiState.Exito
        assertEquals(1, stateGuardados.noticiasFiltradas.size)
        assertEquals("saved-old-news", stateGuardados.noticiasFiltradas.first().id)
    }
}
