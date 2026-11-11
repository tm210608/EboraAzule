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
    fun `completeOnboarding persiste primer uso y navega a HOME o MAP`() = runTest(testDispatcher) {
        every { settingsDataStore.isFirstRun } returns flowOf(true)
        coEvery { settingsDataStore.setFirstRunCompleted() } returns Unit

        val viewModel = StartupViewModel(settingsDataStore)
        advanceUntilIdle()

        viewModel.navigationEvents.test {
            viewModel.completeOnboarding(goToMap = false)
            advanceUntilIdle()

            assertTrue(viewModel.uiState.value.isFinishingOnboarding)
            coVerify(exactly = 1) { settingsDataStore.setFirstRunCompleted() }
            assertEquals(StartupDestination.HOME, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `completeOnboarding con goToMap true navega a MAP incluso si DataStore falla`() = runTest(testDispatcher) {
        every { settingsDataStore.isFirstRun } returns flowOf(true)
        coEvery { settingsDataStore.setFirstRunCompleted() } throws IOException("Disk full")

        val viewModel = StartupViewModel(settingsDataStore)
        advanceUntilIdle()

        viewModel.navigationEvents.test {
            viewModel.completeOnboarding(goToMap = true)
            advanceUntilIdle()

            coVerify(exactly = 1) { settingsDataStore.setFirstRunCompleted() }
            assertEquals(StartupDestination.MAP, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
