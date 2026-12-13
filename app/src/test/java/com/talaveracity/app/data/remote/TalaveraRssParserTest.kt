package com.talaveracity.app.data.remote

import com.talaveracity.app.domain.model.CulturalEvent
import com.talaveracity.app.domain.model.ZonaGuia
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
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
        assertEquals("Cazalegas", item.location)
        assertEquals("La Voz del Tajo", item.sourceName)
        assertTrue(item.description.contains("El embalse de Cazalegas"))
        // Comprueba que se eliminó el footer de WP
        assertTrue(!item.description.contains("aparece primero en"))
    }

    @Test
    fun `parse prioriza content encoded multiparrafo para Modo Lectura y detecta pueblo de comarca`() {
        val xml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <rss version="2.0" xmlns:content="http://purl.org/rss/1.0/modules/content/">
                <channel>
                    <title>Cover Talavera</title>
                    <item>
                        <title>Las Jornadas Medievales de Oropesa baten r&eacute;cord de visitantes</title>
                        <link>https://www.covertalavera.com/jornadas-medievales-oropesa/</link>
                        <description><![CDATA[<p>Resumen corto de Oropesa.</p>]]></description>
                        <content:encoded><![CDATA[<p>Primer p&aacute;rrafo sobre el Castillo de Oropesa y sus mercados medievales.</p><p>Segundo p&aacute;rrafo con el programa completo de pasacalles, torneos a caballo y artesan&iacute;a en la Campana de Oropesa.</p>]]></content:encoded>
                        <pubDate>Thu, 29 Oct 2026 12:00:00 +0100</pubDate>
                    </item>
                </channel>
            </rss>
        """.trimIndent()

        val items = parser.parse(
            inputStream = ByteArrayInputStream(xml.toByteArray(Charsets.UTF_8)),
            sourceName = "Cover Talavera",
            defaultCategory = "CIUDAD"
        )

        assertEquals(1, items.size)
        val item = items.first()
        assertEquals("COMARCA", item.categoryTag)
        assertEquals("Oropesa", item.location)
        assertTrue(item.description.contains("Primer párrafo"))
        assertTrue(item.description.contains("\n\nSegundo párrafo"))
        assertTrue(item.readingTimeMinutes >= 1)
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

    @Test
    fun `parseDate maneja formatos RFC 822 e ISO 8601 con zona horaria correctamente`() {
        // RFC 822 standard
        val (friendlyRfc, timestampRfc) = parser.parseDate("Wed, 28 Oct 2026 10:30:00 +0100")
        assertTrue(timestampRfc > 0L)
        assertTrue(friendlyRfc.isNotBlank())

        // ISO 8601 con offset (+01:00)
        val (friendlyIsoOffset, timestampIsoOffset) = parser.parseDate("2026-11-16T12:00:00+01:00")
        assertTrue(timestampIsoOffset > 0L)
        assertTrue(friendlyIsoOffset.isNotBlank())

        // ISO 8601 con Z (UTC)
        val (friendlyIsoUtc, timestampIsoUtc) = parser.parseDate("2026-11-16T12:00:00Z")
        assertTrue(timestampIsoUtc > 0L)
        assertTrue(friendlyIsoUtc.isNotBlank())

        // Cadena vacía devuelve Hoy y timestamp cercano a ahora
        val (friendlyEmpty, timestampEmpty) = parser.parseDate("")
        assertEquals("Hoy", friendlyEmpty)
        assertTrue(Math.abs(System.currentTimeMillis() - timestampEmpty) < 5000L)
    }

    @Test
    fun `classifyCategory y isActionableLeisurePlan separan agenda y ocio de prensa general o sucesos`() {
        val concertCategory = parser.classifyCategory(
            title = "Concierto gratuito en el Teatro Palenque este fin de semana",
            description = "Entrada libre hasta completar aforo para disfrutar de música en directo.",
            categories = listOf("Cultura"),
            defaultCategory = "CIUDAD"
        )
        assertEquals("AGENDA", concertCategory)

        val pressCategory = parser.classifyCategory(
            title = "El pleno municipal aprueba los presupuestos y debate sobre obras",
            description = "Sesión ordinaria del Ayuntamiento de Talavera.",
            categories = listOf("Ciudad"),
            defaultCategory = "CIUDAD"
        )
        assertEquals("CIUDAD", pressCategory)

        val leisureEvent = CulturalEvent(
            id = "e1",
            title = "Ruta de tapas y tardeo en Talavera",
            date = "Hoy",
            location = "Talavera",
            imageUrl = "",
            description = "Este fin de semana habrá tapas y música.",
            categoryTag = "OCIO_GASTRO"
        )
        val crimeNews = CulturalEvent(
            id = "e2",
            title = "Detenido tras un accidente en la Ronda",
            date = "Hoy",
            location = "Talavera",
            imageUrl = "",
            description = "Intervención de la Policía Nacional.",
            categoryTag = "CULTURA"
        )
        assertTrue(leisureEvent.isActionableLeisurePlan())
        assertFalse(crimeNews.isActionableLeisurePlan())
    }

    @Test
    fun `resolveZonaGuia asigna exactamente cada comarca segun el municipio detectado`() {
        assertEquals(
            ZonaGuia.SIERRA_SAN_VICENTE,
            parser.resolveZonaGuia("Senderismo por El Real de San Vicente", "")
        )
        assertEquals(
            ZonaGuia.LA_JARA,
            parser.resolveZonaGuia("Cicloturismo en la Vía Verde de la Jara", "")
        )
        assertEquals(
            ZonaGuia.CAMPANA_OROPESA,
            parser.resolveZonaGuia("Feria artesanal en Lagartera y Oropesa", "")
        )
        assertEquals(
            ZonaGuia.TALAVERA_CIUDAD,
            parser.resolveZonaGuia("Exposición en el Museo Ruiz de Luna", "")
        )
    }

    @Test
    fun `isTalaveraOrComarcaRelevant acepta Talavera y pueblos de comarca y descarta otras provincias`() {
        assertTrue(parser.isTalaveraOrComarcaRelevant("Obras en Talavera de la Reina", ""))
        assertTrue(parser.isTalaveraOrComarcaRelevant("Ruta cultural", "Salida desde Belvis de la Jara"))
        assertTrue(parser.isTalaveraOrComarcaRelevant("Mercado medieval en Oropesa", ""))
        assertTrue(parser.isTalaveraOrComarcaRelevant("Senderismo en el Pielago", ""))
        assertFalse(parser.isTalaveraOrComarcaRelevant("Recogida navideña en Albacete", "Organizada en la capital albaceteña"))
        assertFalse(parser.isTalaveraOrComarcaRelevant("Bargas estrena centro de salud", "Inversión en La Sagra"))
    }
}
