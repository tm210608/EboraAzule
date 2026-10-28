package com.talaveracity.app.data.remote

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.ByteArrayInputStream

class TalaveraRssParserTest {

    private val parser = TalaveraRssParser()

    @Test
    fun `parse extrae correctamente imagen de media content, limpia HTML y clasifica comarca`() {
        val xml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <rss version="2.0" xmlns:media="http://search.yahoo.com/mrss/">
                <channel>
                    <title>La Voz del Tajo</title>
                    <item>
                        <title>Cazalegas celebra su tradicional fiesta del agua y actividades n&aacute;uticas</title>
                        <link>https://www.lavozdeltajo.com/noticia/12345/cazalegas-fiesta.html</link>
                        <description><![CDATA[<p>El embalse de Cazalegas acoge este s&aacute;bado m&uacute;ltiples actividades&#8230; La entrada Cazalegas celebra su tradicional fiesta aparece primero en La Voz del Tajo.</p>]]></description>
                        <pubDate>Wed, 28 Oct 2026 10:30:00 +0100</pubDate>
                        <media:content url="https://www.lavozdeltajo.com/fotos/12345/cazalegas.jpg" medium="image"/>
                        <category>Comarcas</category>
                    </item>
                </channel>
            </rss>
        """.trimIndent()

        val items = parser.parse(
            inputStream = ByteArrayInputStream(xml.toByteArray(Charsets.UTF_8)),
            sourceName = "La Voz del Tajo",
            defaultCategory = "CIUDAD"
        )

        assertEquals(1, items.size)
        val item = items.first()

        assertEquals("https://www.lavozdeltajo.com/noticia/12345/cazalegas-fiesta.html", item.id)
        assertTrue(item.title.contains("Cazalegas"))
        assertEquals("https://www.lavozdeltajo.com/fotos/12345/cazalegas.jpg", item.imageUrl)
        assertEquals("COMARCA", item.categoryTag)
        assertEquals("La Voz del Tajo", item.sourceName)
        assertTrue(item.description.contains("El embalse de Cazalegas"))
        // Comprueba que se eliminó el footer de WP
        assertTrue(!item.description.contains("aparece primero en"))
    }

    @Test
    fun `parse extrae imagen del primer tag img dentro del HTML si no hay media content`() {
        val xml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <rss version="2.0">
                <channel>
                    <title>LOVE Talavera</title>
                    <item>
                        <title>Nuevo plan de movilidad y transporte urbano en Talavera de la Reina</title>
                        <link>https://www.lovetalavera.com/movilidad-2026/</link>
                        <description><![CDATA[<p><img src="https://lovetalavera.com/wp-content/uploads/movilidad.jpg" alt="Movilidad"/> El Ayuntamiento renueva la flota urbana de autobuses.</p>]]></description>
                        <pubDate>Tue, 27 Oct 2026 18:00:00 +0100</pubDate>
                        <category>Ciudad</category>
                    </item>
                </channel>
            </rss>
        """.trimIndent()

        val items = parser.parse(
            inputStream = ByteArrayInputStream(xml.toByteArray(Charsets.UTF_8)),
            sourceName = "LOVE Talavera",
            defaultCategory = "CIUDAD"
        )

        assertEquals(1, items.size)
        val item = items.first()

        assertEquals("https://lovetalavera.com/wp-content/uploads/movilidad.jpg", item.imageUrl)
        assertEquals("CIUDAD", item.categoryTag)
        assertEquals("LOVE Talavera", item.sourceName)
        assertTrue(item.description.contains("El Ayuntamiento renueva"))
    }

    @Test
    fun `cleanHtml decodifica entidades HTML y elimina etiquetas`() {
        val rawHtml = "<p>Talavera &amp; Comarca &ndash; Cer&aacute;mica de Talavera&#8230;</p>"
        val cleaned = parser.cleanHtml(rawHtml)
        assertEquals("Talavera & Comarca – Cerámica de Talavera…", cleaned)
    }
}
