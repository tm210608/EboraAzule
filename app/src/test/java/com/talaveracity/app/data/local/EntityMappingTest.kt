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
            isNews = false,
            sourceName = "La Voz del Tajo",
            sourceUrl = "https://lavozdeltajo.com/noticia/1",
            categoryTag = "COMARCA",
            publishedTimestamp = 1700000000L
        )

        val domain = entity.toDomain()

        assertEquals("test-1", domain.id)
        assertEquals("Feria de San Isidro", domain.title)
        assertEquals("15 de mayo", domain.date)
        assertEquals("Recinto Ferial", domain.location)
        assertEquals("https://example.com/image.jpg", domain.imageUrl)
        assertEquals("Feria tradicional", domain.description)
        assertEquals("La Voz del Tajo", domain.sourceName)
        assertEquals("https://lavozdeltajo.com/noticia/1", domain.sourceUrl)
        assertEquals("COMARCA", domain.categoryTag)
        assertEquals(1700000000L, domain.publishedTimestamp)
    }

    @Test
    fun `CulturalEvent se mapea correctamente a CachedEventEntity con flag isNews y metadatos`() {
        val domain = CulturalEvent(
            id = "news-1",
            title = "Nueva ruta comarcal inaugurada",
            date = "Hoy",
            location = "Sierra de San Vicente",
            imageUrl = "https://example.com/news.jpg",
            description = "Detalles de la noticia",
            sourceName = "LOVE Talavera",
            sourceUrl = "https://lovetalavera.com/noticia/2",
            categoryTag = "COMARCA",
            publishedTimestamp = 1700000000L
        )

        val entity = domain.toCachedEntity(isNews = true)

        assertEquals("news-1", entity.id)
        assertEquals("Nueva ruta comarcal inaugurada", entity.title)
        assertTrue(entity.isNews)
        assertEquals("LOVE Talavera", entity.sourceName)
        assertEquals("https://lovetalavera.com/noticia/2", entity.sourceUrl)
        assertEquals("COMARCA", entity.categoryTag)
        assertEquals(1700000000L, entity.publishedTimestamp)
    }
}
