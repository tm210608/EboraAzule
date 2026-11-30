package com.talaveracity.app.ui.viewmodel

import app.cash.turbine.test
import com.talaveracity.app.data.local.SettingsDataStore
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class StartupViewModelTest {

    private val settingsDataStore: SettingsDataStore = mockk(relaxed = true)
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
    fun `en primera apertura isFirstRun true resuelve WELCOME tras 450 ms`() = runTest(testDispatcher) {
        every { settingsDataStore.isFirstRun } returns flowOf(true)

        val viewModel = StartupViewModel(settingsDataStore)
        runCurrent()

        assertNull(viewModel.uiState.value.resolvedDestination)

        advanceTimeBy(450L)
        runCurrent()

        assertEquals(StartupDestination.WELCOME, viewModel.uiState.value.resolvedDestination)
    }

    @Test
    fun `en aperturas sucesivas isFirstRun false resuelve HOME directo`() = runTest(testDispatcher) {
        every { settingsDataStore.isFirstRun } returns flowOf(false)

        val viewModel = StartupViewModel(settingsDataStore)
        advanceTimeBy(450L)
        runCurrent()

        assertEquals(StartupDestination.HOME, viewModel.uiState.value.resolvedDestination)
    }

    @Test
    fun `si DataStore falla hace fallback seguro a HOME sin bloquear`() = runTest(testDispatcher) {
        every { settingsDataStore.isFirstRun } returns flow {
            throw IOException("Fallo de lectura")
        }

        val viewModel = StartupViewModel(settingsDataStore)
        advanceUntilIdle()

        assertEquals(StartupDestination.HOME, viewModel.uiState.value.resolvedDestination)
    }

    @Test
    fun `si DataStore excede timeout hace fallback seguro a HOME`() = runTest(testDispatcher) {
        every { settingsDataStore.isFirstRun } returns flow {
            awaitCancellation()
        }

        val viewModel = StartupViewModel(settingsDataStore)
        advanceTimeBy(StartupViewModel.DATASTORE_TIMEOUT_MS + 10L)
        runCurrent()

        assertEquals(StartupDestination.HOME, viewModel.uiState.value.resolvedDestination)
    }

    @Test
    fun `toggleInterest y selectZone actualizan preferencias locales y persisten al completar`() = runTest(testDispatcher) {
        every { settingsDataStore.isFirstRun } returns flowOf(true)
        coEvery { settingsDataStore.saveOnboardingPreferences(any(), any()) } returns Unit

        val viewModel = StartupViewModel(settingsDataStore)
        advanceUntilIdle()

        viewModel.toggleInterest("Conciertos y cultura")
        viewModel.toggleInterest("Tapeo y tardeo")
        viewModel.toggleInterest("Tapeo y tardeo") // desmarca
        viewModel.selectZone(StartupViewModel.ZONE_COMARCA)

        assertEquals(setOf("Conciertos y cultura"), viewModel.uiState.value.selectedInterests)
        assertEquals(StartupViewModel.ZONE_COMARCA, viewModel.uiState.value.selectedZone)

        viewModel.navigationEvents.test {
            viewModel.completeOnboarding(goToMap = false)
            advanceUntilIdle()

            assertTrue(viewModel.uiState.value.isFinishingOnboarding)
            coVerify(exactly = 1) {
                settingsDataStore.saveOnboardingPreferences(
                    interests = setOf("Conciertos y cultura"),
                    zone = StartupViewModel.ZONE_COMARCA
                )
            }
            assertEquals(StartupDestination.HOME, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `completeOnboarding con goToMap true navega a MAP incluso si DataStore falla`() = runTest(testDispatcher) {
        every { settingsDataStore.isFirstRun } returns flowOf(true)
        coEvery { settingsDataStore.saveOnboardingPreferences(any(), any()) } throws IOException("Disk full")

        val viewModel = StartupViewModel(settingsDataStore)
        advanceUntilIdle()

        viewModel.navigationEvents.test {
            viewModel.completeOnboarding(goToMap = true)
            advanceUntilIdle()

            coVerify(exactly = 1) { settingsDataStore.saveOnboardingPreferences(any(), any()) }
            assertEquals(StartupDestination.MAP, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `skipOnboarding marca primer uso completado y navega directo a HOME`() = runTest(testDispatcher) {
        every { settingsDataStore.isFirstRun } returns flowOf(true)
        coEvery { settingsDataStore.setFirstRunCompleted() } returns Unit

        val viewModel = StartupViewModel(settingsDataStore)
        advanceUntilIdle()

        viewModel.navigationEvents.test {
            viewModel.skipOnboarding()
            advanceUntilIdle()

            assertTrue(viewModel.uiState.value.isFinishingOnboarding)
            coVerify(exactly = 1) { settingsDataStore.setFirstRunCompleted() }
            assertEquals(StartupDestination.HOME, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
