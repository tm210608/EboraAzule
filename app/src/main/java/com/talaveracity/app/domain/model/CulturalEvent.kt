package com.talaveracity.app.domain.model

import kotlinx.serialization.Serializable

/**
 * Filtros de categoría para noticias y actualidad de Talavera y Comarca.
 */
@Serializable
enum class NewsCategoryFilter(val label: String, val emoji: String) {
    TODO("Todo", "🔥"),
    TALAVERA("Talavera", "🏙️"),
    COMARCA("Comarca", "🌄"),
    AGENDA("Agenda", "🎭"),
    OCIO_GASTRO("Ocio y Gastro", "🍻"),
    GUARDADOS("Guardados", "🔖")
}

/**
 * Modelo de dominio para eventos culturales y noticias locales/comarcales.
 */
@Serializable
data class CulturalEvent(
    val id: String,
    val title: String,
    val date: String,
    val location: String,
    val imageUrl: String,
    val description: String,
    val sourceName: String = "Actualidad Talavera",
    val sourceUrl: String = "",
    val categoryTag: String = "CIUDAD",
    val publishedTimestamp: Long = 0L
) {
    val category: String
        get() = if (categoryTag.isNotBlank()) categoryTag else location

    val readingTimeMinutes: Int
        get() {
            val words = description.trim().split(Regex("\\s+")).count { it.isNotBlank() }
            return maxOf(1, (words + 179) / 180)
        }
}
