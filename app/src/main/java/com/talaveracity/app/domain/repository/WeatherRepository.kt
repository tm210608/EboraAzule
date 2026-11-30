package com.talaveracity.app.domain.repository

import com.talaveracity.app.domain.model.WeatherSummary

/**
 * Contrato de repositorio meteorológico ligero sin API key (degradación silenciosa ante fallo).
 */
interface WeatherRepository {
    suspend fun getTalaveraWeather(): WeatherSummary?
}
