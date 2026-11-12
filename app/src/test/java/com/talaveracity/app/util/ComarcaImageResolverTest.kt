package com.talaveracity.app.util

import com.talaveracity.app.R
import com.talaveracity.app.domain.model.CulturalEvent
import com.talaveracity.app.domain.model.PuntoInteres
import com.talaveracity.app.domain.model.ZonaGuia
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ComarcaImageResolverTest {

    @Test
    fun `cuando evento tiene imagen real no-unsplash conserva la url original`() {
        val event = CulturalEvent(
            id = "1",
            title = "Noticia local",
            date = "Hoy",
            location = "Cazalegas",
            imageUrl = "https://lavozdeltajo.com/fotos/noticia.jpg",
            description = "Detalle"
        )
        val resolved = ComarcaImageResolver.resolveEventImage(event)
        assertEquals("https://lavozdeltajo.com/fotos/noticia.jpg", resolved)
    }

    @Test
    fun `cuando evento tiene url unsplash o vacia asigna foto real de su comarca`() {
        val bayuelaEvent = CulturalEvent(
            id = "2",
            title = "Ruta Viriato",
            date = "Hoy",
            location = "Castillo de Bayuela",
            imageUrl = "https://images.unsplash.com/photo-1543783230-050414a6003b?auto=format",
            description = "Detalle",
            categoryTag = "COMARCA"
        )
        val oropesaEvent = CulturalEvent(
            id = "3",
            title = "Jornadas Medievales",
            date = "Hoy",
            location = "Oropesa",
            imageUrl = "",
            description = "Detalle",
            categoryTag = "COMARCA"
        )
        val jaraEvent = CulturalEvent(
            id = "4",
            title = "Vía Verde",
            date = "Hoy",
            location = "Belvís de la Jara",
            imageUrl = "https://images.unsplash.com/stock-photo",
            description = "Detalle"
        )
        val talaveraEvent = CulturalEvent(
            id = "5",
            title = "Fiestas de San Mateo",
            date = "Hoy",
            location = "Talavera de la Reina",
            imageUrl = "",
            description = "Detalle"
        )

        assertEquals(R.drawable.comarca_sierra_san_vicente, ComarcaImageResolver.resolveEventImage(bayuelaEvent))
        assertEquals(R.drawable.comarca_campana_oropesa, ComarcaImageResolver.resolveEventImage(oropesaEvent))
        assertEquals(R.drawable.comarca_la_jara, ComarcaImageResolver.resolveEventImage(jaraEvent))
        assertEquals(R.drawable.bg_talavera_tajo_sunset, ComarcaImageResolver.resolveEventImage(talaveraEvent))
    }

    @Test
    fun `todos los puntos de interes tienen un recurso de imagen real asignado y distintivo`() {
        val allResources = PuntoInteres.values().map { it.imageRes }
        allResources.forEach { res ->
            org.junit.jupiter.api.Assertions.assertTrue(res > 0, "Recurso de imagen no válido")
        }

        // Verificar que los puntos de Sierra de San Vicente no comparten todos la misma imagen
        val sierraRes = PuntoInteres.values().filter { it.zona == ZonaGuia.SIERRA_SAN_VICENTE }.map { it.imageRes }.toSet()
        org.junit.jupiter.api.Assertions.assertTrue(sierraRes.size > 1, "Los puntos de San Vicente deben tener imágenes distintivas")

        // Verificar que los puntos de La Jara no comparten todos la misma imagen
        val jaraRes = PuntoInteres.values().filter { it.zona == ZonaGuia.LA_JARA }.map { it.imageRes }.toSet()
        org.junit.jupiter.api.Assertions.assertTrue(jaraRes.size > 1, "Los puntos de La Jara deben tener imágenes distintivas")
    }
}
