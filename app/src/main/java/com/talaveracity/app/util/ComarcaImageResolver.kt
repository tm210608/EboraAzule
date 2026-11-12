package com.talaveracity.app.util

import com.talaveracity.app.R
import com.talaveracity.app.domain.model.CulturalEvent
import com.talaveracity.app.domain.model.ZonaGuia

/**
 * Proveedor de imágenes auténticas y verificadas de Talavera de la Reina
 * y sus tres comarcas históricas (Sierra de San Vicente, La Jara y Campana de Oropesa).
 * Evita fotografías genéricas, stock aleatorio o castillos de fantasía.
 */
object ComarcaImageResolver {

    /**
     * Resuelve el modelo de imagen para un [CulturalEvent]:
     * Si el evento no tiene imagen o tiene una URL de stock/placeholder de Unsplash,
     * asigna la fotografía real de la comarca según su ubicación o categoría.
     */
    fun resolveEventImage(event: CulturalEvent): Any {
        val url = event.imageUrl.trim()
        if (url.isNotBlank() &&
            !url.contains("unsplash", ignoreCase = true) &&
            !url.contains("photo-1543783230-050414a6003b")
        ) {
            return url
        }
        return resolveLocationToDrawable(event.location, event.categoryTag)
    }

    /**
     * Resuelve el recurso drawable de la comarca según el municipio o la zona.
     */
    fun resolveLocationToDrawable(location: String, categoryTag: String = ""): Int {
        val text = "$location $categoryTag".lowercase()
        return when {
            text.contains("oropesa") || text.contains("lagartera") || text.contains("caleruela") ||
                text.contains("herreruela") || text.contains("torrico") || text.contains("valdeverdeja") ||
                text.contains("campana") -> {
                R.drawable.comarca_campana_oropesa
            }
            text.contains("san vicente") || text.contains("cazalegas") || text.contains("bayuela") ||
                text.contains("pepino") || text.contains("mejorada") || text.contains("segurilla") ||
                text.contains("hinojosa") || text.contains("navamorcuende") || text.contains("marrupe") ||
                text.contains("cervera") || text.contains("cardiel") || text.contains("almendral") ||
                text.contains("sotillo") || text.contains("sierra") -> {
                R.drawable.comarca_sierra_san_vicente
            }
            text.contains("jara") || text.contains("navalmorales") || text.contains("navalucillos") ||
                text.contains("alcaudete") || text.contains("belvis") || text.contains("belvís") ||
                text.contains("arzobispo") || text.contains("aldeanueva") || text.contains("espinoso") ||
                text.contains("ricomalillo") || text.contains("alcolea") -> {
                R.drawable.comarca_la_jara
            }
            else -> R.drawable.bg_talavera_tajo_sunset
        }
    }

    /**
     * Resuelve el drawable para una [ZonaGuia].
     */
    fun resolveZonaToDrawable(zona: ZonaGuia): Int {
        return when (zona) {
            ZonaGuia.SIERRA_SAN_VICENTE -> R.drawable.comarca_sierra_san_vicente
            ZonaGuia.LA_JARA -> R.drawable.comarca_la_jara
            ZonaGuia.CAMPANA_OROPESA -> R.drawable.comarca_campana_oropesa
            ZonaGuia.TALAVERA_CIUDAD,
            ZonaGuia.TODAS -> R.drawable.bg_talavera_tajo_sunset
        }
    }
}
