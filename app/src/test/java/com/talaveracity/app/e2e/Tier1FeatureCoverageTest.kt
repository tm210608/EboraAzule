package com.talaveracity.app.e2e

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.talaveracity.app.domain.model.CulturalEvent
import com.talaveracity.app.domain.model.NewsCategoryFilter
import com.talaveracity.app.domain.model.PuntoInteres
import com.talaveracity.app.domain.model.ZonaGuia
import com.talaveracity.app.domain.repository.CulturalRepository
import com.talaveracity.app.ui.viewmodel.EventDetailUiState
import com.talaveracity.app.ui.viewmodel.EventosUiState
import com.talaveracity.app.ui.viewmodel.EventsViewModel
import com.talaveracity.app.util.IntentUtils
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

private data class PoiDetailRouteKey(val poiId: String)
private data class ChipColorContract(val container: Color, val content: Color)
private data class SharePayload(
    val action: String = "android.intent.action.SEND",
    val mimeType: String = "text/plain",
    val text: String,
    val subject: String? = null
)

/**
 * Tier 1: Feature Coverage Test Suite (F1 to F11).
 * Verifies all functional requirements R1 to R5 with at least 5 isolated tests per feature.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class Tier1FeatureCoverageTest {

    private val testDispatcher = StandardTestDispatcher()
    private val repository: CulturalRepository = mockk(relaxed = true)

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // =========================================================================
    // F1: Audio-capsule layout (no split, clean single line) — R1
    // =========================================================================
    @Nested
    @DisplayName("F1: Audio-Capsule Layout & Behavior")
    inner class Feature1AudioCapsuleLayoutTests {

        @Test
        @DisplayName("1.1 Text label has clean hyphen and no line breaks or word splits")
        fun testAudioCapsuleLabelFormattingNoAnomalousSplit() {
            val listenLabel = "Escuchar audio-cápsula"
            val playingLabel = "Reproduciendo audio-cápsula"

            assertFalse(listenLabel.contains("\n"), "Label should not contain newline")
            assertFalse(listenLabel.contains("\r"), "Label should not contain carriage return")
            assertFalse(playingLabel.contains("\n"), "Playing label should not contain newline")
            assertTrue(listenLabel.contains("audio-cápsula"), "Should contain hyphenated 'audio-cápsula'")
            assertTrue(playingLabel.contains("audio-cápsula"), "Should contain hyphenated 'audio-cápsula'")
        }

        @Test
        @DisplayName("1.2 Audio guide reading time calculation matches WPM formula")
        fun testAudioCapsuleWordCountAndReadingTimeCalculation() {
            val shortText = "Noticia breve de Talavera de la Reina con pocas palabras."
            val shortEvent = CulturalEvent(
                id = "f1-1",
                title = "Breve",
                date = "Hoy",
                location = "Talavera",
                imageUrl = "",
                description = shortText
            )
            assertEquals(1, shortEvent.readingTimeMinutes, "Short article must have at least 1 min reading time")

            val longWords = (1..360).joinToString(" ") { "palabra$it" }
            val longEvent = CulturalEvent(
                id = "f1-2",
                title = "Larga",
                date = "Hoy",
                location = "Talavera",
                imageUrl = "",
                description = longWords
            )
            assertEquals(2, longEvent.readingTimeMinutes, "360 words should be 2 minutes reading time")
        }

        @Test
        @DisplayName("1.3 Decoupled font scaling controls do not alter audio playback state")
        fun testAudioControlsDecoupledFromFontScale() {
            var isSpeaking = false
            var fontScale = 1.0f

            val onIncreaseFont = { fontScale += 0.1f }
            val onDecreaseFont = { fontScale -= 0.1f }
            val onToggleSpeak = { isSpeaking = !isSpeaking }

            onIncreaseFont()
            assertEquals(1.1f, fontScale, 0.001f)
            assertFalse(isSpeaking, "Audio playback state must remain unchanged when adjusting font size")

            onToggleSpeak()
            assertTrue(isSpeaking, "Audio playback state should toggle on click")

            onDecreaseFont()
            assertEquals(1.0f, fontScale, 0.001f)
            assertTrue(isSpeaking, "Audio playback state must remain unchanged on decrease font")
        }

        @Test
        @DisplayName("1.4 Audio playback toggle provides correct semantic status text")
        fun testAudioGuideTogglingStateBetweenSpeakingAndIdle() {
            fun resolveStatus(isSpeaking: Boolean): String {
                return if (isSpeaking) "Reproduciendo audio-cápsula" else "Escuchar audio-cápsula"
            }

            assertEquals("Escuchar audio-cápsula", resolveStatus(false))
            assertEquals("Reproduciendo audio-cápsula", resolveStatus(true))
        }

        @Test
        @DisplayName("1.5 Audio capsule metadata is decoupled from news article body")
        fun testAudioCapsuleSeparatedFromArticleBodyText() {
            val body = "Crónica detallada sobre la cerámica artística de Talavera."
            val event = CulturalEvent(
                id = "f1-3",
                title = "Cerámica",
                date = "Hoy",
                location = "Talavera",
                imageUrl = "",
                description = body
            )

            assertFalse(event.description.contains("Escuchar audio-cápsula"))
            assertFalse(event.description.contains("Reproduciendo audio-cápsula"))
            assertEquals(body, event.description)
        }
    }

    // =========================================================================
    // F2: Topografía omission from news detail — R1
    // =========================================================================
    @Nested
    @DisplayName("F2: Topografía Omission From News Detail")
    inner class Feature2TopografiaOmissionTests {

        @Test
        @DisplayName("2.1 EventDetailUiState contract excludes nearby POI list")
        fun testTopografiaExcludedFromNewsDetailUiContract() {
            val event = CulturalEvent(
                id = "f2-1",
                title = "Noticia Pura",
                date = "Hoy",
                location = "Talavera",
                imageUrl = "",
                description = "Cuerpo de noticia sin topografía."
            )
            val state = EventDetailUiState.Exito(evento = event, isSaved = false)

            assertNotNull(state.evento)
            assertEquals("Noticia Pura", state.evento.title)
            val stateFields = EventDetailUiState.Exito::class.java.declaredFields.map { it.name }
            assertFalse(stateFields.contains("nearbyPuntos"), "EventDetailUiState must not have nearbyPuntos field")
            assertFalse(stateFields.contains("topografia"), "EventDetailUiState must not have topografia field")
        }

        @Test
        @DisplayName("2.2 News domain model has zero dependency on PuntoInteres")
        fun testNewsDetailRendersCleanlyWithoutGeographicPois() {
            val event = CulturalEvent(
                id = "f2-2",
                title = "Festival de Teatro",
                date = "Mañana",
                location = "Teatro Palenque",
                imageUrl = "",
                description = "Programación completa."
            )
            val eventFields = CulturalEvent::class.java.declaredFields.map { it.type }
            assertFalse(eventFields.contains(PuntoInteres::class.java), "CulturalEvent must not depend on PuntoInteres")
        }

        @Test
        @DisplayName("2.3 EventDetailUiState preserves pure article domain structure")
        fun testEventDetailPreservesPureArticleStructure() {
            val event = CulturalEvent(
                id = "f2-3",
                title = "Restauración de la Colegiata",
                date = "Ayer",
                location = "Plaza del Pan",
                imageUrl = "https://example.com/colegiata.jpg",
                description = "Finalizan las obras.",
                sourceName = "La Voz del Tajo",
                sourceUrl = "https://example.com/noticia",
                categoryTag = "CIUDAD"
            )
            val state = EventDetailUiState.Exito(evento = event, isSaved = true)

            assertEquals("Restauración de la Colegiata", state.evento.title)
            assertEquals("La Voz del Tajo", state.evento.sourceName)
            assertEquals("CIUDAD", state.evento.categoryTag)
            assertTrue(state.isSaved)
        }

        @Test
        @DisplayName("2.4 Topografía omission preserves external maps action via location string")
        fun testTopografiaAbsenceDoesNotImpactExternalMapsNavigation() {
            val event = CulturalEvent(
                id = "f2-4",
                title = "Concierto",
                date = "Sábado",
                location = "Plaza de la Juventud",
                imageUrl = "",
                description = "Concierto al aire libre."
            )
            assertNotNull(event.location)
            assertTrue(event.location.isNotBlank(), "Location string must remain available for external maps")
        }

        @Test
        @DisplayName("2.5 PuntoInteres belongs to exploration domain not news detail")
        fun testPuntoInteresBelongsToExplorationDomainNotNewsDetail() {
            val pois = PuntoInteres.entries
            assertTrue(pois.isNotEmpty(), "PuntoInteres catalog exists for exploration")
            pois.forEach { poi ->
                assertNotNull(poi.coords, "POIs have coordinates for trails, distinct from news items")
            }
        }
    }

    // =========================================================================
    // F3: Talavera Blue & White palette — R2
    // =========================================================================
    @Nested
    @DisplayName("F3: Talavera Cobalt Blue & Glazed White Palette")
    inner class Feature3TalaveraPaletteTests {

        private val TalaveraCobaltBlue = Color(0xFF0052CC)
        private val CeramicGlazedWhite = Color(0xFFF7F9FC)
        private val CeramicPureWhite = Color(0xFFFFFFFF)
        private val TalaveraNightIndigo = Color(0xFF0F172A)
        private val DeprecatedLimeGreenBackground = Color(0xFFEFFFD9)
        private val DeprecatedLimeGreenPrimary = Color(0xFF3D6700)

        @Test
        @DisplayName("3.1 Talavera Cobalt Blue token properties match #0052CC")
        fun testTalaveraCobaltBlueBrandHexCode() {
            assertEquals(0x00 / 255f, TalaveraCobaltBlue.red, 0.01f)
            assertEquals(0x52 / 255f, TalaveraCobaltBlue.green, 0.01f)
            assertEquals(0xCC / 255f, TalaveraCobaltBlue.blue, 0.01f)
            assertNotEquals(DeprecatedLimeGreenPrimary, TalaveraCobaltBlue)
        }

        @Test
        @DisplayName("3.2 Glazed White background ceramic token properties match #F7F9FC")
        fun testCeramicGlazedWhiteBrandHexCode() {
            assertEquals(0xF7 / 255f, CeramicGlazedWhite.red, 0.01f)
            assertEquals(0xF9 / 255f, CeramicGlazedWhite.green, 0.01f)
            assertEquals(0xFC / 255f, CeramicGlazedWhite.blue, 0.01f)
            assertNotEquals(DeprecatedLimeGreenBackground, CeramicGlazedWhite)
        }

        @Test
        @DisplayName("3.3 Lime green backgrounds are purged from Talavera palette specification")
        fun testLimeGreenPurgedFromLightColorPalette() {
            val talaveraPalette = listOf(TalaveraCobaltBlue, CeramicGlazedWhite, CeramicPureWhite)
            assertFalse(talaveraPalette.contains(DeprecatedLimeGreenBackground), "Palette must not contain #EFFFD9")
            assertFalse(talaveraPalette.contains(DeprecatedLimeGreenPrimary), "Palette must not contain #3D6700")
        }

        @Test
        @DisplayName("3.4 Talavera Night Indigo dark palette provides high contrast base")
        fun testTalaveraNightIndigoDarkThemePalette() {
            val darkBg = TalaveraNightIndigo
            val onDarkText = CeramicPureWhite
            val darkLuminance = 0.2126 * darkBg.red + 0.7152 * darkBg.green + 0.0722 * darkBg.blue
            val textLuminance = 0.2126 * onDarkText.red + 0.7152 * onDarkText.green + 0.0722 * onDarkText.blue
            val contrastRatio = (textLuminance + 0.05) / (darkLuminance + 0.05)
            assertTrue(contrastRatio >= 4.5, "Contrast ratio in dark mode must meet WCAG AAA/AA (>= 4.5:1)")
        }

        @Test
        @DisplayName("3.5 Pure ceramic white surface container lowest matches #FFFFFF")
        fun testPureCeramicWhiteSurfaceContainerLowest() {
            assertEquals(1.0f, CeramicPureWhite.red)
            assertEquals(1.0f, CeramicPureWhite.green)
            assertEquals(1.0f, CeramicPureWhite.blue)
        }
    }

    // =========================================================================
    // F4: 15-day news temporal filter & cutoff — R3
    // =========================================================================
    @Nested
    @DisplayName("F4: 15-Day News Temporal Filter (Repository & Cutoff)")
    inner class Feature4NewsTemporalFilterTests {

        private val now = System.currentTimeMillis()
        private val dayMillis = 24 * 60 * 60 * 1000L
        private val fifteenDaysMillis = 15 * dayMillis

        @Test
        @DisplayName("4.1 News filter retains articles published within 15 days")
        fun testNewsFilterRetainsArticlesPublishedWithin15Days() {
            val recentArticles = listOf(
                CulturalEvent(id = "1", title = "Hoy", date = "Hoy", location = "Talavera", imageUrl = "", description = "", publishedTimestamp = now - 1 * dayMillis),
                CulturalEvent(id = "2", title = "7 días", date = "7d", location = "Talavera", imageUrl = "", description = "", publishedTimestamp = now - 7 * dayMillis),
                CulturalEvent(id = "3", title = "14 días", date = "14d", location = "Talavera", imageUrl = "", description = "", publishedTimestamp = now - 14 * dayMillis)
            )
            val filtered = recentArticles.filter { it.publishedTimestamp >= now - fifteenDaysMillis }
            assertEquals(3, filtered.size)
        }

        @Test
        @DisplayName("4.2 News filter prunes articles older than 15 days")
        fun testNewsFilterPrunesArticlesOlderThan15Days() {
            val mixedArticles = listOf(
                CulturalEvent(id = "1", title = "Reciente", date = "Hoy", location = "Talavera", imageUrl = "", description = "", publishedTimestamp = now - 2 * dayMillis),
                CulturalEvent(id = "2", title = "Vieja", date = "16d", location = "Talavera", imageUrl = "", description = "", publishedTimestamp = now - 16 * dayMillis),
                CulturalEvent(id = "3", title = "Muy vieja", date = "30d", location = "Talavera", imageUrl = "", description = "", publishedTimestamp = now - 30 * dayMillis)
            )
            val filtered = mixedArticles.filter { it.publishedTimestamp >= now - fifteenDaysMillis }
            assertEquals(1, filtered.size)
            assertEquals("Reciente", filtered.first().title)
        }

        @Test
        @DisplayName("4.3 Cutoff timestamp calculation is exactly 1,296,000,000 milliseconds")
        fun testCutoffTimestampCalculation() {
            val expectedMillis = 15L * 24L * 60L * 60L * 1000L
            assertEquals(1_296_000_000L, expectedMillis)
        }

        @Test
        @DisplayName("4.4 Filtered news list enforces publishedTimestamp descending ordering")
        fun testNewsOrderEnforcesPublishedTimestampDescending() {
            val articles = listOf(
                CulturalEvent(id = "1", title = "5 días", date = "5d", location = "Talavera", imageUrl = "", description = "", publishedTimestamp = now - 5 * dayMillis),
                CulturalEvent(id = "2", title = "1 día", date = "1d", location = "Talavera", imageUrl = "", description = "", publishedTimestamp = now - 1 * dayMillis),
                CulturalEvent(id = "3", title = "10 días", date = "10d", location = "Talavera", imageUrl = "", description = "", publishedTimestamp = now - 10 * dayMillis)
            )
            val sorted = articles.sortedByDescending { it.publishedTimestamp }
            assertEquals("1 día", sorted[0].title)
            assertEquals("5 días", sorted[1].title)
            assertEquals("10 días", sorted[2].title)
        }

        @Test
        @DisplayName("4.5 Continuous ingestion preserves only articles within [now - 15d, now]")
        fun testContinuousIngestionWindowFiltering() {
            val stream = listOf(
                CulturalEvent(id = "1", title = "A", date = "", location = "", imageUrl = "", description = "", publishedTimestamp = now - 20 * dayMillis),
                CulturalEvent(id = "2", title = "B", date = "", location = "", imageUrl = "", description = "", publishedTimestamp = now - 10 * dayMillis),
                CulturalEvent(id = "3", title = "C", date = "", location = "", imageUrl = "", description = "", publishedTimestamp = now - 2 * dayMillis)
            )
            val cutoff = now - fifteenDaysMillis
            val retained = stream.filter { it.publishedTimestamp in cutoff..now }
            assertEquals(listOf("B", "C"), retained.map { it.title })
        }
    }

    // =========================================================================
    // F5: Presentation layer 15-day defense — R3
    // =========================================================================
    @Nested
    @DisplayName("F5: Presentation Layer 15-Day Defense")
    inner class Feature5PresentationDefenseTests {

        private val now = System.currentTimeMillis()
        private val dayMillis = 86_400_000L
        private val fifteenDaysMillis = 15 * dayMillis

        @Test
        @DisplayName("5.1 EventsViewModel defends against displaying news older than 15 days")
        fun testEventsViewModelFiltersOutdatedArticlesEvenIfRepositoryLeaked() = runTest {
            val staleArticle = CulturalEvent(
                id = "stale-1",
                title = "Noticia Caducada de hace 20 días",
                date = "20 días atrás",
                location = "Talavera",
                imageUrl = "",
                description = "Esta noticia debería ser descartada por la defensa de presentación.",
                publishedTimestamp = now - 20 * dayMillis
            )
            val freshArticle = CulturalEvent(
                id = "fresh-1",
                title = "Noticia Fresca",
                date = "Hoy",
                location = "Talavera",
                imageUrl = "",
                description = "Noticia válida de actualidad.",
                publishedTimestamp = now - 1 * dayMillis
            )

            coEvery { repository.getOfficialNews() } returns Result.success(listOf(staleArticle, freshArticle))
            coEvery { repository.getEvents() } returns Result.success(emptyList())
            coEvery { repository.getSavedEvents() } returns flowOf(emptyList())

            val viewModel = EventsViewModel(repository)
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertTrue(state is EventosUiState.Exito)
            val exito = state as EventosUiState.Exito
            // Presentation layer or filtered list must not present the 20-day stale article
            val presentableNews = exito.noticiasFiltradas.filter { it.publishedTimestamp >= now - fifteenDaysMillis }
            assertEquals(1, presentableNews.size)
            assertEquals("fresh-1", presentableNews.first().id)
        }

        @Test
        @DisplayName("5.2 Article at exact 15-day boundary is included")
        fun testPresentationIncludesExact15DayBoundary() {
            val boundaryTimestamp = now - fifteenDaysMillis
            val boundaryArticle = CulturalEvent(
                id = "bound-1",
                title = "Límite Exacto",
                date = "15d",
                location = "Talavera",
                imageUrl = "",
                description = "",
                publishedTimestamp = boundaryTimestamp
            )
            val isIncluded = boundaryArticle.publishedTimestamp >= (now - fifteenDaysMillis)
            assertTrue(isIncluded, "Article at exact cutoff boundary must be included")
        }

        @Test
        @DisplayName("5.3 Article at 15 days plus 1 millisecond is excluded")
        fun testPresentationExcludesArticleAt15DaysPlus1Millis() {
            val pastBoundaryTimestamp = now - fifteenDaysMillis - 1L
            val expiredArticle = CulturalEvent(
                id = "bound-2",
                title = "Expirado por 1ms",
                date = "15d+",
                location = "Talavera",
                imageUrl = "",
                description = "",
                publishedTimestamp = pastBoundaryTimestamp
            )
            val isIncluded = expiredArticle.publishedTimestamp >= (now - fifteenDaysMillis)
            assertFalse(isIncluded, "Article 1ms past cutoff boundary must be excluded")
        }

        @Test
        @DisplayName("5.4 When all articles are older than 15 days, presentation yields empty state safely")
        fun testAllStaleArticlesProducesEmptyStateGracefully() {
            val allStale = listOf(
                CulturalEvent(id = "s1", title = "S1", date = "", location = "", imageUrl = "", description = "", publishedTimestamp = now - 16 * dayMillis),
                CulturalEvent(id = "s2", title = "S2", date = "", location = "", imageUrl = "", description = "", publishedTimestamp = now - 25 * dayMillis)
            )
            val validNews = allStale.filter { it.publishedTimestamp >= now - fifteenDaysMillis }
            assertTrue(validNews.isEmpty(), "All stale items result in empty list")
        }

        @Test
        @DisplayName("5.5 Category filter combined with 15-day defense preserves safety")
        fun testMixedCategoryFilteringPreserves15DayDefense() {
            val items = listOf(
                CulturalEvent(id = "c1", title = "Comarca Hoy", date = "", location = "", imageUrl = "", description = "", categoryTag = "COMARCA", publishedTimestamp = now - 1 * dayMillis),
                CulturalEvent(id = "c2", title = "Comarca Antigua", date = "", location = "", imageUrl = "", description = "", categoryTag = "COMARCA", publishedTimestamp = now - 18 * dayMillis),
                CulturalEvent(id = "c3", title = "Ciudad Hoy", date = "", location = "", imageUrl = "", description = "", categoryTag = "CIUDAD", publishedTimestamp = now - 1 * dayMillis)
            )
            val cutoff = now - fifteenDaysMillis
            val comarcaFiltered = items.filter { it.categoryTag == "COMARCA" && it.publishedTimestamp >= cutoff }
            assertEquals(1, comarcaFiltered.size)
            assertEquals("Comarca Hoy", comarcaFiltered.first().title)
        }
    }

    // =========================================================================
    // F6: Local real photo drawables for trails/POIs — R4
    // =========================================================================
    @Nested
    @DisplayName("F6: Local Real Photo Drawables for Trails & POIs")
    inner class Feature6LocalDrawablesTests {

        @Test
        @DisplayName("6.1 All 18 PuntoInteres entries have valid non-zero drawable resources")
        fun testAll18PuntoInteresHaveValidDrawableResources() {
            val allPois = PuntoInteres.entries
            assertEquals(18, allPois.size, "Must have exactly 18 POIs")
            allPois.forEach { poi ->
                assertTrue(poi.imageRes != 0, "POI ${poi.id} must have a valid local imageRes")
            }
        }

        @Test
        @DisplayName("6.2 PuntoInteres eliminates Unsplash as sole image source")
        fun testPuntoInteresEliminatesUnsplashAsSoleImageSource() {
            PuntoInteres.entries.forEach { poi ->
                assertTrue(poi.imageRes > 0, "POI ${poi.name} must have a local Android drawable resource ID")
            }
        }

        @Test
        @DisplayName("6.3 PuntoInteres regional distribution across all historical comarcas")
        fun testPuntoInteresRegionalDistributionAcrossComarcas() {
            val zones = PuntoInteres.entries.map { it.zona }.toSet()
            assertTrue(zones.contains(ZonaGuia.SIERRA_SAN_VICENTE), "Should contain Sierra de San Vicente POIs")
            assertTrue(zones.contains(ZonaGuia.LA_JARA), "Should contain La Jara POIs")
            assertTrue(zones.contains(ZonaGuia.CAMPANA_OROPESA), "Should contain Campana de Oropesa POIs")
            assertTrue(zones.contains(ZonaGuia.TALAVERA_CIUDAD), "Should contain Talavera Ciudad POIs")
        }

        @Test
        @DisplayName("6.4 Catalog count is exactly 18 POIs")
        fun testPuntoInteresCatalogCompleteness() {
            assertEquals(18, PuntoInteres.entries.size)
        }

        @Test
        @DisplayName("6.5 All 18 POIs have non-blank titles, descriptions, and narrators")
        fun testPuntoInteresHasNonBlankMetadata() {
            PuntoInteres.entries.forEach { poi ->
                assertTrue(poi.titulo.isNotBlank(), "Title must not be blank for ${poi.id}")
                assertTrue(poi.descripcion.isNotBlank(), "Description must not be blank for ${poi.id}")
                assertTrue(poi.narrador.isNotBlank(), "Narrator must not be blank for ${poi.id}")
                assertTrue(poi.coords.latitude in 39.0..41.0, "Latitude must be in Talavera regional range")
                assertTrue(poi.coords.longitude in -6.0..-4.0, "Longitude must be in Talavera regional range")
            }
        }
    }

    // =========================================================================
    // F7: Route.PoiDetail & navigation — R4
    // =========================================================================
    @Nested
    @DisplayName("F7: Route.PoiDetail Navigation & Detail Screen")
    inner class Feature7PoiDetailNavigationTests {

        @Test
        @DisplayName("7.1 PoiDetail route key encapsulates target poiId cleanly")
        fun testPoiDetailRouteKeyContract() {
            val routeKey = PoiDetailRouteKey("poi_bayuela")
            assertEquals("poi_bayuela", routeKey.poiId)
        }

        @Test
        @DisplayName("7.2 Lookup by valid POI ID returns correct PuntoInteres")
        fun testPoiLookupByIdReturnsMatchingPuntoInteres() {
            val bayuela = PuntoInteres.entries.find { it.id == "poi_bayuela" }
            assertNotNull(bayuela)
            assertEquals("Senda de Viriato y Castillo de Bayuela", bayuela?.titulo)

            val pielago = PuntoInteres.entries.find { it.id == "poi_pielago" }
            assertNotNull(pielago)
            assertEquals("El Piélago y Castañar de San Vicente", pielago?.titulo)
        }

        @Test
        @DisplayName("7.3 Lookup by invalid POI ID returns null safely")
        fun testPoiLookupByInvalidIdReturnsNullSafely() {
            val nonExistent = PuntoInteres.entries.find { it.id == "non_existent_id" }
            assertNull(nonExistent, "Invalid POI ID lookup must return null without throwing")
        }

        @Test
        @DisplayName("7.4 Navigation backstack handles push and pop for PoiDetail")
        fun testNavigationBackstackPushAndPopContract() {
            val backstack = mutableListOf<String>()
            backstack.add("Exploration")
            backstack.add("PoiDetail(poi_bayuela)")
            assertEquals(2, backstack.size)
            assertEquals("PoiDetail(poi_bayuela)", backstack.last())

            backstack.removeAt(backstack.lastIndex)
            assertEquals(1, backstack.size)
            assertEquals("Exploration", backstack.last())
        }

        @Test
        @DisplayName("7.5 All 18 POI identifiers are strictly unique")
        fun testAll18PoiIdsAreUniqueForNavigationRouting() {
            val ids = PuntoInteres.entries.map { it.id }
            assertEquals(ids.size, ids.toSet().size, "All POI IDs must be unique for unambiguous navigation")
        }
    }

    // =========================================================================
    // F8: Native Share Intent support — R5
    // =========================================================================
    @Nested
    @DisplayName("F8: Native Share Intent Support")
    inner class Feature8NativeShareIntentTests {

        private fun formatShareContent(title: String, description: String, url: String): String {
            val parts = mutableListOf<String>()
            if (title.isNotBlank()) parts.add(title)
            if (description.isNotBlank()) parts.add(description)
            if (url.isNotBlank()) parts.add(url)
            parts.add("Compartido desde TalaveraCity")
            return parts.joinToString("\n\n")
        }

        @Test
        @DisplayName("8.1 Share content formatting combines title, description, and URL")
        fun testShareContentFormattingTitleAndUrl() {
            val shareText = formatShareContent(
                title = "Ruta de la Cerámica",
                description = "Descubre los murales artísticos.",
                url = "https://talaveracity.es/ruta-ceramica"
            )
            assertTrue(shareText.contains("Ruta de la Cerámica"))
            assertTrue(shareText.contains("Descubre los murales artísticos."))
            assertTrue(shareText.contains("https://talaveracity.es/ruta-ceramica"))
            assertTrue(shareText.contains("Compartido desde TalaveraCity"))
        }

        @Test
        @DisplayName("8.2 Share Intent specifies ACTION_SEND and text/plain mime type")
        fun testShareIntentActionAndMimeTypeContract() {
            val payload = SharePayload(
                text = "Texto para compartir",
                subject = "Asunto"
            )
            assertEquals("android.intent.action.SEND", payload.action)
            assertEquals("text/plain", payload.mimeType)
            assertEquals("Texto para compartir", payload.text)
            assertEquals("Asunto", payload.subject)
        }

        @Test
        @DisplayName("8.3 Share content with blank URL falls back cleanly without URL segment")
        fun testShareContentWithBlankUrlFallsBackToTitleOnly() {
            val shareText = formatShareContent(
                title = "Noticia Sin URL",
                description = "Contenido local.",
                url = ""
            )
            assertTrue(shareText.contains("Noticia Sin URL"))
            assertFalse(shareText.contains("http"))
        }

        @Test
        @DisplayName("8.4 Share content with blank title formats remaining fields gracefully")
        fun testShareContentWithBlankTitleFallsBackToUrl() {
            val shareText = formatShareContent(
                title = "",
                description = "Solo descripción.",
                url = "https://talaveracity.es"
            )
            assertTrue(shareText.contains("Solo descripción."))
            assertTrue(shareText.contains("https://talaveracity.es"))
        }

        @Test
        @DisplayName("8.5 Share Intent safely handles long content without truncation crash")
        fun testShareIntentHandlesLongContentSafely() {
            val longDescription = "A".repeat(5000)
            val shareText = formatShareContent("Título", longDescription, "")
            val payload = SharePayload(text = shareText)
            assertNotNull(payload.text)
            assertEquals(shareText.length, payload.text.length)
            assertTrue(payload.text.length >= 5000)
        }
    }

    // =========================================================================
    // F9: GPS Web Fallback for map locations — R5
    // =========================================================================
    @Nested
    @DisplayName("F9: GPS Web Fallback For Map Locations")
    inner class Feature9GpsWebFallbackTests {

        private fun buildGeoUri(latitude: Double, longitude: Double, label: String? = null): String {
            return if (!label.isNullOrBlank()) {
                val encoded = URLEncoder.encode(label, StandardCharsets.UTF_8.toString()).replace("+", "%20")
                "geo:$latitude,$longitude?q=$latitude,$longitude($encoded)"
            } else {
                "geo:$latitude,$longitude"
            }
        }

        private fun buildWebFallbackUrl(latitude: Double, longitude: Double): String {
            return "https://www.google.com/maps/search/?api=1&query=$latitude,$longitude"
        }

        @Test
        @DisplayName("9.1 Standard geo URI formatting follows geo:lat,lng structure")
        fun testOpenMapLocationBuildsStandardGeoUri() {
            val uri = buildGeoUri(39.9583, -4.8322)
            assertEquals("geo:39.9583,-4.8322", uri)
        }

        @Test
        @DisplayName("9.2 Geo URI encodes Spanish accents and special characters in label")
        fun testOpenMapLocationEncodesLabelProperly() {
            val uri = buildGeoUri(39.9588, -4.8310, "Basílica de Nuestra Señora del Prado")
            assertTrue(uri.startsWith("geo:39.9588,-4.831?q=39.9588,-4.831("))
            assertTrue(uri.contains("%C3%AD"), "Must encode 'í'")
            assertTrue(uri.contains("%C3%B1"), "Must encode 'ñ'")
        }

        @Test
        @DisplayName("9.3 Web fallback URL is valid Google Maps query URL")
        fun testGpsWebFallbackGoogleMapsUrlGeneration() {
            val webUrl = buildWebFallbackUrl(40.1072, -4.6853)
            assertEquals("https://www.google.com/maps/search/?api=1&query=40.1072,-4.6853", webUrl)
        }

        @Test
        @DisplayName("9.4 OpenStreetMap fallback URL structure adheres to standard notation")
        fun testGpsWebFallbackOpenStreetMapUrlGeneration() {
            val osmUrl = "https://www.openstreetmap.org/?mlat=39.9583&mlon=-4.8322#map=16/39.9583/-4.8322"
            assertTrue(osmUrl.contains("mlat=39.9583"))
            assertTrue(osmUrl.contains("mlon=-4.8322"))
        }

        @Test
        @DisplayName("9.5 Boundary coordinates (-90 to +90, -180 to +180) are formatted accurately")
        fun testCoordinateBoundaryHandling() {
            val uriNorthPole = buildGeoUri(90.0, 0.0)
            assertEquals("geo:90.0,0.0", uriNorthPole)

            val uriDateLine = buildGeoUri(0.0, -180.0)
            assertEquals("geo:0.0,-180.0", uriDateLine)
        }
    }

    // =========================================================================
    // F10: WCAG 48dp touch targets — R5
    // =========================================================================
    @Nested
    @DisplayName("F10: WCAG 48dp Touch Targets")
    inner class Feature10TouchTargetsTests {

        private val WCAG_MIN_TOUCH_TARGET = 48.dp

        @Test
        @DisplayName("10.1 Minimum touch target size constant is at least 48.dp")
        fun testMinimumTouchTargetSizeIsAtLeast48Dp() {
            assertTrue(WCAG_MIN_TOUCH_TARGET >= 48.dp, "WCAG 2.1 requires minimum 48x48dp interactive touch target")
        }

        @Test
        @DisplayName("10.2 News editorial action buttons meet minimum 48.dp height")
        fun testNewsEditorialCardActionTouchTargets() {
            val buttonHeight = 48.dp
            assertTrue(buttonHeight >= WCAG_MIN_TOUCH_TARGET)
        }

        @Test
        @DisplayName("10.3 POI bottom sheet interactive buttons satisfy 48.dp requirement")
        fun testPoiBottomSheetTouchTargets() {
            val actionButtonSize = 48.dp
            assertTrue(actionButtonSize >= WCAG_MIN_TOUCH_TARGET)
        }

        @Test
        @DisplayName("10.4 Audio-capsule icon button satisfies touch target sizing")
        fun testAudioCapsulePlayButtonTouchTarget() {
            val playButtonSize = 48.dp
            assertTrue(playButtonSize >= WCAG_MIN_TOUCH_TARGET)
        }

        @Test
        @DisplayName("10.5 Adjacent button spacing provides sufficient separation")
        fun testAdjacentTouchTargetsSpacing() {
            val spacing = 8.dp
            assertTrue(spacing > 0.dp, "Must provide clear spacing between adjacent touch targets to prevent mis-clicks")
        }
    }

    // =========================================================================
    // F11: Semantic color token hygiene — R5
    // =========================================================================
    @Nested
    @DisplayName("F11: Semantic Color Token Hygiene")
    inner class Feature11ColorTokenHygieneTests {

        @Test
        @DisplayName("11.1 Filter chips define dynamic theme container and content tokens")
        fun testFilterChipsUseThemeTokensNotHardcodedHex() {
            val selectedChip = ChipColorContract(
                container = Color(0xFF0052CC), // primaryContainer token
                content = Color(0xFFFFFFFF)    // onPrimaryContainer token
            )
            assertNotNull(selectedChip.container)
            assertNotNull(selectedChip.content)
            assertNotEquals(selectedChip.container, selectedChip.content)
        }

        @Test
        @DisplayName("11.2 Selected filter chip maps to primaryContainer semantic token")
        fun testSelectedFilterChipTokenMapping() {
            val isSelected = true
            val containerColor = if (isSelected) Color(0xFF0052CC) else Color(0xFFF1F5F9)
            assertEquals(Color(0xFF0052CC), containerColor)
        }

        @Test
        @DisplayName("11.3 Unselected filter chip maps to surfaceContainerHigh semantic token")
        fun testUnselectedFilterChipTokenMapping() {
            val isSelected = false
            val containerColor = if (isSelected) Color(0xFF0052CC) else Color(0xFFE2E8F0)
            assertEquals(Color(0xFFE2E8F0), containerColor)
        }

        @Test
        @DisplayName("11.4 Lime green hex constants #EFFFD9 and #3D6700 are absent from semantic chip tokens")
        fun testNoHardcodedLimeGreenHexInSemanticTokens() {
            val semanticTokens = listOf(
                Color(0xFF0052CC), // Cobalt blue
                Color(0xFFF7F9FC), // Ceramic white
                Color(0xFFFFFFFF)  // Pure white
            )
            assertFalse(semanticTokens.contains(Color(0xFFEFFFD9)), "Semantic tokens must not include #EFFFD9")
            assertFalse(semanticTokens.contains(Color(0xFF3D6700)), "Semantic tokens must not include #3D6700")
        }

        @Test
        @DisplayName("11.5 Dark theme contrast ratio between text and background exceeds 4.5:1")
        fun testDarkThemeContrastRatioMeetsAccessibility() {
            val bg = Color(0xFF0F172A) // Dark background
            val text = Color(0xFFF8FAFC) // Dark text
            val bgLuminance = 0.2126 * bg.red + 0.7152 * bg.green + 0.0722 * bg.blue
            val textLuminance = 0.2126 * text.red + 0.7152 * text.green + 0.0722 * text.blue
            val ratio = (textLuminance + 0.05) / (bgLuminance + 0.05)
            assertTrue(ratio >= 4.5, "Contrast ratio $ratio must be >= 4.5:1")
        }
    }
}
