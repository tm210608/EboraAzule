package com.talaveracity.app.data.repository

import app.cash.turbine.test
import com.talaveracity.app.data.local.EvergreenPlansDataSource
import com.talaveracity.app.data.local.PlanDao
import com.talaveracity.app.data.local.toCachedEntity
import com.talaveracity.app.data.remote.RemotePlanDto
import com.talaveracity.app.data.remote.StaticPlansApiService
import com.talaveracity.app.data.remote.StaticPlansConfig
import com.talaveracity.app.domain.model.CulturalEvent
import com.talaveracity.app.domain.model.Plan
import com.talaveracity.app.domain.model.PlanCoste
import com.talaveracity.app.domain.model.PlanMomento
import com.talaveracity.app.domain.model.PlanOrigen
import com.talaveracity.app.domain.model.PlanVibra
import com.talaveracity.app.domain.model.ZonaGuia
import com.talaveracity.app.domain.repository.CulturalRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.IOException

class PlanRepositoryImplTest {

    private val planDao: PlanDao = mockk(relaxed = true)
    private val culturalRepository: CulturalRepository = mockk()
    private val staticPlansApiService: StaticPlansApiService = mockk()
    private val evergreenPlansDataSource: EvergreenPlansDataSource = mockk()

    private val evergreenSample = listOf(
        Plan(
            id = "evergreen_tapeo_centro",
            title = "Tapeo por Plaza del Pan",
            summary = "Ronda por el centro",
            description = "Planazo de tardeo.",
            momento = PlanMomento.HOY,
            vibras = setOf(PlanVibra.TAPEO_GASTRO, PlanVibra.CON_COLEGAS),
            coste = PlanCoste.LOW_COST,
            priceLabel = "10 €",
            location = "Talavera de la Reina",
            zona = ZonaGuia.TALAVERA_CIUDAD,
            durationLabel = "2h",
            scheduleLabel = "Hoy · 20:00",
            sourceName = "Tuverah",
            origen = PlanOrigen.EVERGREEN
        )
    )

    @Test
    fun `con URL remota vacia no llama a StaticPlansApiService y filtra solo ocio accionable del RSS`() = runTest {
        val cachedFlow = MutableStateFlow(emptyList<com.talaveracity.app.data.local.CachedPlanEntity>())
        every { planDao.observeCachedPlans() } returns cachedFlow
        coEvery { evergreenPlansDataSource.loadEvergreenPlans() } returns evergreenSample
        coEvery { culturalRepository.getOfficialNews() } returns Result.success(
            listOf(
                CulturalEvent(
                    id = "https://example.com/concierto",
                    title = "Concierto gratis en la Muralla",
                    date = "Hoy, 21:00",
                    location = "Talavera",
                    imageUrl = "",
                    description = "Música en directo este fin de semana con entrada libre.",
                    sourceName = "LOVE Talavera",
                    sourceUrl = "https://example.com/concierto",
                    categoryTag = "AGENDA",
                    publishedTimestamp = 1000L
                ),
                CulturalEvent(
                    id = "https://example.com/pleno",
                    title = "El pleno municipal debate los presupuestos",
                    date = "Hoy, 11:00",
                    location = "Talavera",
                    imageUrl = "",
                    description = "Debate político en el Ayuntamiento.",
                    sourceName = "La Voz del Tajo",
                    sourceUrl = "https://example.com/pleno",
                    categoryTag = "CIUDAD",
                    publishedTimestamp = 900L
                )
            )
        )

        val repo = PlanRepositoryImpl(
            planDao = planDao,
            culturalRepository = culturalRepository,
            staticPlansApiService = staticPlansApiService,
            evergreenPlansDataSource = evergreenPlansDataSource,
            staticPlansConfig = StaticPlansConfig(url = "")
        )

        val refreshResult = repo.refreshPlans()
        assertTrue(refreshResult.isSuccess)

        coVerify(exactly = 0) { staticPlansApiService.fetchStaticPlans(any()) }
        coVerify(exactly = 1) {
            planDao.replaceCachedPlansByOrigin(
                PlanOrigen.RSS_OCIO.name,
                match { list ->
                    list.size == 1 && list.first().title.contains("Concierto gratis")
                }
            )
        }
    }

