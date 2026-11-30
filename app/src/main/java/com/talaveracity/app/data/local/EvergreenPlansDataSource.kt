package com.talaveracity.app.data.local

import android.content.Context
import com.talaveracity.app.data.remote.RemotePlanDto
import com.talaveracity.app.domain.model.Plan
import com.talaveracity.app.domain.model.PlanOrigen
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import javax.inject.Inject

/**
 * Fuente de lectura del catálogo curado embebido en `assets/evergreen_plans.json`.
 */
interface EvergreenPlansDataSource {
    suspend fun loadEvergreenPlans(): List<Plan>
}

class AssetEvergreenPlansDataSource @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val json: Json
) : EvergreenPlansDataSource {

    @Volatile
    private var cachedPlans: List<Plan>? = null

    override suspend fun loadEvergreenPlans(): List<Plan> {
        cachedPlans?.let { return it }
        return withContext(Dispatchers.IO) {
            cachedPlans?.let { return@withContext it }
            val rawJson = context.assets.open(ASSET_FILE_NAME).bufferedReader(Charsets.UTF_8).use {
                it.readText()
            }
            val parsed = json.decodeFromString<List<RemotePlanDto>>(rawJson)
                .map { dto -> dto.toDomain(PlanOrigen.EVERGREEN) }
            cachedPlans = parsed
            parsed
        }
    }

    companion object {
        const val ASSET_FILE_NAME = "evergreen_plans.json"
    }
}
