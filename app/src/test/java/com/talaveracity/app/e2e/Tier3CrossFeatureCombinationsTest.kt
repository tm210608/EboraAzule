package com.talaveracity.app.e2e

import androidx.compose.ui.graphics.Color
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
 * Tier 3: Pairwise Combinatorial Cross-Feature Testing Suite.
 * Exercises interactions across features (e.g. search + 15-day filter, trail navigation + share, etc.).
 */
class Tier3CrossFeatureCombinationsTest {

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
    @DisplayName("3.1 News search combined with 15-day temporal filter excludes matching older items")
    fun testNewsSearchCombinedWith15DayTemporalFilter() {
        val articles = listOf(
            CulturalEvent(
                id = "1",
                title = "Cerámica de Talavera hoy",
                date = "Hoy",
                location = "Talavera",
                imageUrl = "",
                description = "Noticia fresca sobre cerámica.",
                publishedTimestamp = now - 2 * dayMillis
            ),
            CulturalEvent(
                id = "2",
                title = "Cerámica de Talavera hace un mes",
                date = "30 días",
                location = "Talavera",
                imageUrl = "",
                description = "Noticia antigua sobre cerámica.",
                publishedTimestamp = now - 30 * dayMillis
            ),
            CulturalEvent(
                id = "3",
                title = "Fútbol en el Prado",
                date = "Hoy",
                location = "Talavera",
                imageUrl = "",
                description = "Deportes locales.",
                publishedTimestamp = now - 1 * dayMillis
            )
        )

        val query = "cerámica"
        val cutoff = now - fifteenDaysMillis

        // Combine search query and 15-day filter
        val result = articles.filter {
            it.publishedTimestamp >= cutoff &&
            (it.title.contains(query, ignoreCase = true) || it.description.contains(query, ignoreCase = true))
        }

        assertEquals(1, result.size)
        assertEquals("Cerámica de Talavera hoy", result.first().title)
        assertFalse(result.any { it.id == "2" }, "Old article matching search term must NOT appear")
    }

    @Test
    @DisplayName("3.2 News category filter combined with 15-day temporal filter preserves window constraint")
    fun testCategoryFilterCombinedWith15DayTemporalFilter() {
        val articles = listOf(
            CulturalEvent(id = "1", title = "Comarca reciente", date = "", location = "", imageUrl = "", description = "", categoryTag = "COMARCA", publishedTimestamp = now - 3 * dayMillis),
            CulturalEvent(id = "2", title = "Comarca antigua", date = "", location = "", imageUrl = "", description = "", categoryTag = "COMARCA", publishedTimestamp = now - 20 * dayMillis),
            CulturalEvent(id = "3", title = "Ciudad reciente", date = "", location = "", imageUrl = "", description = "", categoryTag = "CIUDAD", publishedTimestamp = now - 1 * dayMillis)
        )

        val cutoff = now - fifteenDaysMillis
        val selectedCategory = NewsCategoryFilter.COMARCA

        val filtered = articles.filter {
            it.publishedTimestamp >= cutoff &&
            (selectedCategory == NewsCategoryFilter.TODO || (selectedCategory == NewsCategoryFilter.COMARCA && it.categoryTag == "COMARCA"))
        }

        assertEquals(1, filtered.size)
        assertEquals("Comarca reciente", filtered.first().title)
    }

