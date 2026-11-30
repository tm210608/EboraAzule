package com.talaveracity.app.data.repository

import com.talaveracity.app.data.local.SettingsDataStore
import com.talaveracity.app.data.remote.OpenMeteoApiService
import com.talaveracity.app.data.remote.OpenMeteoCurrentDto
import com.talaveracity.app.data.remote.OpenMeteoResponseDto
import com.talaveracity.app.domain.model.WeatherSummary
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.IOException

class WeatherRepositoryImplTest {

    private val apiService: OpenMeteoApiService = mockk()
    private val settingsDataStore: SettingsDataStore = mockk(relaxed = true)

    @Test
    fun `cache de 60 minutos evita llamadas repetidas dentro de la ventana`() = runTest {
        var now = 1_000_000L
        every { settingsDataStore.cachedWeatherSummary } returns flowOf(null)
        coEvery { apiService.getCurrentWeather(any(), any(), any(), any()) } returns OpenMeteoResponseDto(
            current = OpenMeteoCurrentDto(temperature2m = 21.6, weatherCode = 1)
        )

        val repo = WeatherRepositoryImpl(apiService, settingsDataStore) { now }

        val first = repo.getTalaveraWeather()
        assertNotNull(first)
        assertEquals(22, first!!.temperatureCelsius)
        assertTrue(first.isOutdoorFriendly)

        now += 30L * 60L * 1000L // +30 minutos
        val second = repo.getTalaveraWeather()
        assertEquals(first, second)

        coVerify(exactly = 1) { apiService.getCurrentWeather(any(), any(), any(), any()) }

        now += 31L * 60L * 1000L // +61 minutos totales -> expira
        coEvery { apiService.getCurrentWeather(any(), any(), any(), any()) } returns OpenMeteoResponseDto(
            current = OpenMeteoCurrentDto(temperature2m = 14.2, weatherCode = 63)
        )
        val third = repo.getTalaveraWeather()
        assertNotNull(third)
        assertEquals(14, third!!.temperatureCelsius)
        assertFalse(third.isOutdoorFriendly)
        coVerify(exactly = 2) { apiService.getCurrentWeather(any(), any(), any(), any()) }
    }

    @Test
    fun `ante error de red degrada silenciosamente devolviendo null sin lanzar excepcion`() = runTest {
        every { settingsDataStore.cachedWeatherSummary } returns flowOf(null)
        coEvery { apiService.getCurrentWeather(any(), any(), any(), any()) } throws IOException("Offline")

        val repo = WeatherRepositoryImpl(apiService, settingsDataStore) { 10_000L }

        val result = repo.getTalaveraWeather()
        assertNull(result)
    }

    @Test
    fun `reutiliza cache persistida en DataStore si aun no ha caducado`() = runTest {
        val persisted = WeatherSummary(
            temperatureCelsius = 19,
            conditionLabel = "Despejado",
            isOutdoorFriendly = true,
            recommendationHint = "Buen día",
            fetchedAtMillis = 100_000L
        )
        every { settingsDataStore.cachedWeatherSummary } returns flowOf(persisted)

        val repo = WeatherRepositoryImpl(apiService, settingsDataStore) { 100_000L + 10L * 60L * 1000L }

        val result = repo.getTalaveraWeather()
        assertEquals(persisted, result)
        coVerify(exactly = 0) { apiService.getCurrentWeather(any(), any(), any(), any()) }
    }
}
