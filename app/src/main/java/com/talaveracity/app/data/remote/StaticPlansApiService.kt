package com.talaveracity.app.data.remote

import retrofit2.http.GET
import retrofit2.http.Url

/**
 * Servicio ligero para cartelera estática remota en GitHub Pages / CDN sin servidor propio.
 * Permanece desactivado por defecto ([STATIC_PLANS_URL] vacía) hasta publicar el JSON remoto,
 * evitando peticiones 404 innecesarias en runtime.
 */
interface StaticPlansApiService {
    @GET
    suspend fun fetchStaticPlans(@Url url: String): List<RemotePlanDto>

    companion object {
        const val STATIC_PLANS_URL: String = ""
    }
}

data class StaticPlansConfig(
    val url: String = StaticPlansApiService.STATIC_PLANS_URL
)
