package com.talaveracity.app.data.local

import com.talaveracity.app.domain.model.CulturalEvent
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class EntityMappingTest {

    @Test
    fun `CachedEventEntity se mapea correctamente a CulturalEvent`() {
        val entity = CachedEventEntity(
            id = "test-1",
            title = "Feria de San Isidro",
            date = "15 de mayo",
            location = "Recinto Ferial",
            imageUrl = "https://example.com/image.jpg",
            description = "Feria tradicional",
            isNews = false
        )

        val domain = entity.toDomain()

        assertEquals("test-1", domain.id)
        assertEquals("Feria de San Isidro", domain.title)
        assertEquals("15 de mayo", domain.date)
        assertEquals("Recinto Ferial", domain.location)
        assertEquals("https://example.com/image.jpg", domain.imageUrl)
        assertEquals("Feria tradicional", domain.description)
    }

    @Test
    fun `CulturalEvent se mapea correctamente a CachedEventEntity con flag isNews`() {
        val domain = CulturalEvent(
            id = "news-1",
            title = "Nueva ruta cerámica inaugurada",
            date = "Hoy",
            location = "Talavera de la Reina",
            imageUrl = "https://example.com/news.jpg",
            description = "Detalles de la noticia"
        )

        val entity = domain.toCachedEntity(isNews = true)

        assertEquals("news-1", entity.id)
        assertEquals("Nueva ruta cerámica inaugurada", entity.title)
        assertTrue(entity.isNews)
    }
}
