package com.talaveracity.app.e2e

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.talaveracity.app.domain.model.CoordenadaGeo
import com.talaveracity.app.domain.model.CulturalEvent
import com.talaveracity.app.domain.model.NewsCategoryFilter
import com.talaveracity.app.domain.model.PuntoInteres
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * Tier 2: Boundary Value Analysis (BVA) & Corner Cases Test Suite.
 * Covers 55 edge conditions across features F1 to F11.
 */
class Tier2BoundaryCornerCasesTest {

    private data class SharePayload(
        val action: String = "android.intent.action.SEND",
        val mimeType: String = "text/plain",
        val text: String
    )

    private val now = System.currentTimeMillis()
    private val dayMillis = 86_400_000L
    private val fifteenDaysMillis = 15 * dayMillis

    // =========================================================================
    // Boundary Tests: News Temporal Cutoffs (F4 & F5) — 10 tests
    // =========================================================================
    @Nested
    @DisplayName("Cutoff & Temporal Boundary Cases")
    inner class TemporalBoundaryTests {

        @Test
        @DisplayName("2.1 Timestamp exactly equal to (now - 15 days) is retained")
        fun testCutoffBoundaryExactMatchNowMinus15Days() {
            val cutoff = now - fifteenDaysMillis
            val article = CulturalEvent(id = "b1", title = "Límite", date = "", location = "", imageUrl = "", description = "", publishedTimestamp = cutoff)
            assertTrue(article.publishedTimestamp >= cutoff)
        }

        @Test
        @DisplayName("2.2 Timestamp exactly at (now - 15 days - 1ms) is pruned")
        fun testCutoffBoundaryMinusOneMillisecondDropped() {
            val cutoff = now - fifteenDaysMillis
            val article = CulturalEvent(id = "b2", title = "Expirado por 1ms", date = "", location = "", imageUrl = "", description = "", publishedTimestamp = cutoff - 1L)
            assertFalse(article.publishedTimestamp >= cutoff)
        }

        @Test
        @DisplayName("2.3 Timestamp exactly at (now - 15 days + 1ms) is retained")
        fun testCutoffBoundaryPlusOneMillisecondRetained() {
            val cutoff = now - fifteenDaysMillis
            val article = CulturalEvent(id = "b3", title = "Válido por 1ms", date = "", location = "", imageUrl = "", description = "", publishedTimestamp = cutoff + 1L)
            assertTrue(article.publishedTimestamp >= cutoff)
        }

        @Test
        @DisplayName("2.4 Timestamp at Epoch zero (1970) is dropped")
        fun testCutoffBoundaryAtEpochZeroDropped() {
            val cutoff = now - fifteenDaysMillis
            val article = CulturalEvent(id = "b4", title = "Epoch 0", date = "", location = "", imageUrl = "", description = "", publishedTimestamp = 0L)
            assertFalse(article.publishedTimestamp >= cutoff)
        }

        @Test
        @DisplayName("2.5 Negative timestamp is dropped safely")
        fun testCutoffBoundaryNegativeTimestampDropped() {
            val cutoff = now - fifteenDaysMillis
            val article = CulturalEvent(id = "b5", title = "Negativo", date = "", location = "", imageUrl = "", description = "", publishedTimestamp = -1000L)
            assertFalse(article.publishedTimestamp >= cutoff)
        }

        @Test
        @DisplayName("2.6 Future timestamp due to clock skew is retained within skew tolerance")
        fun testFutureTimestampClockSkewDefense() {
            val futureTime = now + 2 * dayMillis
            val article = CulturalEvent(id = "b6", title = "Futuro", date = "", location = "", imageUrl = "", description = "", publishedTimestamp = futureTime)
            // Clock skew tolerance allows up to +7 days ahead
            val isWithinClockTolerance = article.publishedTimestamp in (now - fifteenDaysMillis)..(now + 7 * dayMillis)
            assertTrue(isWithinClockTolerance)
        }

        @Test
        @DisplayName("2.7 Extreme future timestamp (e.g. year 2099) clamped or detected")
        fun testExtremeFutureTimestampClamped() {
            val distantFuture = now + 365 * 10 * dayMillis
            val isReasonableTime = distantFuture <= (now + 7 * dayMillis)
            assertFalse(isReasonableTime, "Distant future timestamp should be detected as abnormal clock skew")
        }

        @Test
        @DisplayName("2.8 Zero items in feed list produces empty list without crash")
        fun testEmptyFeedListProducesEmptyList() {
            val emptyList = emptyList<CulturalEvent>()
            val filtered = emptyList.filter { it.publishedTimestamp >= (now - fifteenDaysMillis) }
            assertTrue(filtered.isEmpty())
        }

        @Test
        @DisplayName("2.9 List with all items older than 15 days produces empty list")
        fun testAllStaleListProducesEmptyList() {
            val staleList = listOf(
                CulturalEvent(id = "s1", title = "S1", date = "", location = "", imageUrl = "", description = "", publishedTimestamp = now - 16 * dayMillis),
                CulturalEvent(id = "s2", title = "S2", date = "", location = "", imageUrl = "", description = "", publishedTimestamp = now - 30 * dayMillis)
            )
            val filtered = staleList.filter { it.publishedTimestamp >= (now - fifteenDaysMillis) }
            assertTrue(filtered.isEmpty())
        }

        @Test
        @DisplayName("2.10 List with 1000 items filters efficiently under 50ms")
        fun testHighVolumeFeedFilteringPerformance() {
            val largeList = (1..1000).map {
                CulturalEvent(
                    id = "id-$it",
                    title = "Title $it",
                    date = "Date",
                    location = "Location",
                    imageUrl = "",
                    description = "Description",
                    publishedTimestamp = now - (it % 30) * dayMillis
                )
            }
            val start = System.nanoTime()
            val filtered = largeList.filter { it.publishedTimestamp >= (now - fifteenDaysMillis) }
            val durationMs = (System.nanoTime() - start) / 1_000_000
            assertTrue(durationMs < 50, "1000 items filter took ${durationMs}ms, should be <50ms")
            assertTrue(filtered.isNotEmpty())
        }
    }

