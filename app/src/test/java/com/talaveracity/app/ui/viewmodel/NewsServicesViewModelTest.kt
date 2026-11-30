package com.talaveracity.app.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.talaveracity.app.domain.model.CulturalEvent
import com.talaveracity.app.domain.model.NewsCategoryFilter
import com.talaveracity.app.domain.model.UtilityActionType
import com.talaveracity.app.domain.repository.CulturalRepository
import io.mockk.coEvery
import io.mockk.coVerify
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
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NewsServicesViewModelTest {

    private val repository: CulturalRepository = mockk(relaxed = true)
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
    fun `incluye 4 utilidades de Talavera y solo noticias de los ultimos 15 dias`() = runTest(testDispatcher) {
        val now = System.currentTimeMillis()
        val day = 86_400_000L
        val recentCity = CulturalEvent(
            id = "n_city",
            title = "Exposición de cerámica contemporánea",
            date = "Hoy",
            location = "Talavera",
            imageUrl = "",
            description = "Muestra en el museo",
            sourceName = "La Voz del Tajo",
            categoryTag = "CULTURA",
            publishedTimestamp = now - 2 * day
        )
        val recentComarca = CulturalEvent(
            id = "n_comarca",
            title = "Ruta en Oropesa",
            date = "Ayer",
            location = "Oropesa",
            imageUrl = "",
            description = "Paseo por la Campana",
            sourceName = "LOVE Talavera",
            categoryTag = "COMARCA",
            publishedTimestamp = now - 4 * day
        )
        val expiredNews = CulturalEvent(
            id = "n_old",
            title = "Noticia caducada de hace 20 días",
            date = "20d",
            location = "Talavera",
            imageUrl = "",
            description = "Vieja",
            sourceName = "Cover Talavera",
            categoryTag = "CIUDAD",
            publishedTimestamp = now - 20 * day
        )

        every { repository.getSavedEvents() } returns flowOf(emptyList())
        coEvery { repository.getOfficialNews() } returns Result.success(
            listOf(recentCity, recentComarca, expiredNews)
        )

        val viewModel = NewsServicesViewModel(repository, SavedStateHandle())
        viewModel.uiState.test {
            skipItems(1)
            val loaded = awaitItem()
            assertFalse(loaded.isLoading)
            assertEquals(4, loaded.utilities.size)
            assertEquals(UtilityActionType.INTERNAL_FEEDBACK, loaded.utilities.last().actionType)
            assertEquals(listOf("n_city", "n_comarca"), loaded.filteredNews.map { it.id })
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `filtrar por categoria y buscar sin tildes devuelve solo coincidencias`() = runTest(testDispatcher) {
        val now = System.currentTimeMillis()
        val items = listOf(
            CulturalEvent(
                id = "1",
                title = "Festival de música en El Piélago",
                date = "Hoy",
                location = "Sierra de San Vicente",
                imageUrl = "",
                description = "Concierto en la sierra",
                categoryTag = "AGENDA",
                publishedTimestamp = now - 1000L
            ),
            CulturalEvent(
                id = "2",
                title = "Partido en El Prado",
                date = "Hoy",
                location = "Talavera",
                imageUrl = "",
                description = "Fútbol regional",
                categoryTag = "DEPORTES",
                publishedTimestamp = now - 2000L
            )
        )
        every { repository.getSavedEvents() } returns flowOf(emptyList())
        coEvery { repository.getOfficialNews() } returns Result.success(items)

        val viewModel = NewsServicesViewModel(repository, SavedStateHandle())
        advanceUntilIdle()

        viewModel.selectFilter(NewsCategoryFilter.AGENDA)
        viewModel.onSearchQueryChange("pielago")

        val filtered = viewModel.uiState.value.filteredNews
        assertEquals(1, filtered.size)
        assertEquals("1", filtered.first().id)

        viewModel.toggleSaveNews(filtered.first())
        advanceUntilIdle()
        coVerify(exactly = 1) { repository.toggleSaveEvent(filtered.first()) }
    }

    @Test
    fun `fallo de red sin datos previos expone errorMessage sin tumbar utilidades`() = runTest(testDispatcher) {
        every { repository.getSavedEvents() } returns flowOf(emptyList())
        coEvery { repository.getOfficialNews() } returns Result.failure(IllegalStateException("Offline"))

        val viewModel = NewsServicesViewModel(repository, SavedStateHandle())
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNotNull(state.errorMessage)
        assertEquals(4, state.utilities.size)
        assertTrue(state.filteredNews.isEmpty())
    }
}
