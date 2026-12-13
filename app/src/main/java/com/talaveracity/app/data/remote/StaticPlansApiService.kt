package com.talaveracity.app.data.remote

import retrofit2.http.GET
import retrofit2.http.Url

/**
 * Servicio ligero para cartelera estática remota en GitHub Raw / CDN sin servidor propio.
 * Consume el catálogo versionado en `catalog/plans.json` de la rama `main`
 * con respaldo automático en la caché Room y en `evergreen_plans.json`.
 */
interface StaticPlansApiService {
    @GET
    suspend fun fetchStaticPlans(@Url url: String): List<RemotePlanDto>

    companion object {
        const val STATIC_PLANS_URL: String =
            "https://raw.githubusercontent.com/tm210608/EboraAzule/main/catalog/plans.json"
    }
}

data class StaticPlansConfig(
    val url: String = StaticPlansApiService.STATIC_PLANS_URL
)
