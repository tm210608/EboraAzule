package com.talaveracity.app.domain.repository

import com.talaveracity.app.domain.model.CulturalEvent
import kotlinx.coroutines.flow.Flow

interface CulturalRepository {
    suspend fun getEvents(): Result<List<CulturalEvent>>
    suspend fun getOfficialNews(): Result<List<CulturalEvent>>
    fun getSavedEvents(): Flow<List<CulturalEvent>>
    suspend fun toggleSaveEvent(event: CulturalEvent)
    suspend fun isEventSaved(id: String): Boolean
    suspend fun getEventById(id: String): CulturalEvent?
    suspend fun enrichEventContent(event: CulturalEvent): CulturalEvent = event
}
