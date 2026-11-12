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
    fun `todos los puntos de interes tienen un recurso de imagen real asignado a su comarca`() {
        PuntoInteres.values().forEach { poi ->
            val expectedRes = when (poi.zona) {
                ZonaGuia.SIERRA_SAN_VICENTE -> R.drawable.comarca_sierra_san_vicente
                ZonaGuia.LA_JARA -> R.drawable.comarca_la_jara
                ZonaGuia.CAMPANA_OROPESA -> R.drawable.comarca_campana_oropesa
                ZonaGuia.TALAVERA_CIUDAD,
                ZonaGuia.TODAS -> R.drawable.bg_talavera_tajo_sunset
            }
            assertEquals(expectedRes, poi.imageRes, "POI ${poi.id} no tiene asignada la foto real de su comarca")
        }
    }
}