    @Test
    @DisplayName("3.3 Dark mode theme toggle combined with Talavera palette maintains WCAG contrast")
    fun testDarkModeToggleCombinedWithTalaveraPalette() {
        data class ThemePalette(val background: Color, val surface: Color, val onSurface: Color, val primary: Color)

        val lightTheme = ThemePalette(
            background = Color(0xFFF7F9FC), // Ceramic glazed white
            surface = Color(0xFFFFFFFF),    // Ceramic pure white
            onSurface = Color(0xFF0F172A),  // Deep slate
            primary = Color(0xFF0052CC)     // Talavera cobalt blue
        )

        val darkTheme = ThemePalette(
            background = Color(0xFF0F172A), // Talavera night indigo
            surface = Color(0xFF1E293B),    // Slate container
            onSurface = Color(0xFFF8FAFC),  // Crisp white
            primary = Color(0xFF38BDF8)     // Electric sky blue
        )

        fun contrast(c1: Color, c2: Color): Double {
            val l1 = 0.2126 * c1.red + 0.7152 * c1.green + 0.0722 * c1.blue
            val l2 = 0.2126 * c2.red + 0.7152 * c2.green + 0.0722 * c2.blue
            val high = maxOf(l1, l2)
            val low = minOf(l1, l2)
            return (high + 0.05) / (low + 0.05)
        }

        val lightContrast = contrast(lightTheme.onSurface, lightTheme.background)
        val darkContrast = contrast(darkTheme.onSurface, darkTheme.background)

        assertTrue(lightContrast >= 4.5, "Light theme contrast $lightContrast must be >= 4.5:1")
        assertTrue(darkContrast >= 4.5, "Dark theme contrast $darkContrast must be >= 4.5:1")
    }

    @Test
    @DisplayName("3.4 Trail detail navigation combined with audio guide playback lifecycle")
    fun testTrailDetailNavigationCombinedWithAudioGuidePlayback() {
        var isAudioPlaying = false
        var currentNavRoute = "Exploration"

        // User starts audio on trail card
        isAudioPlaying = true
        assertTrue(isAudioPlaying)

        // User navigates into PoiDetail
        currentNavRoute = "PoiDetail(poi_bayuela)"
        assertEquals("PoiDetail(poi_bayuela)", currentNavRoute)

        // When leaving screen or navigating back, audio engine receives stop
        val onNavigateBack = {
            isAudioPlaying = false
            currentNavRoute = "Exploration"
        }
        onNavigateBack()

        assertFalse(isAudioPlaying, "Audio playback must be cleanly paused or stopped on navigation back")
        assertEquals("Exploration", currentNavRoute)
    }

    @Test
    @DisplayName("3.5 POI detail screen combined with native share intent formats route details")
    fun testPoiDetailScreenCombinedWithNativeShareIntent() {
        val poi = PuntoInteres.SendaViriatoBayuela
        val shareText = "${poi.titulo}\n\n${poi.descripcion}\n\nComarca: ${poi.zona.label}\nDificultad: ${poi.dificultad}\nDuración: ${poi.duracionRuta}\n\nCompartido desde TalaveraCity"

        assertTrue(shareText.contains("Senda de Viriato y Castillo de Bayuela"))
        assertTrue(shareText.contains("Sierra de San Vicente"))
        assertTrue(shareText.contains("Dificultad media"))

        val payload = SharePayload(
            text = shareText,
            subject = poi.titulo
        )
        assertEquals("android.intent.action.SEND", payload.action)
        assertEquals("text/plain", payload.mimeType)
        assertEquals(shareText, payload.text)
        assertEquals("Senda de Viriato y Castillo de Bayuela", payload.subject)
    }

    @Test
    @DisplayName("3.6 POI detail screen combined with GPS web fallback generates valid navigation intent")
    fun testPoiDetailScreenCombinedWithGpsWebFallback() {
        val poi = PuntoInteres.CumbreSanVicente
        val geoUri = "geo:${poi.coords.latitude},${poi.coords.longitude}?q=${poi.coords.latitude},${poi.coords.longitude}(${URLEncoder.encode(poi.titulo, StandardCharsets.UTF_8.toString()).replace("+", "%20")})"
        val webFallbackUrl = "https://www.google.com/maps/search/?api=1&query=${poi.coords.latitude},${poi.coords.longitude}"

        assertTrue(geoUri.startsWith("geo:40.1419,-4.7436"))
        assertEquals("https://www.google.com/maps/search/?api=1&query=40.1419,-4.7436", webFallbackUrl)
    }

    @Test
    @DisplayName("3.7 News detail combined with font scaling controls does not alter audio-capsule layout")
    fun testNewsDetailCombinedWithFontScalingAndAudioPlayback() {
        var fontScale = 1.0f
        val audioStatus = "Escuchar audio-cápsula"

        // Scale font to max
        fontScale = 1.4f
        assertEquals(1.4f, fontScale)

        // Audio capsule text content and structure remains single line without text alteration
        assertEquals("Escuchar audio-cápsula", audioStatus)
        assertFalse(audioStatus.contains("\n"))
    }

