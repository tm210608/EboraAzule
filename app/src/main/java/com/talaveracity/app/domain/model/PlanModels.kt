package com.talaveracity.app.domain.model

import androidx.compose.runtime.Immutable
import java.text.Normalizer
import java.util.Locale

/**
 * Franjas temporales para responder rápidamente a "¿Qué hago hoy?".
 */
enum class PlanMomento(val label: String) {
    HOY("Hoy"),
    ESTA_NOCHE("Esta noche"),
    ESTE_FINDE("Este finde"),
    CUALQUIER_DIA("Cualquier día")
}

/**
 * Etiquetas rápidas ("vibras") para filtrar planes según compañía, presupuesto o plan.
 */
enum class PlanVibra(val label: String) {
    GRATIS("Gratis"),
    CON_COLEGAS("Con colegas"),
    AIRE_LIBRE("Aire libre"),
    TAPEO_GASTRO("Tapeo y gastro"),
    CULTURA_MUSICA("Cultura y música"),
    ESCAPADA_COMARCA("Escapada comarca")
}

/**
 * Rango orientativo de coste para mostrar en etiquetas y filtros.
 */
enum class PlanCoste(val label: String) {
    GRATIS("Gratis"),
    LOW_COST("Económico"),
    DE_PAGO("De pago")
}

/**
 * Procedencia del plan dentro de la arquitectura sin servidor propio.
 */
enum class PlanOrigen {
    CURADO_REMOTO,
    EVERGREEN,
    RSS_OCIO,
    POI_COMARCA
}

/**
 * Tipo de experiencia principal en los enclaves y rutas comarcales.
 */
enum class PlanExperienceType(val label: String) {
    PATRIMONIO_HISTORIA("Patrimonio"),
    NATURALEZA_RUTA("Naturaleza y ruta"),
    CULTURA_CERAMICA("Cultura y cerámica"),
    OCIO_AGUA("Agua y aire libre"),
    ARTESANIA_PUEBLOS("Pueblos y artesanía")
}

/**
 * Tramos estimados de duración para filtros de Explorar.
 */
enum class DurationBucket(val label: String) {
    CORTA("< 1h"),
    MEDIA_JORNADA("Media jornada"),
    DIA_COMPLETO("Día completo")
}

/**
 * Preferencia local de tema claro/oscuro/sistema.
 */
enum class ThemeModePreference(val label: String) {
    SYSTEM("Sistema"),
    LIGHT("Claro"),
    DARK("Oscuro")
}

/**
 * Tipo de acción asociada a una utilidad local de Talavera.
 */
enum class UtilityActionType {
    EXTERNAL_URL,
    INTERNAL_FEEDBACK
}

/**
 * Modelo central de dominio para planes de ocio, escapadas y agenda en Tuverah.
 */
@Immutable
data class Plan(
    val id: String,
    val title: String,
    val summary: String,
    val description: String,
    val momento: PlanMomento,
    val vibras: Set<PlanVibra>,
    val coste: PlanCoste,
    val priceLabel: String,
    val location: String,
    val zona: ZonaGuia,
    val durationLabel: String,
    val scheduleLabel: String,
    val imageUrl: String? = null,
    val localImageRes: Int? = null,
    val localImageKey: String? = null,
    val coordinates: CoordenadaGeo? = null,
    val sourceName: String,
    val sourceUrl: String? = null,
    val origen: PlanOrigen,
    val linkedPoiId: String? = null,
    val isFeatured: Boolean = false,
    val publishedOrEventTimestamp: Long = 0L,
    val highlights: List<String> = emptyList(),
    val practicalTip: String = "",
    val isOutdoor: Boolean = true
)

/**
 * Resumen meteorológico ligero para Talavera de la Reina (Open-Meteo, sin API key).
 */
@Immutable
data class WeatherSummary(
    val temperatureCelsius: Int,
    val conditionLabel: String,
    val isOutdoorFriendly: Boolean,
    val recommendationHint: String,
    val fetchedAtMillis: Long
)

/**
 * Acceso práctico local mostrado en la tarjeta "Utilidades Talavera".
 */