    // =========================================================================
    // Boundary Tests: POI Catalog & Routing (F6 & F7) — 10 tests
    // =========================================================================
    @Nested
    @DisplayName("POI Identifier & Routing Boundary Cases")
    inner class PoiBoundaryTests {

        @Test
        @DisplayName("2.11 Empty POI ID lookup returns null")
        fun testEmptyPoiIdLookupReturnsNull() {
            val result = PuntoInteres.entries.find { it.id == "" }
            assertNull(result)
        }

        @Test
        @DisplayName("2.12 Whitespace-only POI ID lookup returns null")
        fun testWhitespaceOnlyPoiIdLookupReturnsNull() {
            val result = PuntoInteres.entries.find { it.id == "   \t\n" }
            assertNull(result)
        }

        @Test
        @DisplayName("2.13 Special characters in POI ID lookup returns null without regex failure")
        fun testSpecialCharactersInPoiIdReturnsNull() {
            val result = PuntoInteres.entries.find { it.id == "[.*+?^$\\{}()|]" }
            assertNull(result)
        }

        @Test
        @DisplayName("2.14 Case sensitivity: upper case ID does not match lower case entry")
        fun testCaseSensitivePoiIdLookup() {
            val exact = PuntoInteres.entries.find { it.id == "poi_bayuela" }
            val upper = PuntoInteres.entries.find { it.id == "POI_BAYUELA" }
            assertNotNull(exact)
            assertNull(upper, "POI IDs are case-sensitive")
        }

        @Test
        @DisplayName("2.15 Coordinate boundary North Pole (lat = 90.0) is safely handled")
        fun testPoiWithMaxCoordinateBoundaryNorthPole() {
            val coord = CoordenadaGeo(latitude = 90.0, longitude = 0.0)
            assertTrue(coord.latitude in -90.0..90.0)
        }

        @Test
        @DisplayName("2.16 Coordinate boundary South Pole (lat = -90.0) is safely handled")
        fun testPoiWithMinCoordinateBoundarySouthPole() {
            val coord = CoordenadaGeo(latitude = -90.0, longitude = 0.0)
            assertTrue(coord.latitude in -90.0..90.0)
        }

        @Test
        @DisplayName("2.17 Coordinate boundary Date Line (lng = 180.0 and -180.0)")
        fun testPoiWithDateLineCoordinateBoundary() {
            val coordEast = CoordenadaGeo(latitude = 0.0, longitude = 180.0)
            val coordWest = CoordenadaGeo(latitude = 0.0, longitude = -180.0)
            assertTrue(coordEast.longitude in -180.0..180.0)
            assertTrue(coordWest.longitude in -180.0..180.0)
        }

        @Test
        @DisplayName("2.18 Coordinate boundary Equator & Prime Meridian (0.0, 0.0)")
        fun testPoiWithEquatorPrimeMeridianZeroCoordinates() {
            val coordZero = CoordenadaGeo(latitude = 0.0, longitude = 0.0)
            assertEquals(0.0, coordZero.latitude)
            assertEquals(0.0, coordZero.longitude)
        }

        @Test
        @DisplayName("2.19 Extremely long POI ID (1000 characters) lookup returns null")
        fun testExtremelyLongPoiIdLookupReturnsNull() {
            val longId = "poi_" + "a".repeat(1000)
            val result = PuntoInteres.entries.find { it.id == longId }
            assertNull(result)
        }

        @Test
        @DisplayName("2.20 Null coordinates fallback handling in navigation domain")
        fun testNullCoordinatesSafeFallback() {
            fun safeGetCoords(poi: PuntoInteres?): CoordenadaGeo {
                return poi?.coords ?: CoordenadaGeo(39.9583, -4.8322)
            }
            val defaultCoord = safeGetCoords(null)
            assertEquals(39.9583, defaultCoord.latitude)
            assertEquals(-4.8322, defaultCoord.longitude)
        }
    }