    @Test
    fun `cuando remoto 200 OK y RSS coinciden en URL o titulo normalizado prevalece CURADO_REMOTO`() = runTest {
        val remotePlan = RemotePlanDto(
            id = "festival_primavera",
            title = "Festival de Primavera en Talavera",
            summary = "Cartel curado",
            description = "Conciertos al aire libre.",
            momento = "ESTE_FINDE",
            vibras = listOf("CULTURA_MUSICA", "GRATIS"),
            coste = "GRATIS",
            sourceUrl = "https://example.com/festival-primavera/"
        ).toDomain(PlanOrigen.CURADO_REMOTO)

        val duplicateRss = Plan(
            id = "rss_festival",
            title = "Festival de Primavera en Talavera!",
            summary = "Auto RSS",
            description = "Mismo festival desde RSS.",
            momento = PlanMomento.HOY,
            vibras = setOf(PlanVibra.CULTURA_MUSICA),
            coste = PlanCoste.GRATIS,
            priceLabel = "Gratis",
            location = "Talavera",
            zona = ZonaGuia.TALAVERA_CIUDAD,
            durationLabel = "2h",
            scheduleLabel = "Hoy",
            sourceName = "Cover Talavera",
            sourceUrl = "https://www.example.com/festival-primavera",
            origen = PlanOrigen.RSS_OCIO
        )

        val cachedFlow = MutableStateFlow(
            listOf(
                remotePlan.toCachedEntity(),
                duplicateRss.toCachedEntity()
            )
        )
        every { planDao.observeCachedPlans() } returns cachedFlow
        coEvery { evergreenPlansDataSource.loadEvergreenPlans() } returns evergreenSample

        val repo = PlanRepositoryImpl(
            planDao = planDao,
            culturalRepository = culturalRepository,
            staticPlansApiService = staticPlansApiService,
            evergreenPlansDataSource = evergreenPlansDataSource,
            staticPlansConfig = StaticPlansConfig(url = "https://tuvera.github.io/plans.json")
        )

        repo.observePlans().test {
            val merged = awaitItem()
            val matching = merged.filter { it.title.contains("Festival de Primavera") }
            assertEquals(1, matching.size)
            assertEquals(PlanOrigen.CURADO_REMOTO, matching.first().origen)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `ante fallo remoto 500 o IOException conserva cache Room y catalogo evergreen sin quedar vacio`() = runTest {
        val cachedRemote = RemotePlanDto(
            id = "cached_event",
            title = "Mercado medieval en Oropesa",
            summary = "Cacheado",
            description = "Detalle cacheado.",
            zona = "CAMPANA_OROPESA"
        ).toDomain(PlanOrigen.CURADO_REMOTO).toCachedEntity()

        val cachedFlow = MutableStateFlow(listOf(cachedRemote))
        every { planDao.observeCachedPlans() } returns cachedFlow
        coEvery { evergreenPlansDataSource.loadEvergreenPlans() } returns evergreenSample
        coEvery { staticPlansApiService.fetchStaticPlans(any()) } throws IOException("Timeout")
        coEvery { culturalRepository.getOfficialNews() } returns Result.failure(IOException("Sin red"))

        val repo = PlanRepositoryImpl(
            planDao = planDao,
            culturalRepository = culturalRepository,
            staticPlansApiService = staticPlansApiService,
            evergreenPlansDataSource = evergreenPlansDataSource,
            staticPlansConfig = StaticPlansConfig(url = "https://tuvera.github.io/plans.json")
        )

        val refreshResult = repo.refreshPlans()
        assertTrue(refreshResult.isFailure)
        coVerify(exactly = 0) { planDao.replaceCachedPlansByOrigin(PlanOrigen.CURADO_REMOTO.name, any()) }

        repo.observePlans().test {
            val plans = awaitItem()
            assertTrue(plans.any { it.id == "remote_cached_event" })
            assertTrue(plans.any { it.id == "evergreen_tapeo_centro" })
            assertTrue(plans.any { it.origen == PlanOrigen.POI_COMARCA })
            cancelAndIgnoreRemainingEvents()
        }
    }
}
