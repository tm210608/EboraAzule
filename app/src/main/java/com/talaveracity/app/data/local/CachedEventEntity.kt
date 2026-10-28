package com.talaveracity.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.talaveracity.app.domain.model.CulturalEvent

@Entity(tableName = "cached_events")
data class CachedEventEntity(
    @PrimaryKey val id: String,
    val title: String,
    val date: String,
    val location: String,
    val imageUrl: String,
    val description: String,
    val isNews: Boolean = false,
    val sourceName: String = "Actualidad Talavera",
    val sourceUrl: String = "",
    val categoryTag: String = "CIUDAD",
    val publishedTimestamp: Long = 0L,
    val cachedAt: Long = System.currentTimeMillis()
)

fun CachedEventEntity.toDomain(): CulturalEvent {
    return CulturalEvent(
        id = id,
        title = title,
        date = date,
        location = location,
        imageUrl = imageUrl,
        description = description,
        sourceName = sourceName,
        sourceUrl = sourceUrl,
        categoryTag = categoryTag,
        publishedTimestamp = publishedTimestamp
    )
}

fun CulturalEvent.toCachedEntity(isNews: Boolean): CachedEventEntity {
    return CachedEventEntity(
        id = id,
        title = title,
        date = date,
        location = location,
        imageUrl = imageUrl,
        description = description,
        isNews = isNews,
        sourceName = sourceName,
        sourceUrl = sourceUrl,
        categoryTag = categoryTag,
        publishedTimestamp = publishedTimestamp
    )
}