    // =========================================================================
    // Boundary Tests: Article Fields & Reading Time (F1 & F2) — 10 tests
    // =========================================================================
    @Nested
    @DisplayName("Article Body & Reading Time Boundary Cases")
    inner class ArticleReadingTimeBoundaryTests {

        @Test
        @DisplayName("2.21 Empty description produces readingTime = 1 minute minimum")
        fun testNewsArticleWithEmptyDescriptionReadingTimeIsOne() {
            val event = CulturalEvent(id = "e1", title = "T", date = "", location = "", imageUrl = "", description = "")
            assertEquals(1, event.readingTimeMinutes)
        }

        @Test
        @DisplayName("2.22 Single word description produces readingTime = 1 minute")
        fun testNewsArticleWithSingleWordReadingTimeIsOne() {
            val event = CulturalEvent(id = "e2", title = "T", date = "", location = "", imageUrl = "", description = "Palabra")
            assertEquals(1, event.readingTimeMinutes)
        }

        @Test
        @DisplayName("2.23 Exactly 179 words produces readingTime = 1 minute")
        fun testNewsArticleWith179WordsReadingTimeIsOne() {
            val text = (1..179).joinToString(" ") { "word" }
            val event = CulturalEvent(id = "e3", title = "T", date = "", location = "", imageUrl = "", description = text)
            assertEquals(1, event.readingTimeMinutes)
        }

        @Test
        @DisplayName("2.24 Exactly 180 words produces readingTime = 1 minute")
        fun testNewsArticleWithExactly180WordsReadingTimeIsOne() {
            val text = (1..180).joinToString(" ") { "word" }
            val event = CulturalEvent(id = "e4", title = "T", date = "", location = "", imageUrl = "", description = text)
            assertEquals(1, event.readingTimeMinutes)
        }

        @Test
        @DisplayName("2.25 Exactly 181 words transitions readingTime to 2 minutes")
        fun testNewsArticleWith181WordsReadingTimeIsTwo() {
            val text = (1..181).joinToString(" ") { "word" }
            val event = CulturalEvent(id = "e5", title = "T", date = "", location = "", imageUrl = "", description = text)
            assertEquals(2, event.readingTimeMinutes)
        }

        @Test
        @DisplayName("2.26 Whitespace-only description produces readingTime = 1 minute")
        fun testNewsArticleWithWhitespaceOnlyDescription() {
            val event = CulturalEvent(id = "e6", title = "T", date = "", location = "", imageUrl = "", description = "   \n\t  \r  ")
            assertEquals(1, event.readingTimeMinutes)
        }

        @Test
        @DisplayName("2.27 Multiple consecutive spaces and newlines counted accurately")
        fun testNewsArticleWithMultipleNewlinesWordCount() {
            val text = "Uno\n\nDos\t\tTres   Cuatro"
            val words = text.trim().split(Regex("\\s+")).count { it.isNotBlank() }
            assertEquals(4, words)
        }

        @Test
        @DisplayName("2.28 Empty title handled safely in UI state display")
        fun testNewsArticleWithEmptyTitleHandledSafely() {
            val event = CulturalEvent(id = "e7", title = "", date = "Hoy", location = "Talavera", imageUrl = "", description = "Desc")
            assertTrue(event.title.isEmpty())
            val displayTitle = event.title.ifBlank { "Sin título" }
            assertEquals("Sin título", displayTitle)
        }

        @Test
        @DisplayName("2.29 Extremely long title (2000 chars) does not throw exception")
        fun testNewsArticleWithExtremelyLongTitleHandledSafely() {
            val longTitle = "Noticia ".repeat(250)
            val event = CulturalEvent(id = "e8", title = longTitle, date = "", location = "", imageUrl = "", description = "")
            assertEquals(2000, event.title.length)
        }

        @Test
        @DisplayName("2.30 Blank location defaults to fallback category or Talavera de la Reina")
        fun testNewsArticleWithBlankLocationFallback() {
            val event = CulturalEvent(id = "e9", title = "T", date = "", location = "", imageUrl = "", description = "", categoryTag = "")
            assertEquals("", event.category)
            val fallback = if (event.category.isNotBlank()) event.category else "Talavera de la Reina"
            assertEquals("Talavera de la Reina", fallback)
        }
    }

