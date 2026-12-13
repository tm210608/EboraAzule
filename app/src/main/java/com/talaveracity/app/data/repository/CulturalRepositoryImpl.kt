package com.talaveracity.app.data.repository

import com.talaveracity.app.data.local.*
import com.talaveracity.app.data.remote.ArticleContentExtractor
import com.talaveracity.app.data.remote.CulturalApiService
import com.talaveracity.app.data.remote.TalaveraRssParser
import com.talaveracity.app.domain.model.CulturalEvent
import com.talaveracity.app.domain.model.normalizePlanText
import com.talaveracity.app.domain.model.normalizePlanUrl
import com.talaveracity.app.domain.repository.CulturalRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class NewsFeedConfig(
    val url: String,
    val sourceName: String,
    val defaultCategory: String,
    val requireLocalRelevance: Boolean = false
)

const val MAX_NEWS_AGE_DAYS = 15L
const val MAX_NEWS_AGE_MILLIS = 15L * 24 * 60 * 60 * 1000L
private const val MAX_FUTURE_SKEW_MILLIS = 86400000L // 24 horas de tolerancia por desajustes horarios

class CulturalRepositoryImpl @Inject constructor(
    private val apiService: CulturalApiService,
    private val eventDao: EventDao
) : CulturalRepository {

    private val rssParser = TalaveraRssParser()

    private val officialNewsFeeds = listOf(
        // Fuentes directas locales y comarcales (Talavera, Cultura, Deportes y Comarcas)
        NewsFeedConfig(
            url = "https://www.lavozdeltajo.com/rss/seccion/100/",
            sourceName = "La Voz del Tajo",
            defaultCategory = "CIUDAD"
        ),
        NewsFeedConfig(
            url = "https://www.lavozdeltajo.com/rss/seccion/53/",
            sourceName = "La Voz del Tajo",
            defaultCategory = "CIUDAD"
        ),
        NewsFeedConfig(
            url = "https://www.lavozdeltajo.com/rss/seccion/12/",
            sourceName = "La Voz del Tajo",
            defaultCategory = "COMARCA"
        ),
        NewsFeedConfig(
            url = "https://www.lavozdeltajo.com/rss/seccion/101/",
            sourceName = "La Voz del Tajo",
            defaultCategory = "CULTURA"
        ),
        NewsFeedConfig(
            url = "https://www.lavozdeltajo.com/rss/seccion/14/",
            sourceName = "La Voz del Tajo",
            defaultCategory = "DEPORTES"
        ),
        NewsFeedConfig(
            url = "https://www.lavozdeltajo.com/rss/ultimasNoticias/",
            sourceName = "La Voz del Tajo",
            defaultCategory = "CIUDAD"
        ),
        NewsFeedConfig(
            url = "https://www.lovetalavera.com/feed/",
            sourceName = "LOVE Talavera",
            defaultCategory = "CIUDAD"
        ),
        NewsFeedConfig(
            url = "https://www.covertalavera.com/feed/",
            sourceName = "Cover Talavera",
            defaultCategory = "CIUDAD"
        ),
        NewsFeedConfig(
            url = "https://toledodiario.es/tag/talavera-de-la-reina/feed/",
            sourceName = "ToledoDiario",
            defaultCategory = "CIUDAD"
        ),
        // Fuentes provinciales/regionales filtradas automáticamente a Talavera y su comarca
        NewsFeedConfig(
            url = "https://www.clm24.es/rss/toledo/",
            sourceName = "CLM24",
            defaultCategory = "CIUDAD",
            requireLocalRelevance = true
        ),
        NewsFeedConfig(
            url = "https://www.elespanol.com/rss/eldigitalcastillalamancha/",
            sourceName = "El Digital CLM",
            defaultCategory = "CIUDAD",
            requireLocalRelevance = true
        )
    )

    override suspend fun getOfficialNews(): Result<List<CulturalEvent>> {
        return withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val cutoffTimestamp = now - MAX_NEWS_AGE_MILLIS
            val maxTimestamp = now + MAX_FUTURE_SKEW_MILLIS

            try {
                // Descarga concurrente de las fuentes de noticias locales y comarcales
                val newsFromAllFeeds = coroutineScope {
                    officialNewsFeeds.map { config ->
                        async {
                            runCatching {
                                val responseBody = apiService.getRssFeed(config.url)
                                val parsed = rssParser.parse(
                                    inputStream = responseBody.byteStream(),
                                    sourceName = config.sourceName,
                                    defaultCategory = config.defaultCategory
                                )
                                if (config.requireLocalRelevance) {
                                    parsed.filter { item ->
                                        rssParser.isTalaveraOrComarcaRelevant(
                                            title = item.title,
                                            description = item.description,
                                            sourceUrl = item.sourceUrl
                                        )
                                    }
                                } else {
                                    parsed
                                }
                            }.getOrElse { emptyList() }
                        }
                    }.awaitAll().flatten()
                }

                if (newsFromAllFeeds.isNotEmpty()) {
                    // Filtrar artículos dentro de la ventana de 15 días (con tolerancia futura prudente)
                    val filteredNews = newsFromAllFeeds.filter {
                        it.publishedTimestamp in cutoffTimestamp..maxTimestamp
                    }

                    // Deduplicación por enlace o título normalizado y ordenación cronológica descendente
                    val seenUrls = mutableSetOf<String>()
                    val seenTitles = mutableSetOf<String>()
                    val deduplicatedNews = filteredNews
                        .sortedByDescending { it.publishedTimestamp }
                        .filter { item ->
                            val urlKey = normalizePlanUrl(item.sourceUrl.ifBlank { item.id })
                            val titleKey = normalizePlanText(item.title)
                            val urlNew = urlKey.isBlank() || seenUrls.add(urlKey)
                            val titleNew = titleKey.isBlank() || seenTitles.add(titleKey)
                            urlNew && titleNew
                        }

                    // Persistencia offline-first en Room: insertar noticias recientes y podar obsoletas
                    if (deduplicatedNews.isNotEmpty()) {
                        eventDao.insertCachedEvents(deduplicatedNews.map { it.toCachedEntity(isNews = true) })
                    }
                    eventDao.deleteOldCachedNews(cutoffTimestamp)

                    if (deduplicatedNews.isNotEmpty()) {
                        Result.success(deduplicatedNews)
                    } else {
                        val cached = eventDao.getCachedNews(cutoffTimestamp)
                        if (cached.isNotEmpty()) {
                            Result.success(cached.map { it.toDomain() })
                        } else {
                            Result.success(getFallbackNews())
                        }
                    }
                } else {
                    val cached = eventDao.getCachedNews(cutoffTimestamp)
                    if (cached.isNotEmpty()) {
                        Result.success(cached.map { it.toDomain() })
                    } else {
                        Result.success(getFallbackNews())
                    }
                }
            } catch (e: Exception) {
                val cached = eventDao.getCachedNews(cutoffTimestamp)
                if (cached.isNotEmpty()) {
                    Result.success(cached.map { it.toDomain() })
                } else {
                    Result.success(getFallbackNews())
                }
            }
        }
    }

    override suspend fun getEvents(): Result<List<CulturalEvent>> {
        return withContext(Dispatchers.IO) {
            try {
                val cached = eventDao.getCachedEvents()
                if (cached.isNotEmpty()) {
                    Result.success(cached.map { it.toDomain() })
                } else {
                    val mockList = getMockEvents()
                    eventDao.insertCachedEvents(mockList.map { it.toCachedEntity(isNews = false) })
                    Result.success(mockList)
                }
            } catch (e: Exception) {
                val cached = eventDao.getCachedEvents()
                if (cached.isNotEmpty()) {
                    Result.success(cached.map { it.toDomain() })
                } else {
                    Result.success(getMockEvents())
                }
            }
        }
    }

    override fun getSavedEvents(): Flow<List<CulturalEvent>> {
        return eventDao.getAllSavedEvents().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun toggleSaveEvent(event: CulturalEvent) {
        if (eventDao.isEventSaved(event.id)) {
            eventDao.deleteEvent(event.toEntity())
        } else {
            eventDao.saveEvent(event.toEntity())
        }
    }

    override suspend fun isEventSaved(id: String): Boolean {
        return eventDao.isEventSaved(id)
    }

    override suspend fun getEventById(id: String): CulturalEvent? {
        return withContext(Dispatchers.IO) {
            val saved = eventDao.getAllSavedEventsOnce()
            saved.find { it.id == id }?.toDomain()
                ?: eventDao.getCachedNews().find { it.id == id }?.toDomain()
                ?: eventDao.getCachedEvents().find { it.id == id }?.toDomain()
                ?: getFallbackNews().find { it.id == id }
                ?: getMockEvents().find { it.id == id }
        }
    }

    override suspend fun enrichEventContent(event: CulturalEvent): CulturalEvent {
        val currentDesc = event.description.trim()
        if (currentDesc.length >= 220 || !event.sourceUrl.startsWith("http", ignoreCase = true)) {
            return event
        }
        return withContext(Dispatchers.IO) {
            try {
                val html = apiService.getRssFeed(event.sourceUrl).string()
                val extracted = ArticleContentExtractor.extractArticleText(html)
                if (extracted.length > currentDesc.length && extracted.length >= 120) {
                    val updated = event.copy(description = extracted)
                    eventDao.insertCachedEvents(listOf(updated.toCachedEntity(isNews = true)))
                    updated
                } else {
                    event
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                event
            }
        }
    }

    private fun getMockEvents(): List<CulturalEvent> {
        return listOf(
            CulturalEvent(
                id = "mock_event_1",
                title = "Exposición de Cerámica Contemporánea Ruiz de Luna",
                description = "Muestra de nuevas tendencias y reinterpretaciones de los alfares tradicionales en Talavera.",
                date = "Hoy, 19:00",
                location = "Museo Ruiz de Luna, Talavera",
                imageUrl = "https://images.unsplash.com/photo-1565193566173-7a0ee3dbe261?auto=format&fit=crop&q=80&w=800",
                sourceName = "Agenda Talavera",
                categoryTag = "CULTURA",
                publishedTimestamp = System.currentTimeMillis()
            ),
            CulturalEvent(
                id = "mock_event_2",
                title = "Ruta Nocturna por el Recinto Amurallado",
                description = "Recorrido guiado por el primer recinto amurallado y torres albarranas bajo las estrellas.",
                date = "Viernes, 21:00",
                location = "Torre Albarrana, Calle Carnicerías",
                imageUrl = "https://images.unsplash.com/photo-1513694203232-719a280e022f?auto=format&fit=crop&q=80&w=800",
                sourceName = "Turismo Talavera",
                categoryTag = "CULTURA",
                publishedTimestamp = System.currentTimeMillis() - 86400000L
            )
        )
    }

    private fun getFallbackNews(): List<CulturalEvent> {
        return listOf(
            CulturalEvent(
                id = "fallback_news_1",
                title = "La comarca de la Sierra de San Vicente abre nuevas rutas de senderismo",
                description = "Mejorada, Segurilla y El Real de San Vicente conectan sus senderos tradicionales para promover el turismo de naturaleza en las Tierras de Talavera.",
                date = "Hoy, 10:30",
                location = "Sierra de San Vicente",
                imageUrl = "https://images.unsplash.com/photo-1543783230-050414a6003b?auto=format&fit=crop&q=80&w=1200",
                sourceName = "La Voz del Tajo",
                sourceUrl = "https://www.lavozdeltajo.com",
                categoryTag = "COMARCA",
                publishedTimestamp = System.currentTimeMillis()
            ),
            CulturalEvent(
                id = "fallback_news_2",
                title = "Talavera refuerza su programación cultural de otoño en el Teatro Victoria",
                description = "Nuevas obras teatrales, espectáculos familiares y conciertos llegarán este fin de semana al corazón de la ciudad de la cerámica.",
                date = "Hoy, 09:15",
                location = "Talavera de la Reina",
                imageUrl = "https://images.unsplash.com/photo-1507676184212-d03ab07a01bf?auto=format&fit=crop&q=80&w=1200",
                sourceName = "LOVE Talavera",
                sourceUrl = "https://www.lovetalavera.com",
                categoryTag = "CIUDAD",
                publishedTimestamp = System.currentTimeMillis() - 3600000L
            )
        )
    }
}