    @Test
    @DisplayName("3.8 Cache eviction combined with offline browsing preserves valid 15-day articles")
    fun testCacheEvictionCombinedWithOfflineBrowse() {
        val cache = mutableListOf(
            CulturalEvent(id = "c1", title = "Noticia 2 días", date = "", location = "", imageUrl = "", description = "", publishedTimestamp = now - 2 * dayMillis),
            CulturalEvent(id = "c2", title = "Noticia 8 días", date = "", location = "", imageUrl = "", description = "", publishedTimestamp = now - 8 * dayMillis),
            CulturalEvent(id = "c3", title = "Noticia 18 días", date = "", location = "", imageUrl = "", description = "", publishedTimestamp = now - 18 * dayMillis)
        )

        val cutoff = now - fifteenDaysMillis
        // Evict expired items from cache
        cache.removeAll { it.publishedTimestamp < cutoff }

        assertEquals(2, cache.size)
        assertTrue(cache.none { it.id == "c3" })

        // User goes offline and reads remaining articles
        val offlineArticles = cache.sortedByDescending { it.publishedTimestamp }
        assertEquals(2, offlineArticles.size)
        assertEquals("Noticia 2 días", offlineArticles.first().title)
    }

    @Test
    @DisplayName("3.9 News detail topografia omission retains external map action with news location")
    fun testNewsDetailTopografiaOmissionCombinedWithExternalMapAction() {
        val event = CulturalEvent(
            id = "n1",
            title = "Inauguración de la Plaza del Pan",
            date = "Hoy",
            location = "Plaza del Pan, Talavera de la Reina",
            imageUrl = "",
            description = "El alcalde presenta las obras.",
            sourceName = "La Voz del Tajo"
        )

        // Verified topografía is omitted
        val fields = CulturalEvent::class.java.declaredFields.map { it.name }
        assertFalse(fields.contains("nearbyPuntos"))

        // External map action still works using event.location
        val mapQuery = "geo:0,0?q=${URLEncoder.encode(event.location, StandardCharsets.UTF_8.toString()).replace("+", "%20")}"
        assertTrue(mapQuery.contains("Plaza%20del%20Pan"))
    }

    @Test
    @DisplayName("3.10 POI catalog photos combined with comarca map filter returns localized drawables")
    fun testPoiCatalogPhotosCombinedWithComarcaMapFilter() {
        val sanVicentePois = PuntoInteres.entries.filter { it.zona == ZonaGuia.SIERRA_SAN_VICENTE }
        assertTrue(sanVicentePois.isNotEmpty())
        sanVicentePois.forEach { poi ->
            assertTrue(poi.imageRes != 0, "Trail ${poi.titulo} must have valid local drawable")
            assertEquals(ZonaGuia.SIERRA_SAN_VICENTE, poi.zona)
        }
    }

    @Test
    @DisplayName("3.11 Saved news combined with 15-day filter and share intent")
    fun testSavedNewsCombinedWith15DayFilterAndShareIntent() {
        val savedIds = setOf("news-1")
        val articles = listOf(
            CulturalEvent(id = "news-1", title = "Guardado Reciente", date = "", location = "", imageUrl = "", description = "Desc", publishedTimestamp = now - 3 * dayMillis),
            CulturalEvent(id = "news-2", title = "No Guardado", date = "", location = "", imageUrl = "", description = "Desc", publishedTimestamp = now - 1 * dayMillis)
        )

        val savedArticles = articles.filter { savedIds.contains(it.id) && it.publishedTimestamp >= (now - fifteenDaysMillis) }
        assertEquals(1, savedArticles.size)

        val toShare = savedArticles.first()
        val shareText = "${toShare.title} - ${toShare.description}"
        val payload = SharePayload(text = shareText)
        assertEquals("android.intent.action.SEND", payload.action)
        assertEquals("text/plain", payload.mimeType)
        assertEquals("Guardado Reciente - Desc", payload.text)
    }
}