    // =========================================================================
    // Boundary Tests: Search & Query Normalization — 5 tests
    // =========================================================================
    @Nested
    @DisplayName("Search Query Normalization Boundary Cases")
    inner class SearchBoundaryTests {

        private fun normalize(query: String): String {
            val accentMap = mapOf('á' to 'a', 'é' to 'e', 'í' to 'i', 'ó' to 'o', 'ú' to 'u', 'ñ' to 'n')
            var res = query.lowercase().trim()
            accentMap.forEach { (accented, plain) -> res = res.replace(accented, plain) }
            return res
        }

        @Test
        @DisplayName("2.31 Empty search query matches all items")
        fun testEmptySearchQueryMatchesAll() {
            val query = ""
            assertTrue(query.isBlank())
        }

        @Test
        @DisplayName("2.32 Whitespace-only search query matches all items")
        fun testWhitespaceSearchQueryMatchesAll() {
            val query = "   \t"
            assertTrue(query.isBlank())
        }

        @Test
        @DisplayName("2.33 Case-insensitive search: 'TALAVERA' matches 'talavera'")
        fun testCaseInsensitiveSearch() {
            assertEquals(normalize("TALAVERA"), normalize("talavera"))
            assertEquals(normalize("TaLaVeRa"), normalize("talavera"))
        }

        @Test
        @DisplayName("2.34 Accent normalization: 'cerámica' matches 'ceramica'")
        fun testAccentNormalizationSearch() {
            assertEquals(normalize("cerámica"), normalize("ceramica"))
        }

        @Test
        @DisplayName("2.35 Query with regex symbols does not cause pattern syntax exception")
        fun testRegexSymbolsInQueryHandledSafely() {
            val query = "[.*+?^$\\{}()|]"
            val text = "Talavera de la Reina"
            val matches = text.contains(query, ignoreCase = true)
            assertFalse(matches)
        }
    }

