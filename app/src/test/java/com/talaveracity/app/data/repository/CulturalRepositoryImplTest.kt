package com.talaveracity.app.data.repository

import com.talaveracity.app.data.local.CachedEventEntity
import com.talaveracity.app.data.local.EventDao
import com.talaveracity.app.data.remote.CulturalApiService
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class CulturalRepositoryImplTest {

    private val apiService: CulturalApiService = mockk()
    private val eventDao: EventDao = mockk(relaxed = true)
    private val repository = CulturalRepositoryImpl(apiService, eventDao)

    private val rfcDateFormat = SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss Z", Locale.US)

    @Test
    fun `cuando getOfficialNews descarga feeds remotos, descarta noticias con mas de 15 dias de antiguedad y poda cache`() = runTest {
        val now = System.currentTimeMillis()
        val recentDateStr = rfcDateFormat.format(Date(now - TimeUnit.DAYS.toMillis(2)))
        val oldDateStr = rfcDateFormat.format(Date(now - TimeUnit.DAYS.toMillis(20)))

        val xmlContent = """
            <?xml version="1.0" encoding="UTF-8"?>
            <rss version="2.0">
                <channel>
                    <title>La Voz del Tajo</title>
                    <item>
                        <title>Noticia Reciente</title>
                        <link>https://lavozdeltajo.com/noticia-reciente</link>
                        <description>Detalle reciente.</description>
                        <pubDate>$recentDateStr</pubDate>
                    </item>
                    <item>
                        <title>Noticia Antigua</title>
                        <link>https://lavozdeltajo.com/noticia-antigua</link>
                        <description>Detalle antiguo.</description>
                        <pubDate>$oldDateStr</pubDate>
                    </item>
                </channel>
            </rss>
        """.trimIndent()

        coEvery { apiService.getRssFeed(any()) } answers {
            xmlContent.toResponseBody("application/rss+xml".toMediaTypeOrNull())
        }

        val result = repository.getOfficialNews()

        assertTrue(result.isSuccess)
        val news = result.getOrNull().orEmpty()

        // Solo la noticia reciente debe ser retenida
        assertEquals(1, news.size)
        assertEquals("https://lavozdeltajo.com/noticia-reciente", news.first().id)

        // Se inserta únicamente la noticia reciente en Room y se poda la caché
        coVerify { eventDao.insertCachedEvents(match { entities -> entities.all { it.id == "https://lavozdeltajo.com/noticia-reciente" } }) }
        coVerify { eventDao.deleteOldCachedNews(any()) }
    }

    @Test
    fun `cuando falla la red, getOfficialNews recurre a eventDao getCachedNews con cutoff de 15 dias`() = runTest {
        val now = System.currentTimeMillis()
        coEvery { apiService.getRssFeed(any()) } throws RuntimeException("Error de conexión de red")

        val cachedEntity = CachedEventEntity(
            id = "cached-news-1",
            title = "Noticia en caché local",
            date = "Hoy",
            location = "Talavera",
            imageUrl = "https://example.com/img.jpg",
            description = "Descripción caché.",
            isNews = true,
            publishedTimestamp = now - TimeUnit.DAYS.toMillis(3)
        )
        coEvery { eventDao.getCachedNews(any()) } returns listOf(cachedEntity)

        val result = repository.getOfficialNews()

        assertTrue(result.isSuccess)
        val news = result.getOrNull().orEmpty()
        assertEquals(1, news.size)
        assertEquals("cached-news-1", news.first().id)
        coVerify { eventDao.getCachedNews(match { it > 0L }) }
    }

    @Test
    fun `feeds provinciales y regionales solo retienen noticias relevantes de Talavera o comarca`() = runTest {
        val now = System.currentTimeMillis()
        val recentDateStr = rfcDateFormat.format(Date(now - TimeUnit.HOURS.toMillis(6)))

        val regionalXml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <rss version="2.0">
                <channel>
                    <title>CLM24</title>
                    <item>
                        <title>Festival de teatro en Talavera de la Reina</title>
                        <link>https://www.clm24.es/talavera-teatro</link>
                        <description>Programación cultural de invierno.</description>
                        <pubDate>$recentDateStr</pubDate>
                    </item>
                    <item>
                        <title>Jornadas artesanales en Oropesa</title>
                        <link>https://www.clm24.es/oropesa-artesania</link>
                        <description>Mercado tradicional en la Campana de Oropesa.</description>
                        <pubDate>$recentDateStr</pubDate>
                    </item>
                    <item>
                        <title>Nuevo centro de salud en Albacete</title>
                        <link>https://www.clm24.es/albacete-salud</link>
                        <description>Inversión sanitaria en la provincia de Albacete.</description>
                        <pubDate>$recentDateStr</pubDate>
                    </item>
                </channel>
            </rss>
        """.trimIndent()

        val emptyXml = """<?xml version="1.0" encoding="UTF-8"?><rss version="2.0"><channel></channel></rss>"""

        coEvery { apiService.getRssFeed(any()) } answers {
            val url = firstArg<String>()
            val body = if (url.contains("clm24.es") || url.contains("elespanol.com")) regionalXml else emptyXml
            body.toResponseBody("application/rss+xml".toMediaTypeOrNull())
        }

        val result = repository.getOfficialNews()

        assertTrue(result.isSuccess)
        val news = result.getOrNull().orEmpty()
        assertEquals(2, news.size)
        assertTrue(news.any { it.id == "https://www.clm24.es/talavera-teatro" })
        assertTrue(news.any { it.id == "https://www.clm24.es/oropesa-artesania" })
        assertTrue(news.none { it.id == "https://www.clm24.es/albacete-salud" })
    }
}
