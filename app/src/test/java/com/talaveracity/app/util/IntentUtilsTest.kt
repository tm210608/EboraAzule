package com.talaveracity.app.util

import com.talaveracity.app.R
import com.talaveracity.app.domain.model.PuntoInteres
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class IntentUtilsTest {

    @Test
    fun `formatShareContent combina titulo texto y url con firma Tuvera`() {
        val result = IntentUtils.formatShareContent(
            title = "Senda de Viriato",
            text = "Ruta serrana en Castillo de Bayuela.",
            url = "https://tuvera.es/senda"
        )

        assertTrue(result.contains("Senda de Viriato"))
        assertTrue(result.contains("Ruta serrana en Castillo de Bayuela."))
        assertTrue(result.contains("https://tuvera.es/senda"))
        assertTrue(result.contains("Visto en Tuverah."))
        assertFalse(result.contains("TalaveraCity"))
        assertFalse(result.contains("TalaGo"))
    }

    @Test
    fun `formatPlanShareText usa la plantilla oficial de Tuvera`() {
        val formatted = IntentUtils.formatPlanShareText(
            title = "Acústico en el Puente Romano",
            zone = "Talavera Ciudad",
            schedule = "Hoy · 20:30"
        )
        assertEquals(
            "Oye, ¿nos apuntamos a esto? 👉 Acústico en el Puente Romano (Talavera Ciudad · Hoy · 20:30). Visto en Tuverah.",
            formatted
        )
    }

    @Test
    fun `formatShareContent omite url si es nula o vacia`() {
        val resultNull = IntentUtils.formatShareContent("Título", "Descripción", null)
        val resultBlank = IntentUtils.formatShareContent("Título", "Descripción", "   ")

        assertFalse(resultNull.contains("http"))
        assertFalse(resultBlank.contains("http"))
        assertTrue(resultNull.contains("Título"))
        assertTrue(resultNull.contains("Descripción"))
    }

    @Test
    fun `formatShareContent nunca devuelve cadena vacia ante entradas en blanco`() {
        val result = IntentUtils.formatShareContent("", "  ", null)
        assertTrue(result.isNotBlank())
        assertTrue(result.contains("Tuverah"))
    }

    @Test
    fun `buildGeoUriString formatea coordenadas con y sin etiqueta codificada`() {
        val plain = IntentUtils.buildGeoUriString(39.9583, -4.8322, null)
        assertEquals("geo:39.9583,-4.8322", plain)

        val blankLabel = IntentUtils.buildGeoUriString(39.9583, -4.8322, "   ")
        assertEquals("geo:39.9583,-4.8322", blankLabel)

        val labeled = IntentUtils.buildGeoUriString(39.9588, -4.8310, "Basílica del Prado")
        assertTrue(labeled.startsWith("geo:39.9588,-4.831?q=39.9588,-4.831("))
        assertTrue(labeled.contains("Bas%C3%ADlica%20del%20Prado"))
    }

    @Test
    fun `buildMapWebFallbackUrl genera url valida de Google Maps`() {
        val url = IntentUtils.buildMapWebFallbackUrl(40.1072, -4.6853)
        assertEquals("https://www.google.com/maps/search/?api=1&query=40.1072,-4.6853", url)
    }

    @Test
    fun `NotificationHelper formatea aviso con marca Tuvera`() {
        val (title, body) = NotificationHelper.formatScheduledReminderCopy(
            planTitle = "Tapeo por Plaza del Pan",
            zoneLabel = "Talavera Ciudad"
        )
        assertEquals("En un rato tienes plan", title)
        assertEquals("Tapeo por Plaza del Pan empieza pronto en Talavera Ciudad.", body)
    }

    @Test
    fun `los 18 POIs usan fotos locales especificas y fromId funciona`() {
        val bannerResources = setOf(
            R.drawable.comarca_sierra_san_vicente,
            R.drawable.comarca_la_jara,
            R.drawable.comarca_campana_oropesa,
            R.drawable.bg_talavera_tajo_sunset
        )
        PuntoInteres.entries.forEach { poi ->
            assertFalse(
                bannerResources.contains(poi.imageRes),
                "POI ${poi.id} no debe usar un banner genérico"
            )
            assertEquals(poi, PuntoInteres.fromId(poi.id))
        }
        assertNotEquals(0, PuntoInteres.SendaViriatoBayuela.imageRes)
        assertNull(PuntoInteres.fromId(""))
    }
}
