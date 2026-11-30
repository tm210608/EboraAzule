package com.talaveracity.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.talaveracity.app.R
import com.talaveracity.app.domain.model.CoordenadaGeo
import com.talaveracity.app.domain.model.Plan
import com.talaveracity.app.domain.model.PlanCoste
import com.talaveracity.app.domain.model.PlanMomento
import com.talaveracity.app.domain.model.PlanOrigen
import com.talaveracity.app.domain.model.PlanVibra
import com.talaveracity.app.domain.model.PuntoInteres
import com.talaveracity.app.domain.model.ScheduledReminder
import com.talaveracity.app.domain.model.ZonaGuia

private const val HIGHLIGHTS_DELIMITER = "\n|||\n"

/**
 * Resuelve claves estables de imagen local (`localImageKey`) a recursos reales en `res/drawable-nodpi/`.
 */
object LocalPlanImageResolver {
    private val keyToResId = mapOf(
        "bg_talavera_tajo_sunset" to R.drawable.bg_talavera_tajo_sunset,
        "comarca_campana_oropesa" to R.drawable.comarca_campana_oropesa,
        "comarca_la_jara" to R.drawable.comarca_la_jara,
        "comarca_sierra_san_vicente" to R.drawable.comarca_sierra_san_vicente,
        "poi_basilica_prado" to R.drawable.poi_basilica_prado,
        "poi_castillo_bayuela" to R.drawable.poi_castillo_bayuela,
        "poi_castillo_oropesa" to R.drawable.poi_castillo_oropesa,
        "poi_cazalegas" to R.drawable.poi_cazalegas,
        "poi_ciudad_vascos" to R.drawable.poi_ciudad_vascos,
        "poi_ciudad_vascos_real" to R.drawable.poi_ciudad_vascos_real,
        "poi_cumbre_san_vicente" to R.drawable.poi_cumbre_san_vicente,
        "poi_dehesa_oropesa" to R.drawable.poi_dehesa_oropesa,
        "poi_garganta_jara" to R.drawable.poi_garganta_jara,
        "poi_lagartera_bordados" to R.drawable.poi_lagartera_bordados,
        "poi_murales_ceramicos" to R.drawable.poi_murales_ceramicos,
        "poi_museo_ruiz_luna" to R.drawable.poi_museo_ruiz_luna,
        "poi_pielago" to R.drawable.poi_pielago,
        "poi_plaza_del_pan" to R.drawable.poi_plaza_del_pan,
        "poi_puente_arzobispo" to R.drawable.poi_puente_arzobispo,
        "poi_puente_hierro" to R.drawable.poi_puente_hierro,
        "poi_torres_albarranas" to R.drawable.poi_torres_albarranas,
        "poi_via_verde_jara" to R.drawable.poi_via_verde_jara
    )

    fun resolve(localImageKey: String?, linkedPoiId: String? = null): Int? {
        if (!localImageKey.isNullOrBlank()) {
            keyToResId[localImageKey.trim()]?.let { return it }
        }
        if (!linkedPoiId.isNullOrBlank()) {
            PuntoInteres.fromId(linkedPoiId)?.let { return it.imageRes }
        }
        return null
    }

    fun isKnownKey(localImageKey: String?): Boolean {
        return !localImageKey.isNullOrBlank() && keyToResId.containsKey(localImageKey.trim())
    }
}

