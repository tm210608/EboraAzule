package com.talaveracity.app.domain.usecase

import com.talaveracity.app.domain.model.Plan
import com.talaveracity.app.domain.model.PlanCoste
import com.talaveracity.app.domain.model.PlanMomento
import com.talaveracity.app.domain.model.PlanOrigen
import com.talaveracity.app.domain.model.PlanVibra
import com.talaveracity.app.domain.model.ZonaGuia
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import kotlin.random.Random

class PickRandomPlanUseCaseTest {

    private val useCase = PickRandomPlanUseCase(Random(42))

    @Test
    fun `devuelve null cuando la lista de candidatos esta vacia`() {
        assertNull(useCase(emptyList(), lastRandomPlanId = "a"))
    }

    @Test
    fun `devuelve el unico plan disponible cuando solo hay una opcion`() {
        val onlyPlan = dummyPlan("only")
        val picked = useCase(listOf(onlyPlan), lastRandomPlanId = "only")
        assertEquals(onlyPlan, picked)
    }

    @Test
    fun `no repite lastRandomPlanId de forma consecutiva cuando hay al menos dos opciones`() {
        val candidates = listOf(dummyPlan("p1"), dummyPlan("p2"))

        var lastId: String? = "p1"
        repeat(20) {
            val picked = useCase(candidates, lastRandomPlanId = lastId)!!
            assertNotEquals(lastId, picked.id)
            lastId = picked.id
        }
    }

    private fun dummyPlan(id: String): Plan = Plan(
        id = id,
        title = "Plan $id",
        summary = "Resumen",
        description = "Descripción",
        momento = PlanMomento.HOY,
        vibras = setOf(PlanVibra.GRATIS),
        coste = PlanCoste.GRATIS,
        priceLabel = "Gratis",
        location = "Talavera de la Reina",
        zona = ZonaGuia.TALAVERA_CIUDAD,
        durationLabel = "1h",
        scheduleLabel = "Hoy",
        sourceName = "Tuverah",
        origen = PlanOrigen.EVERGREEN
    )
}
