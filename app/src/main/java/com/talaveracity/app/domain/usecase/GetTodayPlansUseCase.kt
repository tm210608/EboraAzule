package com.talaveracity.app.domain.usecase

import com.talaveracity.app.domain.model.Plan
import com.talaveracity.app.domain.model.PlanMomento
import com.talaveracity.app.domain.model.PlanOrigen
import com.talaveracity.app.domain.model.PlanVibra
import com.talaveracity.app.domain.model.WeatherSummary
import com.talaveracity.app.domain.model.ZonaGuia
import com.talaveracity.app.domain.model.normalizePlanText
import com.talaveracity.app.domain.repository.PlanRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Filtra y ordena el catálogo unificado de planes por momento temporal, vibra,
 * zona, búsqueda normalizada, intereses locales del usuario y contexto climático.
 */
class GetTodayPlansUseCase @Inject constructor(
    private val planRepository: PlanRepository
) {
    operator fun invoke(
        momento: PlanMomento? = null,
        vibra: PlanVibra? = null,
        zona: ZonaGuia = ZonaGuia.TODAS,
        searchQuery: String = "",
        preferredInterests: Set<String> = emptySet(),
        preferredZone: String = "",
        weather: WeatherSummary? = null
    ): Flow<List<Plan>> {
        return planRepository.observePlans().map { plans ->
            filterAndSort(
                plans = plans,
                momento = momento,
                vibra = vibra,
                zona = zona,
                searchQuery = searchQuery,
                preferredInterests = preferredInterests,
                preferredZone = preferredZone,
                weather = weather
            )
        }
    }

    fun filterAndSort(
        plans: List<Plan>,
        momento: PlanMomento? = null,
        vibra: PlanVibra? = null,
        zona: ZonaGuia = ZonaGuia.TODAS,
        searchQuery: String = "",
        preferredInterests: Set<String> = emptySet(),
        preferredZone: String = "",
        weather: WeatherSummary? = null
    ): List<Plan> {
        val normalizedQuery = normalizePlanText(searchQuery)
        val queryTokens = if (normalizedQuery.isBlank()) emptyList() else normalizedQuery.split(" ")
        val normalizedInterests = preferredInterests.map(::normalizePlanText).filter { it.isNotBlank() }
        val normalizedPreferredZone = normalizePlanText(preferredZone)

        return plans
            .asSequence()
            .filter { plan -> momento == null || plan.momento == momento }
            .filter { plan -> vibra == null || vibra in plan.vibras }
            .filter { plan -> zona == ZonaGuia.TODAS || plan.zona == zona }
            .filter { plan ->
                if (queryTokens.isEmpty()) {
                    true
                } else {
                    val searchable = normalizePlanText(
                        "${plan.title} ${plan.summary} ${plan.description} ${plan.location} ${plan.zona.label}"
                    )
                    queryTokens.all { token -> searchable.contains(token) }
                }
            }
            .sortedWith(
                compareByDescending<Plan> { it.isFeatured }
                    .thenByDescending { plan ->
                        relevanceScore(
                            plan = plan,
                            normalizedInterests = normalizedInterests,
                            normalizedPreferredZone = normalizedPreferredZone,
                            weather = weather
                        )
                    }
                    .thenByDescending { it.publishedOrEventTimestamp }
                    .thenBy { it.title }
            )
            .toList()
    }

    private fun relevanceScore(
        plan: Plan,
        normalizedInterests: List<String>,
        normalizedPreferredZone: String,
        weather: WeatherSummary?
    ): Int {
        var score = when (plan.origen) {
            PlanOrigen.CURADO_REMOTO -> 40
            PlanOrigen.RSS_OCIO -> 30
            PlanOrigen.EVERGREEN -> 20
            PlanOrigen.POI_COMARCA -> 10
        }

        if (normalizedPreferredZone.isNotBlank()) {
            val isComarcaPref = normalizedPreferredZone.contains("comarca") &&
                plan.zona != ZonaGuia.TALAVERA_CIUDAD && plan.zona != ZonaGuia.TODAS
            val isCityPref = normalizedPreferredZone.contains("talavera") &&
                plan.zona == ZonaGuia.TALAVERA_CIUDAD
            if (isComarcaPref || isCityPref || normalizePlanText(plan.zona.label) == normalizedPreferredZone) {
                score += 18
            }
        }

        if (normalizedInterests.isNotEmpty()) {
            val vibraLabels = plan.vibras.joinToString(" ") { normalizePlanText(it.label) }
            val text = normalizePlanText("${plan.title} ${plan.summary} $vibraLabels")
            val matches = normalizedInterests.count { interest ->
                when {
                    interest.contains("concierto") || interest.contains("cultura") ->
                        PlanVibra.CULTURA_MUSICA in plan.vibras
                    interest.contains("tapeo") || interest.contains("tardeo") || interest.contains("gastro") ->
                        PlanVibra.TAPEO_GASTRO in plan.vibras
                    interest.contains("naturaleza") || interest.contains("sierra") || interest.contains("deporte") ->
                        PlanVibra.AIRE_LIBRE in plan.vibras || PlanVibra.ESCAPADA_COMARCA in plan.vibras
                    interest.contains("pueblo") ->
                        PlanVibra.ESCAPADA_COMARCA in plan.vibras
                    interest.contains("gratis") ->
                        PlanVibra.GRATIS in plan.vibras
                    else -> text.contains(interest)
                }
            }
            score += matches * 12
        }

        if (weather != null) {
            score += when {
                !weather.isOutdoorFriendly && !plan.isOutdoor -> 25
                weather.isOutdoorFriendly && plan.isOutdoor -> 10
                else -> 0
            }
        }

        return score
    }
}