@Entity(tableName = "cached_plans")
data class CachedPlanEntity(
    @PrimaryKey val id: String,
    val title: String,
    val summary: String,
    val description: String,
    val momento: String,
    val vibrasCsv: String,
    val coste: String,
    val priceLabel: String,
    val location: String,
    val zona: String,
    val durationLabel: String,
    val scheduleLabel: String,
    val imageUrl: String? = null,
    val localImageKey: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val sourceName: String,
    val sourceUrl: String? = null,
    val origen: String,
    val linkedPoiId: String? = null,
    val isFeatured: Boolean = false,
    val publishedOrEventTimestamp: Long = 0L,
    val highlightsText: String = "",
    val practicalTip: String = "",
    val isOutdoor: Boolean = true,
    val cachedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_plans")
data class SavedPlanEntity(
    @PrimaryKey val id: String,
    val title: String,
    val summary: String,
    val description: String,
    val momento: String,
    val vibrasCsv: String,
    val coste: String,
    val priceLabel: String,
    val location: String,
    val zona: String,
    val durationLabel: String,
    val scheduleLabel: String,
    val imageUrl: String? = null,
    val localImageKey: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val sourceName: String,
    val sourceUrl: String? = null,
    val origen: String,
    val linkedPoiId: String? = null,
    val isFeatured: Boolean = false,
    val publishedOrEventTimestamp: Long = 0L,
    val highlightsText: String = "",
    val practicalTip: String = "",
    val isOutdoor: Boolean = true,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "scheduled_reminders")
data class ScheduledReminderEntity(
    @PrimaryKey val planId: String,
    val planTitle: String,
    val zoneLabel: String,
    val triggerAtMillis: Long,
    val scheduleLabel: String
)

fun CachedPlanEntity.toDomain(): Plan = mapPlanFieldsToDomain(
    id = id,
    title = title,
    summary = summary,
    description = description,
    momento = momento,
    vibrasCsv = vibrasCsv,
    coste = coste,
    priceLabel = priceLabel,
    location = location,
    zona = zona,
    durationLabel = durationLabel,
    scheduleLabel = scheduleLabel,
    imageUrl = imageUrl,
    localImageKey = localImageKey,
    latitude = latitude,
    longitude = longitude,
    sourceName = sourceName,
    sourceUrl = sourceUrl,
    origen = origen,
    linkedPoiId = linkedPoiId,
    isFeatured = isFeatured,
    publishedOrEventTimestamp = publishedOrEventTimestamp,
    highlightsText = highlightsText,
    practicalTip = practicalTip,
    isOutdoor = isOutdoor
)

fun SavedPlanEntity.toDomain(): Plan = mapPlanFieldsToDomain(
    id = id,
    title = title,
    summary = summary,
    description = description,
    momento = momento,
    vibrasCsv = vibrasCsv,
    coste = coste,
    priceLabel = priceLabel,
    location = location,
    zona = zona,
    durationLabel = durationLabel,
    scheduleLabel = scheduleLabel,
    imageUrl = imageUrl,
    localImageKey = localImageKey,
    latitude = latitude,
    longitude = longitude,
    sourceName = sourceName,
    sourceUrl = sourceUrl,
    origen = origen,
    linkedPoiId = linkedPoiId,
    isFeatured = isFeatured,
    publishedOrEventTimestamp = publishedOrEventTimestamp,
    highlightsText = highlightsText,
    practicalTip = practicalTip,
    isOutdoor = isOutdoor
)

fun Plan.toCachedEntity(cachedAt: Long = System.currentTimeMillis()): CachedPlanEntity = CachedPlanEntity(
    id = id,
    title = title,
    summary = summary,
    description = description,
    momento = momento.name,
    vibrasCsv = vibras.joinToString(",") { it.name },
    coste = coste.name,
    priceLabel = priceLabel,
    location = location,
    zona = zona.name,
    durationLabel = durationLabel,
    scheduleLabel = scheduleLabel,
    imageUrl = imageUrl,
    localImageKey = localImageKey,
    latitude = coordinates?.latitude,
    longitude = coordinates?.longitude,
    sourceName = sourceName,
    sourceUrl = sourceUrl,
    origen = origen.name,
    linkedPoiId = linkedPoiId,
    isFeatured = isFeatured,
    publishedOrEventTimestamp = publishedOrEventTimestamp,
    highlightsText = highlights.joinToString(HIGHLIGHTS_DELIMITER),
    practicalTip = practicalTip,
    isOutdoor = isOutdoor,
    cachedAt = cachedAt
)

fun Plan.toSavedEntity(savedAt: Long = System.currentTimeMillis()): SavedPlanEntity = SavedPlanEntity(
    id = id,
    title = title,
    summary = summary,
    description = description,
    momento = momento.name,
    vibrasCsv = vibras.joinToString(",") { it.name },
    coste = coste.name,
    priceLabel = priceLabel,
    location = location,
    zona = zona.name,
    durationLabel = durationLabel,
    scheduleLabel = scheduleLabel,
    imageUrl = imageUrl,
    localImageKey = localImageKey,
    latitude = coordinates?.latitude,
    longitude = coordinates?.longitude,
    sourceName = sourceName,
    sourceUrl = sourceUrl,
    origen = origen.name,
    linkedPoiId = linkedPoiId,
    isFeatured = isFeatured,
    publishedOrEventTimestamp = publishedOrEventTimestamp,
    highlightsText = highlights.joinToString(HIGHLIGHTS_DELIMITER),
    practicalTip = practicalTip,
    isOutdoor = isOutdoor,
    savedAt = savedAt
)

fun ScheduledReminderEntity.toDomain(): ScheduledReminder = ScheduledReminder(
    planId = planId,
    planTitle = planTitle,
    zoneLabel = zoneLabel,
    triggerAtMillis = triggerAtMillis,
    scheduleLabel = scheduleLabel
)

fun ScheduledReminder.toEntity(): ScheduledReminderEntity = ScheduledReminderEntity(
    planId = planId,
    planTitle = planTitle,
    zoneLabel = zoneLabel,
    triggerAtMillis = triggerAtMillis,
    scheduleLabel = scheduleLabel
)

private fun mapPlanFieldsToDomain(
    id: String,
    title: String,
    summary: String,
    description: String,
    momento: String,
    vibrasCsv: String,
    coste: String,
    priceLabel: String,
    location: String,
    zona: String,
    durationLabel: String,
    scheduleLabel: String,
    imageUrl: String?,
    localImageKey: String?,
    latitude: Double?,
    longitude: Double?,
    sourceName: String,
    sourceUrl: String?,
    origen: String,
    linkedPoiId: String?,
    isFeatured: Boolean,
    publishedOrEventTimestamp: Long,
    highlightsText: String,
    practicalTip: String,
    isOutdoor: Boolean
): Plan {
    val parsedMomento = runCatching { PlanMomento.valueOf(momento) }.getOrDefault(PlanMomento.CUALQUIER_DIA)
    val parsedVibras = vibrasCsv.split(",")
        .mapNotNull { token -> runCatching { PlanVibra.valueOf(token.trim()) }.getOrNull() }
        .toSet()
    val parsedCoste = runCatching { PlanCoste.valueOf(coste) }.getOrDefault(PlanCoste.GRATIS)
    val parsedZona = runCatching { ZonaGuia.valueOf(zona) }.getOrDefault(ZonaGuia.TALAVERA_CIUDAD)
    val parsedOrigen = runCatching { PlanOrigen.valueOf(origen) }.getOrDefault(PlanOrigen.EVERGREEN)
    val coordinates = if (latitude != null && longitude != null) {
        CoordenadaGeo(latitude, longitude)
    } else {
        null
    }
    val highlightsList = if (highlightsText.isBlank()) {
        emptyList()
    } else {
        highlightsText.split(HIGHLIGHTS_DELIMITER).filter { it.isNotBlank() }
    }
    return Plan(
        id = id,
        title = title,
        summary = summary,
        description = description,
        momento = parsedMomento,
        vibras = parsedVibras,
        coste = parsedCoste,
        priceLabel = priceLabel,
        location = location,
        zona = parsedZona,
        durationLabel = durationLabel,
        scheduleLabel = scheduleLabel,
        imageUrl = imageUrl,
        localImageRes = LocalPlanImageResolver.resolve(localImageKey, linkedPoiId),
        localImageKey = localImageKey,
        coordinates = coordinates,
        sourceName = sourceName,
        sourceUrl = sourceUrl,
        origen = parsedOrigen,
        linkedPoiId = linkedPoiId,
        isFeatured = isFeatured,
        publishedOrEventTimestamp = publishedOrEventTimestamp,
        highlights = highlightsList,
        practicalTip = practicalTip,
        isOutdoor = isOutdoor
    )
}
