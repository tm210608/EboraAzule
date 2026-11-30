package com.talaveracity.app.data.repository

import com.talaveracity.app.data.local.SettingsDataStore
import com.talaveracity.app.data.remote.OpenMeteoApiService
import com.talaveracity.app.data.remote.toWeatherSummary
import com.talaveracity.app.domain.model.WeatherSummary
import com.talaveracity.app.domain.repository.WeatherRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Repositorio meteorológico ligero sobre Open-Meteo con caché de 60 minutos
 * en memoria y DataStore. Degrada silenciosamente devolviendo `null` sin conexión.
 */
class WeatherRepositoryImpl(
    private val apiService: OpenMeteoApiService,
    private val settingsDataStore: SettingsDataStore,
    private val clockMillis: () -> Long
) : WeatherRepository {

    @Inject
    constructor(
        apiService: OpenMeteoApiService,
        settingsDataStore: SettingsDataStore
    ) : this(apiService, settingsDataStore, { System.currentTimeMillis() })

    @Volatile
    private var memoryCache: WeatherSummary? = null

    override suspend fun getTalaveraWeather(): WeatherSummary? = withContext(Dispatchers.IO) {
        val now = clockMillis()

        memoryCache?.let { cached ->
            if (isFresh(cached, now)) {
                return@withContext cached
            }
        }

        val persisted = runCatching { settingsDataStore.cachedWeatherSummary.firstOrNull() }
            .getOrNull()
        if (persisted != null && isFresh(persisted, now)) {
            memoryCache = persisted
            return@withContext persisted
        }

        try {
            val response = apiService.getCurrentWeather()
            val summary = response.toWeatherSummary(fetchedAtMillis = now) ?: return@withContext null
            memoryCache = summary
            runCatching { settingsDataStore.saveWeatherSummary(summary) }
            summary
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    private fun isFresh(summary: WeatherSummary, nowMillis: Long): Boolean {
        val age = nowMillis - summary.fetchedAtMillis
        return age in 0..CACHE_TTL_MILLIS
    }

    companion object {
        const val CACHE_TTL_MILLIS = 60L * 60L * 1000L
    }
}