@Immutable
data class LocalUtilityItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val actionType: UtilityActionType,
    val target: String
)

/**
 * Recordatorio local programado sobre un plan guardado o de agenda.
 */
@Immutable
data class ScheduledReminder(
    val planId: String,
    val planTitle: String,
    val zoneLabel: String,
    val triggerAtMillis: Long,
    val scheduleLabel: String
)

private val DIACRITICS_REGEX = Regex("\\p{InCombiningDiacriticalMarks}+")
private val NON_ALNUM_REGEX = Regex("[^a-z0-9\\s]")
private val MULTISPACE_REGEX = Regex("\\s+")

/**
 * Normaliza un texto eliminando tildes, signos de puntuación y espacios redundantes
 * para búsquedas y deduplicación determinista.
 */
fun normalizePlanText(input: String): String {
    if (input.isBlank()) return ""
    val decomposed = Normalizer.normalize(input.trim().lowercase(Locale.ROOT), Normalizer.Form.NFD)
    return DIACRITICS_REGEX.replace(decomposed, "")
        .let { NON_ALNUM_REGEX.replace(it, " ") }
        .let { MULTISPACE_REGEX.replace(it, " ") }
        .trim()
}

/**
 * Normaliza una URL para deduplicar entradas provenientes de distintas fuentes.
 */
fun normalizePlanUrl(url: String?): String {
    if (url.isNullOrBlank()) return ""
    return url.trim()
        .lowercase(Locale.ROOT)
        .removePrefix("https://")
        .removePrefix("http://")
        .removePrefix("www.")
        .trimEnd('/')
}

/**
 * Convierte un enclave comarcal [PuntoInteres] en un [Plan] integrado en el catálogo unificado.
 */
fun PuntoInteres.toPlan(): Plan {
    val vibras = buildSet {
        if (costTag == PlanCoste.GRATIS) add(PlanVibra.GRATIS)
        if (zona != ZonaGuia.TALAVERA_CIUDAD && zona != ZonaGuia.TODAS) {
            add(PlanVibra.ESCAPADA_COMARCA)
        }
        when (experienceType) {
            PlanExperienceType.NATURALEZA_RUTA,
            PlanExperienceType.OCIO_AGUA -> {
                add(PlanVibra.AIRE_LIBRE)
                add(PlanVibra.CON_COLEGAS)
            }
            PlanExperienceType.CULTURA_CERAMICA,
            PlanExperienceType.PATRIMONIO_HISTORIA,
            PlanExperienceType.ARTESANIA_PUEBLOS -> {
                add(PlanVibra.CULTURA_MUSICA)
            }
        }
    }

    val isOutdoor = experienceType != PlanExperienceType.CULTURA_CERAMICA || this == PuntoInteres.MuralesCeramicos || this == PuntoInteres.Basilica

    return Plan(
        id = "poi_$id",
        title = titulo,
        summary = "${zona.label} · $dificultad ($duracionRuta)",
        description = descripcion,
        momento = optimalMoment,
        vibras = vibras,
        coste = costTag,
        priceLabel = when (costTag) {
            PlanCoste.GRATIS -> "Gratis"
            PlanCoste.LOW_COST -> "Entrada reducida (2–5 €)"
            PlanCoste.DE_PAGO -> "Con entrada"
        },
        location = if (municipio == "Talavera de la Reina") {
            "Talavera de la Reina"
        } else {
            "$municipio (${zona.label})"
        },
        zona = zona,
        durationLabel = duracionRuta,
        scheduleLabel = "Abierto todo el año · $dificultad",
        imageUrl = null,
        localImageRes = imageRes,
        localImageKey = null,
        coordinates = coords,
        sourceName = "Guía Tuverah",
        sourceUrl = null,
        origen = PlanOrigen.POI_COMARCA,
        linkedPoiId = id,
        isFeatured = false,
        publishedOrEventTimestamp = 0L,
        highlights = highlights,
        practicalTip = practicalTip,
        isOutdoor = isOutdoor
    )
}
