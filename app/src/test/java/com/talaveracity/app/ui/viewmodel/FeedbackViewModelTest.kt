package com.talaveracity.app.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.talaveracity.app.domain.model.FeedbackCategory
import com.talaveracity.app.domain.model.FeedbackComarca
import com.talaveracity.app.domain.repository.FeedbackRepository
import io.mockk.coEvery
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
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FeedbackViewModelTest {

    private val repository: FeedbackRepository = mockk()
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
    fun `mensaje menor a 10 caracteres deshabilita envio y mayor o igual a 10 lo habilita`() = runTest(testDispatcher) {
        val viewModel = FeedbackViewModel(repository, SavedStateHandle())

        viewModel.onMessageChange("Hola")
        assertFalse(viewModel.uiState.value.canSubmit)

        viewModel.onMessageChange("Falta una ruta por el Piélago")
        assertTrue(viewModel.uiState.value.canSubmit)
    }

    @Test
    fun `envio exitoso limpia el mensaje y marca submitSuccess`() = runTest(testDispatcher) {
        coEvery { repository.submitFeedback(any()) } returns Result.success(Unit)
        val viewModel = FeedbackViewModel(repository, SavedStateHandle())

        viewModel.selectCategory(FeedbackCategory.SUGERIR_RUTA)
        viewModel.selectComarca(FeedbackComarca.SIERRA_SAN_VICENTE)
        viewModel.onMessageChange("Estaría genial añadir la ruta de Navamorcuende.")
        viewModel.submit()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.submitSuccess)
        assertEquals("", state.message)
        assertFalse(state.isSubmitting)
    }

    @Test
    fun `fallo de red conserva el mensaje escrito y expone errorMessage`() = runTest(testDispatcher) {
        coEvery { repository.submitFeedback(any()) } returns Result.failure(IllegalStateException("Sin conexión"))
        val viewModel = FeedbackViewModel(repository, SavedStateHandle())

        val texto = "La hora del evento en el Teatro Palenque ha cambiado."
        viewModel.onMessageChange(texto)
        viewModel.submit()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.submitSuccess)
        assertEquals(texto, state.message)
        assertNotNull(state.errorMessage)
    }
}
