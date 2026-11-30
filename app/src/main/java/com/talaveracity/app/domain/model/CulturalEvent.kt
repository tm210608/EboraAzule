package com.talaveracity.app.domain.model

import kotlinx.serialization.Serializable

/**
 * Filtros de categoría para noticias y actualidad de Talavera y Comarca.
 * Estética editorial limpia sin emojis decorativos.
 */
@Serializable
enum class NewsCategoryFilter(val label: String, val emoji: String = "") {
    TODO("Todo"),
    TALAVERA("Talavera"),
    COMARCA("Comarcas"),
    DEPORTES("Deportes"),
    AGENDA("Agenda Cultural"),
    OCIO_GASTRO("Gastronomía"),
    GUARDADOS("Guardados")
}

/**
 * Modelo de dominio para eventos culturales y noticias locales/comarcales.
 */
@Serializable
data class CulturalEvent(
    val id: String,
    val title: String,
    val date: String,
    val location: String,
    val imageUrl: String,
    val description: String,
    val sourceName: String = "Actualidad Talavera",
    val sourceUrl: String = "",
    val categoryTag: String = "CIUDAD",
    val publishedTimestamp: Long = 0L
) {
    val category: String
        get() = if (categoryTag.isNotBlank()) categoryTag else location

    val readingTimeMinutes: Int
        get() {
            val words = description.trim().split(Regex("\\s+")).count { it.isNotBlank() }
            return maxOf(1, (words + 179) / 180)
        }

    /**
     * Determina si la noticia/evento RSS representa un plan de ocio accionable
     * (conciertos, exposiciones, tapeo, rutas, agenda) excluyendo política municipal,
     * sucesos, obras o información burocrática general.
     */
    fun isActionableLeisurePlan(): Boolean {
        val normalized = normalizePlanText("$title $description")
        if (normalized.isBlank()) return false

        if (BLOCKED_NEWS_SIGNALS.any { normalized.contains(it) }) {
            return false
        }

        val hasActionableSignal = ACTIONABLE_LEISURE_SIGNALS.any { normalized.contains(it) }
        return when (categoryTag) {
            "AGENDA" -> true
            "CULTURA", "OCIO_GASTRO" -> hasActionableSignal
            "COMARCA" -> hasActionableSignal
            else -> false
        }
    }

    private companion object {
        val BLOCKED_NEWS_SIGNALS = listOf(
            "pleno municipal",
            "detenido",
            "detenida",
            "guardia civil",
            "policia nacional",
            "policia local",
            "accidente",
            "siniestro",
            "suceso",
            "juzgado",
            "tribunal",
            "condena",
            "mocion",
            "presupuestos",
            "licitacion",
            "fallece",
            "fallecido",
            "herido",
            "incendio",
            "robo",
            "agresion",
            "corte de trafico",
            "subvencion",
            "huelga"
        )

        val ACTIONABLE_LEISURE_SIGNALS = listOf(
            "concierto",
            "festival",
            "teatro",
            "exposicion",
            "taller",
            "ruta",
            "senderismo",
            "feria",
            "mercado medieval",
            "mercadillo",
            "tapas",
            "tapeo",
            "gastronom",
            "musica en directo",
            "cine",
            "espectaculo",
            "visita guiada",
            "fiestas",
            "fiesta del agua",
            "jornadas",
            "carnaval",
            "mondas",
            "san isidro",
            "san mateo",
            "programacion",
            "tardeo",
            "entradas",
            "nautic",
            "exhibicion",
            "inaugura",
            "fin de semana"
        )
    }
}