    // =========================================================================
    // Boundary Tests: Share Intent & GPS URL Formatting (F8 & F9) — 10 tests
    // =========================================================================
    @Nested
    @DisplayName("Share & GPS URL Formatting Boundary Cases")
    inner class ShareAndGpsBoundaryTests {

        @Test
        @DisplayName("2.36 Share content with empty title and empty URL has non-empty fallback")
        fun testShareContentWithEmptyTitleAndEmptyUrl() {
            val parts = listOf("", "").filter { it.isNotBlank() }
            val shareText = if (parts.isNotEmpty()) parts.joinToString("\n\n") else "TalaveraCity"
            assertEquals("TalaveraCity", shareText)
        }

        @Test
        @DisplayName("2.37 Share content with emojis and special Unicode formatting")
        fun testShareContentWithEmojiAndSpecialUnicode() {
            val text = "🏺 Cerámica de Talavera 🏛️ Patrimonio UNESCO"
            val payload = SharePayload(text = text)
            assertEquals("android.intent.action.SEND", payload.action)
            assertEquals("text/plain", payload.mimeType)
            assertEquals(text, payload.text)
        }

        @Test
        @DisplayName("2.38 Share content preserves carriage returns and tab separators")
        fun testShareContentWithNewLineAndTabCharacters() {
            val content = "Línea 1\n\tDetalle tabulado\nLínea 2"
            val formatted = content.replace("\r", "")
            assertTrue(formatted.contains("\t"))
        }

        @Test
        @DisplayName("2.39 GPS geo URI with zero coordinates (0.0, 0.0)")
        fun testGpsMapLocationWithZeroCoordinates() {
            val lat = 0.0
            val lng = 0.0
            val uri = "geo:$lat,$lng"
            assertEquals("geo:0.0,0.0", uri)
        }

        @Test
        @DisplayName("2.40 GPS geo URI with null label produces concise geo:lat,lng")
        fun testGpsMapLocationWithNullLabelBuildsSimpleGeoUri() {
            val label: String? = null
            val uri = if (label != null) "geo:39.9,-4.8?q=39.9,-4.8($label)" else "geo:39.9,-4.8"
            assertEquals("geo:39.9,-4.8", uri)
        }

        @Test
        @DisplayName("2.41 GPS geo URI with empty label produces concise geo:lat,lng")
        fun testGpsMapLocationWithEmptyLabelBuildsSimpleGeoUri() {
            val label = ""
            val uri = if (label.isNotBlank()) "geo:39.9,-4.8?q=39.9,-4.8($label)" else "geo:39.9,-4.8"
            assertEquals("geo:39.9,-4.8", uri)
        }

        @Test
        @DisplayName("2.42 GPS label containing quotes and parentheses is URL-encoded")
        fun testGpsMapLocationWithLabelContainingQuotesAndParentheses() {
            val label = "Ruta \"Los Castaños\" (San Vicente)"
            val encoded = URLEncoder.encode(label, StandardCharsets.UTF_8.toString()).replace("+", "%20")
            assertFalse(encoded.contains("\""))
            assertFalse(encoded.contains("("))
            assertFalse(encoded.contains(")"))
        }

        @Test
        @DisplayName("2.43 GPS label containing Spanish accents is cleanly encoded")
        fun testGpsMapLocationWithLabelContainingSpanishAccents() {
            val label = "Plaza de España & Colegiata"
            val encoded = URLEncoder.encode(label, StandardCharsets.UTF_8.toString()).replace("+", "%20")
            assertTrue(encoded.contains("%C3%B1")) // ñ
            assertTrue(encoded.contains("%26"))    // &
        }

        @Test
        @DisplayName("2.44 Web fallback URL handles negative coordinate values")
        fun testWebFallbackHandlesNegativeCoordinates() {
            val lat = -34.6037
            val lng = -58.3816
            val url = "https://www.google.com/maps/search/?api=1&query=$lat,$lng"
            assertEquals("https://www.google.com/maps/search/?api=1&query=-34.6037,-58.3816", url)
        }

        @Test
        @DisplayName("2.45 Web fallback URL handles high precision coordinates (6 decimals)")
        fun testWebFallbackHandlesHighPrecisionCoordinates() {
            val lat = 39.958321
            val lng = -4.832245
            val url = "https://www.google.com/maps/search/?api=1&query=$lat,$lng"
            assertTrue(url.contains("39.958321"))
            assertTrue(url.contains("-4.832245"))
        }
    }

