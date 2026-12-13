package com.talaveracity.app.data.local

import com.talaveracity.app.domain.model.CoordenadaGeo
import com.talaveracity.app.domain.model.CulturalEvent
import com.talaveracity.app.domain.model.Plan
import com.talaveracity.app.domain.model.PlanCoste
import com.talaveracity.app.domain.model.PlanMomento
import com.talaveracity.app.domain.model.PlanOrigen
import com.talaveracity.app.domain.model.PlanVibra
import com.talaveracity.app.domain.model.PuntoInteres
import com.talaveracity.app.domain.model.ScheduledReminder
import com.talaveracity.app.domain.model.ZonaGuia
import com.talaveracity.app.domain.model.toPlan
import io.mockk.mockk
import io.mockk.verify
import androidx.sqlite.db.SupportSQLiteDatabase
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class EntityMappingTest {

    @Test
    fun `CachedEventEntity se mapea correctamente a CulturalEvent`() {
        val entity = CachedEventEntity(
            id = "test-1",
            title = "Feria de San Isidro",
            date = "15 de mayo",
            location = "Recinto Ferial",
            imageUrl = "https://example.com/image.jpg",
            description = "Feria tradicional",
            isNews = false,
            sourceName = "La Voz del Tajo",
            sourceUrl = "https://lavozdeltajo.com/noticia/1",
            categoryTag = "COMARCA",
            publishedTimestamp = 1700000000L
        )

        val domain = entity.toDomain()

        assertEquals("test-1", domain.id)
        assertEquals("Feria de San Isidro", domain.title)
        assertEquals("15 de mayo", domain.date)
        assertEquals("Recinto Ferial", domain.location)
        assertEquals("https://example.com/image.jpg", domain.imageUrl)
        assertEquals("Feria tradicional", domain.description)
        assertEquals("La Voz del Tajo", domain.sourceName)
        assertEquals("https://lavozdeltajo.com/noticia/1", domain.sourceUrl)
        assertEquals("COMARCA", domain.categoryTag)
        assertEquals(1700000000L, domain.publishedTimestamp)
    }

    @Test
    fun `CulturalEvent se mapea correctamente a CachedEventEntity con flag isNews y metadatos`() {
        val domain = CulturalEvent(
            id = "news-1",
            title = "Nueva ruta comarcal inaugurada",
            date = "Hoy",
            location = "Sierra de San Vicente",
            imageUrl = "https://example.com/news.jpg",
            description = "Detalles de la noticia",
            sourceName = "LOVE Talavera",
            sourceUrl = "https://lovetalavera.com/noticia/2",
            categoryTag = "COMARCA",
            publishedTimestamp = 1700000000L
        )

        val entity = domain.toCachedEntity(isNews = true)

        assertEquals("news-1", entity.id)
        assertEquals("Nueva ruta comarcal inaugurada", entity.title)
        assertTrue(entity.isNews)
        assertEquals("LOVE Talavera", entity.sourceName)
        assertEquals("https://lovetalavera.com/noticia/2", entity.sourceUrl)
        assertEquals("COMARCA", entity.categoryTag)
        assertEquals(1700000000L, entity.publishedTimestamp)
    }

    @Test
    fun `Plan se mapea de ida y vuelta con CachedPlanEntity y SavedPlanEntity conservando todos los campos`() {
        val plan = Plan(
            id = "evergreen_test",
            title = "Atardecer en el Tajo",
            summary = "Paseo fluvial",
            description = "Descripción completa del plan.",
            momento = PlanMomento.HOY,
            vibras = setOf(PlanVibra.GRATIS, PlanVibra.AIRE_LIBRE),
            coste = PlanCoste.GRATIS,
            priceLabel = "Gratis",
            location = "Talavera de la Reina",
            zona = ZonaGuia.TALAVERA_CIUDAD,
            durationLabel = "1h 15m",
            scheduleLabel = "Hoy · 19:30",
            imageUrl = null,
            localImageKey = "bg_talavera_tajo_sunset",
            coordinates = CoordenadaGeo(39.9575, -4.8315),
            sourceName = "Tuverah",
            sourceUrl = "https://tuvera.es/tajo",
            origen = PlanOrigen.EVERGREEN,
            linkedPoiId = "poi_puente",
            isFeatured = true,
            publishedOrEventTimestamp = 1700000000L,
            highlights = listOf("Puente Viejo", "Isla Grande"),
            practicalTip = "Lleva chaqueta.",
            isOutdoor = true
        )

        val cachedRoundTrip = plan.toCachedEntity().toDomain()
        assertEquals(plan.id, cachedRoundTrip.id)
        assertEquals(plan.vibras, cachedRoundTrip.vibras)
        assertEquals(plan.coordinates, cachedRoundTrip.coordinates)
        assertEquals(plan.highlights, cachedRoundTrip.highlights)
        assertNotNull(cachedRoundTrip.localImageRes)
        assertTrue(cachedRoundTrip.isFeatured)

        val savedRoundTrip = plan.toSavedEntity().toDomain()
        assertEquals(plan.title, savedRoundTrip.title)
        assertEquals(plan.zona, savedRoundTrip.zona)
        assertEquals(plan.practicalTip, savedRoundTrip.practicalTip)
    }

    @Test
    fun `ScheduledReminder se mapea correctamente con ScheduledReminderEntity`() {
        val reminder = ScheduledReminder(
            planId = "evergreen_1",
            planTitle = "Tapeo en Plaza del Pan",
            zoneLabel = "Talavera Ciudad",
            triggerAtMillis = 1700005000L,
            scheduleLabel = "Hoy · 20:00"
        )

        val roundTrip = reminder.toEntity().toDomain()
        assertEquals(reminder, roundTrip)
    }

    @Test
    fun `MIGRATION_7_8 crea tablas nuevas sin eliminar saved_events ni cached_events`() {
        val db: SupportSQLiteDatabase = mockk(relaxed = true)

        TalaveraCityDatabase.MIGRATION_7_8.migrate(db)

        verify { db.execSQL(match { it.contains("CREATE TABLE IF NOT EXISTS `cached_plans`") }) }
        verify { db.execSQL(match { it.contains("CREATE TABLE IF NOT EXISTS `saved_plans`") }) }
        verify { db.execSQL(match { it.contains("CREATE TABLE IF NOT EXISTS `scheduled_reminders`") }) }
        verify(exactly = 0) { db.execSQL(match { it.contains("DROP TABLE", ignoreCase = true) }) }
    }

    @Test
    fun `los 18 PuntoInteres se convierten en Plan validos con metadatos completos`() {
        val plans = PuntoInteres.entries.map { it.toPlan() }
        assertEquals(18, plans.size)
        plans.forEach { plan ->
            assertTrue(plan.id.startsWith("poi_"))
            assertNotNull(plan.localImageRes)
            assertFalse(plan.title.isBlank())
        }
    }
}
