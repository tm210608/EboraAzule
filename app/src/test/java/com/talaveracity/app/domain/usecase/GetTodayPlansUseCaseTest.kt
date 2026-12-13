package com.talaveracity.app.domain.usecase

import app.cash.turbine.test
import com.talaveracity.app.domain.model.Plan
import com.talaveracity.app.domain.model.PlanCoste
import com.talaveracity.app.domain.model.PlanMomento
import com.talaveracity.app.domain.model.PlanOrigen
import com.talaveracity.app.domain.model.PlanVibra
import com.talaveracity.app.domain.model.WeatherSummary
import com.talaveracity.app.domain.model.ZonaGuia
import com.talaveracity.app.domain.repository.PlanRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class GetTodayPlansUseCaseTest {

    private val repository: PlanRepository = mockk()
    private val useCase = GetTodayPlansUseCase(repository)

    private val samplePlans = listOf(
        plan(
            id = "p1",
            title = "Tapeo por Plaza del Pan",
            momento = PlanMomento.ESTE_FINDE,
            vibras = setOf(PlanVibra.GRATIS, PlanVibra.TAPEO_GASTRO),
            zona = ZonaGuia.TALAVERA_CIUDAD,
            isOutdoor = true,
            origen = PlanOrigen.EVERGREEN
        ),
        plan(
            id = "p2",
            title = "Exposición en Museo Ruiz de Luna",
            momento = PlanMomento.ESTE_FINDE,
            vibras = setOf(PlanVibra.GRATIS, PlanVibra.CULTURA_MUSICA),
            zona = ZonaGuia.TALAVERA_CIUDAD,
            isOutdoor = false,
            origen = PlanOrigen.EVERGREEN
        ),
        plan(
            id = "p3",
            title = "Concierto en Teatro Palenque",
            momento = PlanMomento.HOY,
            vibras = setOf(PlanVibra.CULTURA_MUSICA),
            zona = ZonaGuia.TALAVERA_CIUDAD,
            isOutdoor = false,
            origen = PlanOrigen.CURADO_REMOTO,
            isFeatured = true
        ),
        plan(
            id = "p4",
            title = "Castañar del Piélago en San Vicente",
            momento = PlanMomento.ESTE_FINDE,
            vibras = setOf(PlanVibra.GRATIS, PlanVibra.AIRE_LIBRE, PlanVibra.ESCAPADA_COMARCA),
            zona = ZonaGuia.SIERRA_SAN_VICENTE,
            isOutdoor = true,
            origen = PlanOrigen.POI_COMARCA
        )
    )

    @Test
    fun `filtrar por momento y vibra combinados devuelve solo coincidencias exactas`() {
        val result = useCase.filterAndSort(
            plans = samplePlans,
            momento = PlanMomento.ESTE_FINDE,
            vibra = PlanVibra.GRATIS
        )

        assertEquals(3, result.size)
        assertTrue(result.all { it.momento == PlanMomento.ESTE_FINDE && PlanVibra.GRATIS in it.vibras })
    }

    @Test
    fun `busqueda ignora tildes y mayusculas`() {
        val result = useCase.filterAndSort(
            plans = samplePlans,
            searchQuery = "exposicion pielago"
        )

        assertTrue(result.isEmpty())

        val single = useCase.filterAndSort(
            plans = samplePlans,
            searchQuery = "castanar pielago"
        )
        assertEquals(listOf("p4"), single.map { it.id })
    }

    @Test
    fun `con mal tiempo prioriza planes de interior sobre aire libre`() {
        val rainyWeather = WeatherSummary(
            temperatureCelsius = 12,
            conditionLabel = "Lluvia",
            isOutdoorFriendly = false,
            recommendationHint = "Mejor bajo techo",
            fetchedAtMillis = 1000L
        )

        val result = useCase.filterAndSort(
            plans = samplePlans,
            momento = PlanMomento.ESTE_FINDE,
            weather = rainyWeather
        )

        assertEquals("p2", result.first().id)
    }

    @Test
    fun `preferencias de zona comarca e intereses elevan la relevancia y featured va primero`() = runTest {
        every { repository.observePlans() } returns flowOf(samplePlans)

        useCase(
            preferredInterests = setOf("Naturaleza y sierra"),
            preferredZone = "Comarca"
        ).test {
            val emitted = awaitItem()
            assertEquals("p3", emitted.first().id) // isFeatured siempre primero
            assertEquals("p4", emitted[1].id) // Sierra de San Vicente + Naturaleza sube por encima de p1/p2
            awaitComplete()
        }
    }

    private fun plan(
        id: String,
        title: String,
        momento: PlanMomento,
        vibras: Set<PlanVibra>,
        zona: ZonaGuia,
        isOutdoor: Boolean,
        origen: PlanOrigen,
        isFeatured: Boolean = false
    ): Plan = Plan(
        id = id,
        title = title,
        summary = title,
        description = title,
        momento = momento,
        vibras = vibras,
        coste = PlanCoste.GRATIS,
        priceLabel = "Gratis",
        location = zona.label,
        zona = zona,
        durationLabel = "1h",
        scheduleLabel = "Hoy",
        sourceName = "Tuverah",
        origen = origen,
        isFeatured = isFeatured,
        isOutdoor = isOutdoor
    )
}
