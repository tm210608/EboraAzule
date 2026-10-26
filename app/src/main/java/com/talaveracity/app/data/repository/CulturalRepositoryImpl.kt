package com.talaveracity.app.data.repository

import com.talaveracity.app.data.local.*
import com.talaveracity.app.data.remote.CulturalApiService
import com.talaveracity.app.data.remote.TalaveraRssParser
import com.talaveracity.app.data.remote.toDomain
import com.talaveracity.app.domain.model.CulturalEvent
import com.talaveracity.app.domain.repository.CulturalRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class CulturalRepositoryImpl @Inject constructor(
    private val apiService: CulturalApiService,
    private val eventDao: EventDao
) : CulturalRepository {
    private val rssParser = TalaveraRssParser()

    override suspend fun getEvents(): Result<List<CulturalEvent>> {
        return withContext(Dispatchers.IO) {
            try {
                val responseBody = apiService.getRssFeed("https://www.talavera.es/agenda/feed/")
                val events = rssParser.parse(responseBody.byteStream())
                
                if (events.isNotEmpty()) {
                    eventDao.deleteCachedEvents(isNews = false)
                    eventDao.insertCachedEvents(events.map { it.toCachedEntity(isNews = false) })
                    Result.success(events)
                } else {
                    val cached = eventDao.getCachedEvents()
                    if (cached.isNotEmpty()) {
                        Result.success(cached.map { it.toDomain() })
                    } else {
                        Result.success(getMockEvents())
                    }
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

    override suspend fun getOfficialNews(): Result<List<CulturalEvent>> {
        return withContext(Dispatchers.IO) {
            try {
                val responseBody = apiService.getRssFeed("https://www.talavera.es/noticias/feed/")
                val news = rssParser.parse(responseBody.byteStream())
                
                if (news.isNotEmpty()) {
                    eventDao.deleteCachedEvents(isNews = true)
                    eventDao.insertCachedEvents(news.map { it.toCachedEntity(isNews = true) })
                    Result.success(news)
                } else {
                    val cached = eventDao.getCachedNews()
                    Result.success(cached.map { it.toDomain() })
                }
            } catch (e: Exception) {
                val cached = eventDao.getCachedNews()
                if (cached.isNotEmpty()) {
                    Result.success(cached.map { it.toDomain() })
                } else {
                    Result.failure(e)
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
                ?: eventDao.getCachedEvents().find { it.id == id }?.toDomain()
                ?: eventDao.getCachedNews().find { it.id == id }?.toDomain()
                ?: getMockEvents().find { it.id == id }
        }
    }

    private fun getMockEvents(): List<CulturalEvent> {
        return listOf(
            CulturalEvent(
                id = "mock_1",
                title = "Exposición de Cerámica Contemporánea",
                description = "Muestra de las últimas tendencias en cerámica talaverana en el Museo Ruiz de Luna.",
                date = "Hoy, 19:00",
                location = "Museo Ruiz de Luna, Talavera",
                imageUrl = "https://images.unsplash.com/photo-1565193566173-7a0ee3dbe261?auto=format&fit=crop&q=80&w=800"
            ),
            CulturalEvent(
                id = "mock_2",
                title = "Ruta Nocturna por las Murallas",
                description = "Recorrido guiado por el primer recinto amurallado y torres albarranas.",
                date = "Mañana, 21:00",
                location = "Torre Albarrana, Calle Carnicerías",
                imageUrl = "https://images.unsplash.com/photo-1513694203232-719a280e022f?auto=format&fit=crop&q=80&w=800"
            )
        )
    }
}
