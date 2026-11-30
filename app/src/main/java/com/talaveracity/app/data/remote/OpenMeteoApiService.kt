package com.talaveracity.app.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Cliente ligero de Open-Meteo (sin API key) para obtener la previsión actual en Talavera de la Reina.
 */
interface OpenMeteoApiService {
    @GET("v1/forecast")
    suspend fun getCurrentWeather(
        @Query("latitude") latitude: Double = TALAVERA_LATITUDE,
        @Query("longitude") longitude: Double = TALAVERA_LONGITUDE,
        @Query("current") current: String = "temperature_2m,weather_code",
        @Query("timezone") timezone: String = "Europe/Madrid"
    ): OpenMeteoResponseDto

    companion object {
        const val BASE_URL = "https://api.open-meteo.com/"
        const val TALAVERA_LATITUDE = 39.9635
        const val TALAVERA_LONGITUDE = -4.8308
    }
}
