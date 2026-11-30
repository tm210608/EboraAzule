package com.talaveracity.app.domain.usecase

import com.talaveracity.app.domain.model.Plan
import javax.inject.Inject
import kotlin.random.Random

/**
 * Selecciona un plan aleatorio dentro del subconjunto filtrado evitando repetir
 * el mismo plan de forma consecutiva cuando existan al menos dos alternativas.
 */
class PickRandomPlanUseCase(
    private val random: Random
) {
    @Inject
    constructor() : this(Random.Default)

    operator fun invoke(
        candidates: List<Plan>,
        lastRandomPlanId: String? = null
    ): Plan? {
        if (candidates.isEmpty()) return null
        if (candidates.size == 1) return candidates.first()

        val eligible = if (lastRandomPlanId != null) {
            candidates.filter { it.id != lastRandomPlanId }.ifEmpty { candidates }
        } else {
            candidates
        }
        return eligible[random.nextInt(eligible.size)]
    }
}