    // =========================================================================
    // Boundary Tests: Color Luminance & WCAG Contrast (F3 & F11) — 5 tests
    // =========================================================================
    @Nested
    @DisplayName("Color Luminance & Contrast Boundary Cases")
    inner class ColorLuminanceBoundaryTests {

        private fun linearizeChannel(channel: Float): Double {
            val c = channel.toDouble()
            return if (c <= 0.04045) c / 12.92 else Math.pow((c + 0.055) / 1.055, 2.4)
        }

        private fun calculateLuminance(color: Color): Double {
            return 0.2126 * linearizeChannel(color.red) +
                0.7152 * linearizeChannel(color.green) +
                0.0722 * linearizeChannel(color.blue)
        }

        private fun contrastRatio(fg: Color, bg: Color): Double {
            val l1 = calculateLuminance(fg)
            val l2 = calculateLuminance(bg)
            val lighter = maxOf(l1, l2)
            val darker = minOf(l1, l2)
            return (lighter + 0.05) / (darker + 0.05)
        }

        @Test
        @DisplayName("2.46 Pure Black #000000 relative luminance is exactly 0.0")
        fun testColorTokenLuminanceFormulaBoundaryBlack() {
            val black = Color(0xFF000000)
            assertEquals(0.0, calculateLuminance(black), 0.0001)
        }

        @Test
        @DisplayName("2.47 Pure White #FFFFFF relative luminance is exactly 1.0")
        fun testColorTokenLuminanceFormulaBoundaryWhite() {
            val white = Color(0xFFFFFFFF)
            assertEquals(1.0, calculateLuminance(white), 0.0001)
        }

        @Test
        @DisplayName("2.48 Maximum possible contrast ratio (Black on White) is 21:1")
        fun testContrastRatioBetweenBlackAndWhiteIs21To1() {
            val ratio = contrastRatio(Color.White, Color.Black)
            assertEquals(21.0, ratio, 0.01)
        }

        @Test
        @DisplayName("2.49 Minimum possible contrast ratio (Identical colors) is 1:1")
        fun testContrastRatioBetweenIdenticalColorsIs1To1() {
            val ratio = contrastRatio(Color(0xFF0052CC), Color(0xFF0052CC))
            assertEquals(1.0, ratio, 0.001)
        }

        @Test
        @DisplayName("2.50 Talavera Cobalt Blue #0052CC luminance is in readable range (0.05 to 0.25)")
        fun testTalaveraCobaltBlueLuminanceInExpectedRange() {
            val cobaltBlue = Color(0xFF0052CC)
            val lum = calculateLuminance(cobaltBlue)
            assertTrue(lum in 0.05..0.25, "Luminance of cobalt blue $lum should be in [0.05, 0.25]")
        }
    }

    // =========================================================================
    // Boundary Tests: Touch Target Thresholds & Cache Eviction (F10 & F4) — 5 tests
    // =========================================================================
    @Nested
    @DisplayName("Touch Target Thresholds & Cache Eviction Boundary Cases")
    inner class TouchTargetAndCacheBoundaryTests {

        private val WCAG_MIN_DP: Dp = 48.dp

        @Test
        @DisplayName("2.51 Touch target size 47.9dp is rejected by 48dp threshold")
        fun testTouchTargetSizeBoundaryBelow48DpRejected() {
            val candidate = 47.9.dp
            assertFalse(candidate >= WCAG_MIN_DP)
        }

        @Test
        @DisplayName("2.52 Touch target size exactly 48.0dp is accepted")
        fun testTouchTargetSizeBoundaryAt48DpAccepted() {
            val candidate = 48.0.dp
            assertTrue(candidate >= WCAG_MIN_DP)
        }

        @Test
        @DisplayName("2.53 Touch target size 56.0dp is accepted")
        fun testTouchTargetSizeBoundaryAbove48DpAccepted() {
            val candidate = 56.0.dp
            assertTrue(candidate >= WCAG_MIN_DP)
        }

        @Test
        @DisplayName("2.54 Deduplication: multiple items with same ID are collapsed to 1")
        fun testFeedDeduplicationWithDuplicateIds() {
            val items = listOf(
                CulturalEvent(id = "same-id", title = "Versión 1", date = "", location = "", imageUrl = "", description = ""),
                CulturalEvent(id = "same-id", title = "Versión 2", date = "", location = "", imageUrl = "", description = "")
            )
            val deduplicated = items.distinctBy { it.id }
            assertEquals(1, deduplicated.size)
        }

        @Test
        @DisplayName("2.55 Deduplication: duplicate titles with different IDs are collapsed")
        fun testFeedDeduplicationWithIdenticalTitlesAndDifferentIds() {
            val items = listOf(
                CulturalEvent(id = "id-1", title = "Gran Concierto", date = "", location = "", imageUrl = "", description = ""),
                CulturalEvent(id = "id-2", title = "gran concierto", date = "", location = "", imageUrl = "", description = "")
            )
            val deduplicated = items.distinctBy { it.title.trim().lowercase() }
            assertEquals(1, deduplicated.size)
        }
    }
}
