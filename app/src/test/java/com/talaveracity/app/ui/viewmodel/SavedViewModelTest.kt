package com.talaveracity.app.ui.viewmodel

import com.talaveracity.app.domain.model.CulturalEvent
import com.talaveracity.app.domain.repository.CulturalRepository
import com.talaveracity.app.ui.components.NavSection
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
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SavedViewModelTest {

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
    fun `NavSection contiene exactamente las 4 secciones editoriales aprobadas`() {
        val sections = NavSection.entries
        assertEquals(4, sections.size)
        assertEquals(NavSection.HOY, sections[0])
        assertEquals(NavSection.EXPLORAR, sections[1])
        assertEquals(NavSection.ACTUALIDAD, sections[2])
        assertEquals(NavSection.MIS_PLANES, sections[3])
    }

    @Test
    fun `cuando toggleSave es invocado, delega en el repositorio`() = runTest(testDispatcher) {
        val event = CulturalEvent(
            id = "noticia-1",
            title = "Titular Talavera",
            date = "Hoy",
            location = "Talavera",
            imageUrl = "https://example.com/img.jpg",
            description = "Descripción"
        )
        every { repository.getSavedEvents() } returns flowOf(emptyList())

        val viewModel = SavedViewModel(repository)
        viewModel.toggleSave(event)
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.toggleSaveEvent(event) }
    }
}
