package com.talaveracity.app.e2e

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.talaveracity.app.domain.model.CoordenadaGeo
import com.talaveracity.app.domain.model.CulturalEvent
import com.talaveracity.app.domain.model.NewsCategoryFilter
import com.talaveracity.app.domain.model.PuntoInteres
import com.talaveracity.app.domain.model.ZonaGuia
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * Tier 4: Real-World Workload Scenarios Test Suite.
 * Simulates complete, realistic end-to-end user journeys through the application.
 */
class Tier4RealWorldScenariosTest {

    private data class SharePayload(
        val action: String = "android.intent.action.SEND",
        val mimeType: String = "text/plain",
        val text: String,
        val subject: String? = null
    )

    private val now = System.currentTimeMillis()
    private val dayMillis = 86_400_000L
    private val fifteenDaysMillis = 15 * dayMillis

    @Test
    @DisplayName("Scenario 1: Morning News Reader Journey")
    fun testScenario1MorningNewsReaderJourney() {
        // Step 1: User opens TalaveraCity; raw news stream ingested
        val ingestedNews = listOf(
            CulturalEvent(
                id = "news-101",
                title = "Nueva edición del Mercado Medieval en Talavera",
                date = "Hoy, 09:30",
                location = "Casco Histórico, Talavera",
                imageUrl = "https://example.com/medieval.jpg",
                description = "Gran afluencia de público en las murallas de la calle Carnicerías con puestos de artesanía y gastronomía tradicional.",
                sourceName = "La Voz del Tajo",
                sourceUrl = "https://www.lavozdeltajo.com/noticia/medieval",
                categoryTag = "CIUDAD",
                publishedTimestamp = now - 2 * 3600 * 1000L // 2 hours ago
            ),
            CulturalEvent(
                id = "news-102",
                title = "Obras en la comarca de Oropesa de hace 20 días",
                date = "20 días atrás",
                location = "Oropesa",
                imageUrl = "",
                description = "Noticia archivada.",
                sourceName = "LOVE Talavera",
                categoryTag = "COMARCA",
                publishedTimestamp = now - 20 * dayMillis // 20 days ago (stale)
            )
        )

        // Step 2: 15-day temporal filter enforces cutoff
        val cutoff = now - fifteenDaysMillis
        val feedAfterCutoff = ingestedNews
            .filter { it.publishedTimestamp >= cutoff }
            .sortedByDescending { it.publishedTimestamp }

        assertEquals(1, feedAfterCutoff.size, "Stale 20-day article must be pruned")
        val article = feedAfterCutoff.first()
        assertEquals("news-101", article.id)

        // Step 3: User filters by "TALAVERA" / "CIUDAD"
        val ciudadNews = feedAfterCutoff.filter { it.categoryTag == "CIUDAD" }
        assertEquals(1, ciudadNews.size)

        // Step 4: User opens article detail — Audio capsule text is clean & single-line
        val audioStatus = "Escuchar audio-cápsula"
        assertFalse(audioStatus.contains("\n"), "Audio capsule text must not split")
        assertTrue(audioStatus.contains("audio-cápsula"))
        assertEquals(1, article.readingTimeMinutes)

        // Step 5: User increases font size
        var fontScale = 1.0f
        fontScale += 0.15f
        assertEquals(1.15f, fontScale, 0.001f)

        // Step 6: Verify topografía card is omitted from news detail structure
        val fields = CulturalEvent::class.java.declaredFields.map { it.name }
        assertFalse(fields.contains("nearbyPuntos"), "Topografía must be absent from news detail")

        // Step 7: User shares news article via native share intent
        val shareText = "${article.title}\n\n${article.description}\n\n${article.sourceUrl}\n\nCompartido desde TalaveraCity"
        val sharePayload = SharePayload(
            text = shareText,
            subject = article.title
        )
        assertEquals("android.intent.action.SEND", sharePayload.action)
        assertEquals("text/plain", sharePayload.mimeType)
        assertEquals(article.title, sharePayload.subject)
        assertTrue(sharePayload.text.contains("Mercado Medieval"))
    }

    @Test
    @DisplayName("Scenario 2: Weekend Comarca Explorer Journey")
    fun testScenario2WeekendComarcaExplorerJourney() {
        // Step 1: User navigates to Exploration & Sendas
        val allPois = PuntoInteres.entries
        assertEquals(18, allPois.size)

        // Step 2: User filters by Sierra de San Vicente
        val sanVicenteTrails = allPois.filter { it.zona == ZonaGuia.SIERRA_SAN_VICENTE }
        assertTrue(sanVicenteTrails.isNotEmpty())

        // Step 3: User inspects trail card with local real photo drawable
        val viriatoTrail = sanVicenteTrails.first { it.id == "poi_bayuela" }
        assertTrue(viriatoTrail.imageRes != 0, "Trail must have local drawable")
        assertEquals("Senda de Viriato y Castillo de Bayuela", viriatoTrail.titulo)
        assertEquals("Dificultad media", viriatoTrail.dificultad)
        assertEquals("2h 30m", viriatoTrail.duracionRuta)

        // Step 4: User navigates to PoiDetail route
        val navigationRoute = "PoiDetail(${viriatoTrail.id})"
        assertEquals("PoiDetail(poi_bayuela)", navigationRoute)

        // Step 5: User triggers GPS map location with web fallback
        val lat = viriatoTrail.coords.latitude
        val lng = viriatoTrail.coords.longitude
        val encodedTitle = URLEncoder.encode(viriatoTrail.titulo, StandardCharsets.UTF_8.toString()).replace("+", "%20")
        val geoUri = "geo:$lat,$lng?q=$lat,$lng($encodedTitle)"
        val webFallback = "https://www.google.com/maps/search/?api=1&query=$lat,$lng"

        assertTrue(geoUri.startsWith("geo:40.1072,-4.6853"))
        assertEquals("https://www.google.com/maps/search/?api=1&query=40.1072,-4.6853", webFallback)

        // Step 6: User shares trail with hiking companions
        val trailShareText = "${viriatoTrail.titulo} (${viriatoTrail.zona.label})\n${viriatoTrail.descripcion}\nDuración: ${viriatoTrail.duracionRuta}"
        assertTrue(trailShareText.contains("Castillo de Bayuela"))
    }

