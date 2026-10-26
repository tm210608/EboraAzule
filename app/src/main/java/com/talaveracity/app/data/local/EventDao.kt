package com.talaveracity.app.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {
    @Query("SELECT * FROM saved_events ORDER BY savedAt DESC")
    fun getAllSavedEvents(): Flow<List<SavedEventEntity>>

    @Query("SELECT * FROM saved_events ORDER BY savedAt DESC")
    suspend fun getAllSavedEventsOnce(): List<SavedEventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveEvent(event: SavedEventEntity)

    @Delete
    suspend fun deleteEvent(event: SavedEventEntity)

    @Query("SELECT EXISTS(SELECT * FROM saved_events WHERE id = :id)")
    suspend fun isEventSaved(id: String): Boolean

    // Métodos para caché de eventos y noticias
    @Query("SELECT * FROM cached_events WHERE isNews = 0 ORDER BY cachedAt DESC")
    suspend fun getCachedEvents(): List<CachedEventEntity>

    @Query("SELECT * FROM cached_events WHERE isNews = 1 ORDER BY cachedAt DESC")
    suspend fun getCachedNews(): List<CachedEventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCachedEvents(events: List<CachedEventEntity>)

    @Query("DELETE FROM cached_events WHERE isNews = :isNews")
    suspend fun deleteCachedEvents(isNews: Boolean)
}
