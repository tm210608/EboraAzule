package com.talaveracity.app.data.remote

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ArticleContentExtractorTest {

    @Test
    fun `extractArticleText extracts paragraphs inside article and strips nav scripts and cookie boilerplate`() {
        val html = """
            <html>
              <head><script>console.log('ads');</script></head>
              <body>
                <nav><p>Inicio Talavera Comarcas Deportes Contacto</p></nav>
                <article>
                  <p>El Ayuntamiento de Talavera de la Reina ha anunciado hoy la renovación integral de la iluminación artística del Puente Viejo.</p>
                  <p>Esta actuación permitirá reducir el consumo eléctrico en un sesenta por ciento y realzar los arcos medievales sobre el río Tajo.</p>
                  <p>Utilizamos cookies para mejorar tu experiencia en la web y analizar el tráfico.</p>
                  <p>Leer</p>
                </article>
                <footer><p>Todos los derechos reservados Talavera Media 2026</p></footer>
              </body>
            </html>
        """.trimIndent()

        val extracted = ArticleContentExtractor.extractArticleText(html)

        assertTrue(extracted.contains("renovación integral de la iluminación artística"))
        assertTrue(extracted.contains("realzar los arcos medievales sobre el río Tajo"))
        assertFalse(extracted.contains("cookies"))
        assertFalse(extracted.contains("Todos los derechos reservados"))
        assertFalse(extracted.contains("Inicio Talavera"))
    }

    @Test
    fun `extractArticleText returns empty string on blank input`() {
        assertEquals("", ArticleContentExtractor.extractArticleText("   "))
    }
}
