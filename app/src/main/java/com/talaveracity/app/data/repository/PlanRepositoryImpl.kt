package com.talaveracity.app.data.repository

import com.talaveracity.app.data.local.EvergreenPlansDataSource
import com.talaveracity.app.data.local.PlanDao
import com.talaveracity.app.data.local.toCachedEntity
import com.talaveracity.app.data.local.toDomain
import com.talaveracity.app.data.local.toEntity
import com.talaveracity.app.data.local.toSavedEntity
import com.talaveracity.app.data.remote.StaticPlansApiService
import com.talaveracity.app.data.remote.StaticPlansConfig
import com.talaveracity.app.data.remote.TalaveraRssParser
import com.talaveracity.app.domain.model.CulturalEvent
import com.talaveracity.app.domain.model.Plan
import com.talaveracity.app.domain.model.PlanCoste
import com.talaveracity.app.domain.model.PlanMomento
import com.talaveracity.app.domain.model.PlanOrigen
import com.talaveracity.app.domain.model.PlanVibra
import com.talaveracity.app.domain.model.PuntoInteres
import com.talaveracity.app.domain.model.ScheduledReminder
import com.talaveracity.app.domain.model.ZonaGuia
import com.talaveracity.app.domain.model.normalizePlanText
import com.talaveracity.app.domain.model.normalizePlanUrl
import com.talaveracity.app.domain.model.toPlan
import com.talaveracity.app.domain.repository.CulturalRepository
import com.talaveracity.app.domain.repository.PlanRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Orquestador Offline-First (SSOT Room) para el catálogo unificado de planes de Tuverah.
 * Combina cartelera remota estática (opcional), eventos de ocio extraídos del RSS local,
 * catálogo curado embebido (`evergreen_plans.json`) y los 18 enclaves de [PuntoInteres].
 */
