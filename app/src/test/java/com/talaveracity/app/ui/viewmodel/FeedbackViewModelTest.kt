package com.talaveracity.app.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.talaveracity.app.domain.model.FeedbackCategory
import com.talaveracity.app.domain.model.FeedbackComarca
import com.talaveracity.app.domain.repository.FeedbackRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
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
    fun `categoria por defecto es PROPONER_PLAN y valida rango 10 a 500 caracteres`() = runTest(testDispatcher) {
        val viewModel = FeedbackViewModel(repository, SavedStateHandle())
        assertEquals(FeedbackCategory.PROPONER_PLAN, viewModel.uiState.value.selectedCategory)

        viewModel.onMessageChange("Hola")
        assertFalse(viewModel.uiState.value.canSubmit)

        viewModel.onMessageChange("Concierto acústico en Plaza del Pan este viernes.")
        assertTrue(viewModel.uiState.value.canSubmit)

        viewModel.onMessageChange("a".repeat(600))
        assertEquals(500, viewModel.uiState.value.messageLength)
        assertTrue(viewModel.uiState.value.canSubmit)
    }

    @Test
    fun `doble pulsacion rapida en submit solo dispara un envio al repositorio`() = runTest(testDispatcher) {
        coEvery { repository.submitFeedback(any()) } coAnswers {
            delay(100)
            Result.success(Unit)
        }
        val viewModel = FeedbackViewModel(repository, SavedStateHandle())
        viewModel.onMessageChange("Tardeo con música en directo junto al Tajo este sábado.")

        viewModel.submit()
        viewModel.submit()
        assertTrue(viewModel.uiState.value.isSubmitting)
        assertFalse(viewModel.uiState.value.canSubmit)

        advanceUntilIdle()
        coVerify(exactly = 1) { repository.submitFeedback(any()) }
        assertTrue(viewModel.uiState.value.submitSuccess)
        assertFalse(viewModel.uiState.value.isSubmitting)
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

    @Test
    fun `borrador y selectores sobreviven a recreacion via SavedStateHandle`() = runTest(testDispatcher) {
        val handle = SavedStateHandle()
        val vm1 = FeedbackViewModel(repository, handle)
        vm1.selectCategory(FeedbackCategory.PROPONER_PLAN)
        vm1.selectComarca(FeedbackComarca.LA_JARA)
        vm1.onMessageChange("Mercado artesanal en El Puente del Arzobispo.")
        vm1.onAliasChange("Lucía")

        val vm2 = FeedbackViewModel(repository, handle)
        assertEquals(FeedbackCategory.PROPONER_PLAN, vm2.uiState.value.selectedCategory)
        assertEquals(FeedbackComarca.LA_JARA, vm2.uiState.value.selectedComarca)
        assertEquals("Mercado artesanal en El Puente del Arzobispo.", vm2.uiState.value.message)
        assertEquals("Lucía", vm2.uiState.value.alias)
    }
}