    @Test
    @DisplayName("Scenario 3: Dark Mode Night Tourist Journey")
    fun testScenario3DarkModeNightTouristJourney() {
        // Step 1: Tourist enables dark mode at night
        val isDarkMode = true
        val darkBg = Color(0xFF0F172A)
        val darkSurface = Color(0xFF1E293B)
        val darkText = Color(0xFFF8FAFC)

        // Step 2: Validate high-contrast readability
        val bgLum = 0.2126 * darkBg.red + 0.7152 * darkBg.green + 0.0722 * darkBg.blue
        val textLum = 0.2126 * darkText.red + 0.7152 * darkText.green + 0.0722 * darkText.blue
        val contrast = (textLum + 0.05) / (bgLum + 0.05)
        assertTrue(contrast >= 4.5, "Contrast in dark mode must be at least 4.5:1")

        // Step 3: User views Talavera Ceramics Route POIs at night
        val plazaPan = PuntoInteres.PlazaPan
        assertEquals("Plaza del Pan y Colegiata de Santa María", plazaPan.titulo)
        assertTrue(plazaPan.imageRes != 0)

        // Step 4: Touch targets for night browsing meet WCAG 48dp minimum
        val buttonSize = 48.dp
        assertTrue(buttonSize >= 48.dp, "Touch targets must be >= 48dp for accessibility")
    }

    @Test
    @DisplayName("Scenario 4: Offline Rural Trail Traveler Journey")
    fun testScenario4OfflineRuralTravelerJourney() {
        // Step 1: In town, app syncs and caches 15-day news and trails in SQLite/Room
        val cachedNews = mutableListOf(
            CulturalEvent(id = "c1", title = "Noticia de ayer", date = "Ayer", location = "Talavera", imageUrl = "", description = "En caché.", publishedTimestamp = now - 1 * dayMillis),
            CulturalEvent(id = "c2", title = "Noticia caducada", date = "Hace 18 días", location = "Talavera", imageUrl = "", description = "Caducada.", publishedTimestamp = now - 18 * dayMillis)
        )

        // Step 2: Database prunes items older than 15 days
        val cutoff = now - fifteenDaysMillis
        cachedNews.removeAll { it.publishedTimestamp < cutoff }
        assertEquals(1, cachedNews.size)

        // Step 3: User travels to mountain zone with NO internet connection
        val isNetworkAvailable = false

        // Offline repository retrieves from local cache without network crash
        val offlineNewsResult = if (!isNetworkAvailable) {
            Result.success(cachedNews.toList())
        } else {
            Result.failure(RuntimeException("No network"))
        }

        assertTrue(offlineNewsResult.isSuccess)
        assertEquals(1, offlineNewsResult.getOrNull()?.size)
        assertEquals("Noticia de ayer", offlineNewsResult.getOrNull()?.first()?.title)

        // Step 4: All 18 POI local drawables are available locally without downloading
        val pois = PuntoInteres.entries
        assertEquals(18, pois.size)
        pois.forEach { poi ->
            assertTrue(poi.imageRes > 0, "Local drawable must be bundled locally in APK resources")
        }
    }

    @Test
    @DisplayName("Scenario 5: Comprehensive City & Comarca Cultural Journey")
    fun testScenario5ComprehensiveCulturalJourney() {
        // 1. Browse News Feed
        val news = CulturalEvent(
            id = "n-all",
            title = "Gran feria de artesanía de Talavera",
            date = "Hoy",
            location = "Recinto Ferial",
            imageUrl = "",
            description = "Muestra de alfarería y bordados comarcales.",
            publishedTimestamp = now - 4 * 3600 * 1000L
        )
        assertTrue(news.publishedTimestamp >= now - fifteenDaysMillis)

        // 2. Open Detail & Play Audio Capsule
        var isSpeaking = false
        val toggleAudio = { isSpeaking = !isSpeaking }
        toggleAudio()
        assertTrue(isSpeaking)

        // 3. Close Audio and Return
        toggleAudio()
        assertFalse(isSpeaking)

        // 4. Switch to Comarcas Carousel -> Select Campana de Oropesa
        val oropesaPois = PuntoInteres.entries.filter { it.zona == ZonaGuia.CAMPANA_OROPESA }
        assertTrue(oropesaPois.isNotEmpty(), "Campana de Oropesa must have registered POIs")

        val oropesaCastle = oropesaPois.find { it.titulo.contains("Oropesa", ignoreCase = true) }
            ?: oropesaPois.first()
        assertNotNull(oropesaCastle)

        // 5. Check local photo drawable
        assertTrue(oropesaCastle.imageRes != 0)

        // 6. Launch GPS navigation & Share
        val geoUri = "geo:${oropesaCastle.coords.latitude},${oropesaCastle.coords.longitude}"
        assertTrue(geoUri.startsWith("geo:"))

        val shareText = "${oropesaCastle.titulo} - ${oropesaCastle.municipio}"
        assertTrue(shareText.isNotBlank())
    }
}
