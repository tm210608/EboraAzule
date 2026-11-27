package com.talaveracity.app.ui.viewmodel

import com.talaveracity.app.domain.model.CulturalEvent
import com.talaveracity.app.domain.repository.CulturalRepository
import com.talaveracity.app.ui.screens.shouldShowMapAction
import com.talaveracity.app.util.NotificationHelper
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EventDetailViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: CulturalRepository
    private lateinit var notificationHelper: NotificationHelper
    private lateinit var viewModel: EventDetailViewModel

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk(relaxed = true)
        notificationHelper = mockk(relaxed = true)
        viewModel = EventDetailViewModel(repository, notificationHelper)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadEvent enriches short news article from sourceUrl`() = runTest {
        val shortEvent = CulturalEvent(
            id = "news_1",
            title = "Nueva exposición de cerámica",
            description = "",
            date = "Hoy",
            location = "Talavera de la Reina",
            imageUrl = "",
            sourceUrl = "https://www.lavozdeltajo.com/noticia/123",
            categoryTag = "CIUDAD"
        )
        val fullDescription = "Primer párrafo amplio con detalles reales de la noticia en Talavera de la Reina. ".repeat(4)
        val enrichedEvent = shortEvent.copy(description = fullDescription)

        coEvery { repository.getEventById("news_1") } returns shortEvent
        coEvery { repository.isEventSaved("news_1") } returns true
        coEvery { repository.enrichEventContent(shortEvent) } returns enrichedEvent

        viewModel.loadEvent("news_1")
        advanceUntilIdle()

        val state = viewModel.uiState.value as EventDetailUiState.Exito
        assertEquals(fullDescription, state.evento.description)
        assertFalse(state.isLoadingArticle)
        assertTrue(state.isSaved)
        coVerify(exactly = 1) { repository.enrichEventContent(shortEvent) }
    }

    @Test
    fun `loadEvent skips enrichment when description is already long`() = runTest {
        val longDescription = "Contenido completo de la crónica en Talavera. ".repeat(8)
        val longEvent = CulturalEvent(
            id = "news_2",
            title = "Crónica completa",
            description = longDescription,
            date = "Hoy",
            location = "Talavera de la Reina",
            imageUrl = "",
            sourceUrl = "https://www.covertalavera.com/123",
            categoryTag = "CIUDAD"
        )

        coEvery { repository.getEventById("news_2") } returns longEvent
        coEvery { repository.isEventSaved("news_2") } returns false

        viewModel.loadEvent("news_2")
        advanceUntilIdle()

        val state = viewModel.uiState.value as EventDetailUiState.Exito
        assertEquals(longDescription, state.evento.description)
        assertFalse(state.isLoadingArticle)
        coVerify(exactly = 0) { repository.enrichEventContent(any()) }
    }

    @Test
    fun `shouldShowMapAction is true only for AGENDA events`() {
        val news = CulturalEvent("1", "Noticia", "Desc", "Hoy", "Talavera", "", categoryTag = "CIUDAD")
        val agenda = CulturalEvent("2", "Teatro", "Desc", "Hoy", "Teatro Palenque", "", categoryTag = "AGENDA")

        assertFalse(shouldShowMapAction(news))
        assertTrue(shouldShowMapAction(agenda))
    }
}
