package com.talaveracity.app.ui.widget

import com.talaveracity.app.domain.model.Plan
import com.talaveracity.app.domain.model.PlanCoste
import com.talaveracity.app.domain.model.PlanMomento
import com.talaveracity.app.domain.model.PlanOrigen
import com.talaveracity.app.domain.model.PlanVibra
import com.talaveracity.app.domain.model.ZonaGuia
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class WidgetFormatterTest {

    @Test
    fun `selectFeaturedPlan prioriza el plan destacado vigente`() {
        val regular = samplePlan("p1", PlanMomento.HOY, isFeatured = false)
        val featured = samplePlan("p2", PlanMomento.ESTE_FINDE, isFeatured = true)

        val selected = WidgetPlanFormatter.selectFeaturedPlan(listOf(regular, featured))
        assertEquals("p2", selected?.id)
    }

    @Test
    fun `selectFeaturedPlan cae en plan de hoy o finde si no hay destacado`() {
        val anytime = samplePlan("p1", PlanMomento.CUALQUIER_DIA, isFeatured = false)
        val tonight = samplePlan("p2", PlanMomento.ESTA_NOCHE, isFeatured = false)

        val selected = WidgetPlanFormatter.selectFeaturedPlan(listOf(anytime, tonight))
        assertEquals("p2", selected?.id)
        assertNull(WidgetPlanFormatter.selectFeaturedPlan(emptyList()))
    }

    @Test
    fun `formatPlanForWidget incluye marca Tuvera, momento, titulo y zona`() {
        val plan = samplePlan("p1", PlanMomento.HOY, isFeatured = true)
        val display = WidgetPlanFormatter.formatPlanForWidget(plan)

        assertEquals("TUVERAH · HOY", display.header)
        assertEquals("Acústico en el Puente Romano", display.title)
        assertTrue(display.metadata.contains("Talavera Ciudad"))
        assertTrue(display.metadata.contains("20:30"))
        assertFalse(display.header.contains("TalaveraCity"))
        assertFalse(display.header.contains("TalaGo"))
    }

    @Test
    fun `formatPlanForWidget sin planes devuelve fallback limpio de Tuvera`() {
        val display = WidgetPlanFormatter.formatPlanForWidget(null)

        assertTrue(display.header.contains("TUVERAH"))
        assertTrue(display.title.contains("Talavera y comarca"))
        assertTrue(display.metadata.isNotBlank())
    }

    private fun samplePlan(id: String, momento: PlanMomento, isFeatured: Boolean) = Plan(
        id = id,
        title = "Acústico en el Puente Romano",
        summary = "Música junto al Tajo",
        description = "Plan de tardeo",
        momento = momento,
        vibras = setOf(PlanVibra.GRATIS),
        coste = PlanCoste.GRATIS,
        priceLabel = "Gratis",
        location = "Puente Romano",
        zona = ZonaGuia.TALAVERA_CIUDAD,
        durationLabel = "2h",
        scheduleLabel = "Hoy · 20:30",
        sourceName = "Guía Tuverah",
        origen = PlanOrigen.EVERGREEN,
        isFeatured = isFeatured
    )
}
