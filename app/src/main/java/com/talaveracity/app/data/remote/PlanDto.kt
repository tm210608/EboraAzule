package com.talaveracity.app.data.remote

import com.talaveracity.app.data.local.LocalPlanImageResolver
import com.talaveracity.app.domain.model.CoordenadaGeo
import com.talaveracity.app.domain.model.Plan
import com.talaveracity.app.domain.model.PlanCoste
import com.talaveracity.app.domain.model.PlanMomento
import com.talaveracity.app.domain.model.PlanOrigen
import com.talaveracity.app.domain.model.PlanVibra
import com.talaveracity.app.domain.model.WeatherSummary
import com.talaveracity.app.domain.model.ZonaGuia
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.math.roundToInt

/**
 * DTO reutilizable para el catálogo embebido (`evergreen_plans.json`) y la cartelera estática remota.
 */
@Serializable
data class RemotePlanDto(
    @SerialName("id") val id: String,
    @SerialName("title") val title: String,
    @SerialName("summary") val summary: String,
    @SerialName("description") val description: String,
    @SerialName("momento") val momento: String = "CUALQUIER_DIA",
    @SerialName("vibras") val vibras: List<String> = emptyList(),
    @SerialName("coste") val coste: String = "GRATIS",
    @SerialName("priceLabel") val priceLabel: String = "Gratis",
    @SerialName("location") val location: String = "Talavera de la Reina",
    @SerialName("zona") val zona: String = "TALAVERA_CIUDAD",
    @SerialName("durationLabel") val durationLabel: String = "1h 00m",
    @SerialName("scheduleLabel") val scheduleLabel: String = "Cualquier día",
    @SerialName("imageUrl") val imageUrl: String? = null,
    @SerialName("localImageKey") val localImageKey: String? = null,
    @SerialName("latitude") val latitude: Double? = null,
    @SerialName("longitude") val longitude: Double? = null,
    @SerialName("sourceName") val sourceName: String = "Tuverah",
    @SerialName("sourceUrl") val sourceUrl: String? = null,
    @SerialName("isFeatured") val isFeatured: Boolean = false,
    @SerialName("publishedOrEventTimestamp") val publishedOrEventTimestamp: Long = 0L,
    @SerialName("isOutdoor") val isOutdoor: Boolean = true,
    @SerialName("linkedPoiId") val linkedPoiId: String? = null,
    @SerialName("highlights") val highlights: List<String> = emptyList(),
    @SerialName("practicalTip") val practicalTip: String = ""
) {
    fun toDomain(origen: PlanOrigen): Plan {
        val parsedMomento = runCatching { PlanMomento.valueOf(momento) }
            .getOrDefault(PlanMomento.CUALQUIER_DIA)
        val parsedVibras = vibras
            .mapNotNull { value -> runCatching { PlanVibra.valueOf(value) }.getOrNull() }
            .toSet()
        val parsedCoste = runCatching { PlanCoste.valueOf(coste) }
            .getOrDefault(PlanCoste.GRATIS)
        val parsedZona = runCatching { ZonaGuia.valueOf(zona) }
            .getOrDefault(ZonaGuia.TALAVERA_CIUDAD)
        val coords = if (latitude != null && longitude != null) {
            CoordenadaGeo(latitude, longitude)
        } else {
            null
        }
        val normalizedId = when (origen) {
            PlanOrigen.CURADO_REMOTO -> if (id.startsWith("remote_")) id else "remote_$id"
            PlanOrigen.EVERGREEN -> if (id.startsWith("evergreen_")) id else "evergreen_$id"
            PlanOrigen.RSS_OCIO -> if (id.startsWith("rss_")) id else "rss_$id"
            PlanOrigen.POI_COMARCA -> if (id.startsWith("poi_")) id else "poi_$id"
        }

        return Plan(
            id = normalizedId,
            title = title.trim(),
            summary = summary.trim(),
            description = description.trim(),
            momento = parsedMomento,
            vibras = parsedVibras,
            coste = parsedCoste,
            priceLabel = priceLabel,
            location = location,
            zona = parsedZona,
            durationLabel = durationLabel,
            scheduleLabel = scheduleLabel,
            imageUrl = imageUrl?.takeIf { it.isNotBlank() },
            localImageRes = LocalPlanImageResolver.resolve(localImageKey, linkedPoiId),
            localImageKey = localImageKey?.takeIf { it.isNotBlank() },
            coordinates = coords,
            sourceName = sourceName,
            sourceUrl = sourceUrl?.takeIf { it.isNotBlank() },
            origen = origen,
            linkedPoiId = linkedPoiId?.takeIf { it.isNotBlank() },
            isFeatured = isFeatured,
            publishedOrEventTimestamp = publishedOrEventTimestamp,
            highlights = highlights.filter { it.isNotBlank() },
            practicalTip = practicalTip,
            isOutdoor = isOutdoor
        )
    }
}

@Serializable
data class OpenMeteoResponseDto(
    @SerialName("current") val current: OpenMeteoCurrentDto? = null
)

@Serializable
data class OpenMeteoCurrentDto(
    @SerialName("temperature_2m") val temperature2m: Double? = null,
    @SerialName("weather_code") val weatherCode: Int? = null
)

fun OpenMeteoResponseDto.toWeatherSummary(fetchedAtMillis: Long): WeatherSummary? {
    val currentBlock = current ?: return null
    val rawTemp = currentBlock.temperature2m ?: return null
    val code = currentBlock.weatherCode ?: 0
    val tempCelsius = rawTemp.roundToInt()

    val conditionLabel = when (code) {
        0 -> "Despejado"
        1, 2 -> "Poco nuboso"
        3 -> "Nuboso"
        45, 48 -> "Niebla"
        in 51..57 -> "Llovizna"
        in 61..67, in 80..82 -> "Lluvia"
        in 71..77, in 85..86 -> "Nieve"
        in 95..99 -> "Tormenta"
        else -> "Variable"
    }

    val isClearOrCloudy = code in 0..3
    val isOutdoorFriendly = isClearOrCloudy && tempCelsius in 6..37
    val hint = when {
        !isClearOrCloudy -> "Mejor museo, teatro o tapeo bajo techo"
        tempCelsius > 37 -> "Demasiado calor: tira de sombra, cine o tardeo nocturno"
        tempCelsius < 6 -> "Hace fresco: abriga bien o elige plan de interior"
        else -> "Buen tiempo para pasear por el Tajo o subir a la sierra"
    }

    return WeatherSummary(
        temperatureCelsius = tempCelsius,
        conditionLabel = conditionLabel,
        isOutdoorFriendly = isOutdoorFriendly,
        recommendationHint = hint,
        fetchedAtMillis = fetchedAtMillis
    )
}