class PlanRepositoryImpl @Inject constructor(
    private val planDao: PlanDao,
    private val culturalRepository: CulturalRepository,
    private val staticPlansApiService: StaticPlansApiService,
    private val evergreenPlansDataSource: EvergreenPlansDataSource,
    private val staticPlansConfig: StaticPlansConfig
) : PlanRepository {

    private val rssParser = TalaveraRssParser()

    private val evergreenPlansFlow: Flow<List<Plan>> = flow {
        emit(runCatching { evergreenPlansDataSource.loadEvergreenPlans() }.getOrDefault(emptyList()))
    }

    override fun observePlans(): Flow<List<Plan>> {
        val poiPlans = PuntoInteres.entries.map { it.toPlan() }
        return combine(
            planDao.observeCachedPlans(),
            evergreenPlansFlow
        ) { cachedEntities, evergreenPlans ->
            val cachedPlans = cachedEntities.map { it.toDomain() }
            mergeAndDeduplicate(
                remoteCurated = cachedPlans.filter { it.origen == PlanOrigen.CURADO_REMOTO },
                evergreen = evergreenPlans,
                rssLeisure = cachedPlans.filter { it.origen == PlanOrigen.RSS_OCIO },
                poiPlans = poiPlans
            )
        }
    }

    override suspend fun refreshPlans(): Result<Unit> = withContext(Dispatchers.IO) {
        supervisorScope {
            val remoteEnabled = staticPlansConfig.url.isNotBlank()
            val remoteDeferred: Deferred<Result<Unit>>? = if (remoteEnabled) {
                async {
                    try {
                        val remotePlans = staticPlansApiService
                            .fetchStaticPlans(staticPlansConfig.url)
                            .map { it.toDomain(PlanOrigen.CURADO_REMOTO) }
                        planDao.replaceCachedPlansByOrigin(
                            origen = PlanOrigen.CURADO_REMOTO.name,
                            plans = remotePlans.map { it.toCachedEntity() }
                        )
                        Result.success(Unit)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Result.failure(e)
                    }
                }
            } else {
                null
            }

            val rssDeferred = async {
                try {
                    val newsResult = culturalRepository.getOfficialNews()
                    newsResult.fold(
                        onSuccess = { events ->
                            val leisurePlans = events
                                .filter { it.isActionableLeisurePlan() }
                                .map { it.toLeisurePlan(rssParser) }
                            if (leisurePlans.isNotEmpty()) {
                                planDao.replaceCachedPlansByOrigin(
                                    origen = PlanOrigen.RSS_OCIO.name,
                                    plans = leisurePlans.map { it.toCachedEntity() }
                                )
                            }
                            Result.success(Unit)
                        },
                        onFailure = { error ->
                            Result.failure(error)
                        }
                    )
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }

            val remoteResult = remoteDeferred?.await()
            val rssResult = rssDeferred.await()

            val anySucceeded = (remoteResult?.isSuccess == true) || rssResult.isSuccess
            if (anySucceeded) {
                Result.success(Unit)
            } else {
                val firstError = remoteResult?.exceptionOrNull()
                    ?: rssResult.exceptionOrNull()
                    ?: IllegalStateException("No se pudieron actualizar los planes remotos.")
                Result.failure(firstError)
            }
        }
    }

    override suspend fun getPlanById(id: String): Plan? = withContext(Dispatchers.IO) {
        planDao.getSavedPlansOnce().find { it.id == id }?.toDomain()
            ?: planDao.getCachedPlansOnce().find { it.id == id }?.toDomain()
            ?: runCatching { evergreenPlansDataSource.loadEvergreenPlans() }
                .getOrDefault(emptyList())
                .find { it.id == id }
            ?: PuntoInteres.entries.map { it.toPlan() }.find { it.id == id }
    }

    override fun observeSavedPlans(): Flow<List<Plan>> {
        return planDao.observeSavedPlans().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun toggleSavePlan(plan: Plan) {
        withContext(Dispatchers.IO) {
            if (planDao.isPlanSaved(plan.id)) {
                planDao.deleteSavedPlanById(plan.id)
            } else {
                planDao.savePlan(plan.toSavedEntity())
            }
        }
    }

    override suspend fun isPlanSaved(id: String): Boolean = withContext(Dispatchers.IO) {
        planDao.isPlanSaved(id)
    }

    override fun observeScheduledReminders(): Flow<List<ScheduledReminder>> {
        return planDao.observeScheduledReminders().map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun scheduleReminder(reminder: ScheduledReminder) {
        withContext(Dispatchers.IO) {
            planDao.upsertReminder(reminder.toEntity())
        }
    }

    override suspend fun deleteReminder(planId: String) {
        withContext(Dispatchers.IO) {
            planDao.deleteReminderByPlanId(planId)
        }
    }

    internal fun mergeAndDeduplicate(
        remoteCurated: List<Plan>,
        evergreen: List<Plan>,
        rssLeisure: List<Plan>,
        poiPlans: List<Plan>
    ): List<Plan> {
        val ordered = remoteCurated + evergreen + rssLeisure + poiPlans
        val seenIds = mutableSetOf<String>()
        val seenUrls = mutableSetOf<String>()
        val seenTitles = mutableSetOf<String>()
        val result = mutableListOf<Plan>()

        for (plan in ordered) {
            val idNew = seenIds.add(plan.id)
            val normalizedUrl = normalizePlanUrl(plan.sourceUrl)
            val urlNew = normalizedUrl.isBlank() || seenUrls.add(normalizedUrl)
            val normalizedTitle = normalizePlanText(plan.title)
            val titleNew = normalizedTitle.isBlank() || seenTitles.add(normalizedTitle)

            if (idNew && urlNew && titleNew) {
                result.add(plan)
            }
        }
        return result
    }
}

internal fun CulturalEvent.toLeisurePlan(rssParser: TalaveraRssParser): Plan {
    val zona = rssParser.resolveZonaGuia(title, description, location)
    val normalized = normalizePlanText("$title $description")

    val momento = when {
        normalized.contains("esta noche") || normalized.contains("21 00") ||
            normalized.contains("22 00") || normalized.contains("nocturn") -> PlanMomento.ESTA_NOCHE
        normalized.contains("este fin de semana") || normalized.contains("este finde") ||
            normalized.contains("sabado") || normalized.contains("domingo") -> PlanMomento.ESTE_FINDE
        else -> PlanMomento.HOY
    }

    val isFree = normalized.contains("gratis") || normalized.contains("gratuit") ||
        normalized.contains("entrada libre")
    val isPaid = normalized.contains("entradas") || normalized.contains("precio") ||
        normalized.contains("euro") || normalized.contains("taquilla")
    val coste = when {
        isFree -> PlanCoste.GRATIS
        isPaid -> PlanCoste.LOW_COST
        else -> PlanCoste.GRATIS
    }

    val vibras = buildSet {
        if (coste == PlanCoste.GRATIS) add(PlanVibra.GRATIS)
        if (zona != ZonaGuia.TALAVERA_CIUDAD && zona != ZonaGuia.TODAS) {
            add(PlanVibra.ESCAPADA_COMARCA)
        }
        if (categoryTag == "OCIO_GASTRO" || normalized.contains("tapa") ||
            normalized.contains("gastronom") || normalized.contains("tardeo")
        ) {
            add(PlanVibra.TAPEO_GASTRO)
            add(PlanVibra.CON_COLEGAS)
        }
        if (categoryTag == "CULTURA" || categoryTag == "AGENDA" ||
            normalized.contains("concierto") || normalized.contains("teatro") ||
            normalized.contains("exposicion") || normalized.contains("festival")
        ) {
            add(PlanVibra.CULTURA_MUSICA)
        }
        if (normalized.contains("ruta") || normalized.contains("senderismo") ||
            normalized.contains("parque") || normalized.contains("embalse") ||
            normalized.contains("aire libre")
        ) {
            add(PlanVibra.AIRE_LIBRE)
        }
        if (isEmpty()) {
            add(PlanVibra.CON_COLEGAS)
        }
    }

    val isIndoor = normalized.contains("teatro") || normalized.contains("museo") ||
        normalized.contains("auditorio") || normalized.contains("exposicion") ||
        normalized.contains("cine")

    val stableSlug = normalizePlanText(sourceUrl.ifBlank { id.ifBlank { title } })
        .replace(" ", "_")
        .take(48)
        .ifBlank { title.hashCode().toUInt().toString() }

    val summaryText = description.lineSequence().firstOrNull { it.isNotBlank() }
        ?.take(140)
        ?.trim()
        ?: title

    return Plan(
        id = "rss_$stableSlug",
        title = title,
        summary = summaryText,
        description = description,
        momento = momento,
        vibras = vibras,
        coste = coste,
        priceLabel = if (coste == PlanCoste.GRATIS) "Gratis / acceso libre" else "Consultar entrada",
        location = location.ifBlank { zona.label },
        zona = zona,
        durationLabel = "1h 30m",
        scheduleLabel = date.ifBlank { "Esta semana" },
        imageUrl = imageUrl.takeIf { it.isNotBlank() },
        localImageRes = null,
        localImageKey = null,
        coordinates = null,
        sourceName = sourceName,
        sourceUrl = sourceUrl.takeIf { it.isNotBlank() },
        origen = PlanOrigen.RSS_OCIO,
        linkedPoiId = null,
        isFeatured = false,
        publishedOrEventTimestamp = publishedTimestamp,
        highlights = emptyList(),
        practicalTip = "Confirma horario en el enlace oficial de $sourceName antes de salir.",
        isOutdoor = !isIndoor
    )
}
