package com.talaveracity.app.data.remote

import com.talaveracity.app.domain.model.CulturalEvent
import org.w3c.dom.Element
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.regex.Pattern
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Parser enriquecido para los canales RSS/Atom de noticias de Talavera de la Reina y su Comarca.
 * Extrae imágenes de media:content, enclosure y etiquetas img en HTML, limpia el texto y clasifica
 * automáticamente el ámbito (Ciudad vs Comarca).
 * Compatible con Android Runtime y ejecución de JUnit 5 en JVM local.
 */
class TalaveraRssParser {

    companion object {
        private const val DEFAULT_IMAGE =
            "https://images.unsplash.com/photo-1543783230-050414a6003b?auto=format&fit=crop&q=80&w=1200"

        private val COMARCA_KEYWORDS = listOf(
            "cazalegas", "pepino", "mejorada", "segurilla", "oropesa", "lagartera",
            "calera y chozas", "calera", "chozas", "velada", "cebolla", "castillo de bayuela",
            "bayuela", "real de san vicente", "san vicente", "hinojosa de san vicente",
            "hinojosa", "navamorcuende", "almendral de la cañada", "sotillo de las palomas",
            "marrupe", "cardiel de los montes", "belvís de la jara", "belvis", "los navalmorales",
            "navalmorales", "los navalucillos", "navalucillos", "alcaudete de la jara",
            "alcaudete", "la nava de ricomalillo", "alcolea de tajo", "alcolea",
            "puente del arzobispo", "aldeanueva de barbarroya", "espinoso del rey",
            "torrico", "valdeverdeja", "parrillas", "herreruela", "caleruela",
            "calzada de oropesa", "la jara", "sierra de san vicente", "campana de oropesa", "comarca"
        )

        private val SPORTS_KEYWORDS = listOf(
            "fútbol", "futbol", "cf talavera", "deporte", "deportes", "baloncesto",
            "fs talavera", "atletismo", "piragüismo", "triatlón"
        )

        private val CULTURE_KEYWORDS = listOf(
            "cultura", "teatro", "exposición", "exposicion", "museo", "agenda",
            "concierto", "música", "musica", "danza", "cerámica", "ceramica", "patrimonio"
        )

        private val LEISURE_KEYWORDS = listOf(
            "gastro", "gastronomía", "gastronomia", "tapas", "restaurante", "ocio",
            "fiestas", "feria", "mondas", "san isidro", "san mateo"
        )

        private val IMG_PATTERN = Pattern.compile("<img[^>]+src=[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE)
        private val WP_FOOTER_PATTERN = Pattern.compile("La entrada .* aparece primero en .*", Pattern.CASE_INSENSITIVE)
    }

    fun parse(
        inputStream: InputStream,
        sourceName: String = "Actualidad Talavera",
        defaultCategory: String = "CIUDAD"
    ): List<CulturalEvent> {
        return try {
            val rawXml = inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val sanitized = sanitizeXml(rawXml)

            val factory = DocumentBuilderFactory.newInstance()
            factory.isNamespaceAware = false
            val builder = factory.newDocumentBuilder()
            val doc = builder.parse(sanitized.byteInputStream(Charsets.UTF_8))
            doc.documentElement.normalize()

            val itemList = doc.getElementsByTagName("item")
            val result = mutableListOf<CulturalEvent>()

            for (i in 0 until itemList.length) {
                val element = itemList.item(i) as? Element ?: continue
                result.add(readItem(element, sourceName, defaultCategory))
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun sanitizeXml(xml: String): String {
        return xml
            .replace("&aacute;", "á")
            .replace("&eacute;", "é")
            .replace("&iacute;", "í")
            .replace("&oacute;", "ó")
            .replace("&uacute;", "ú")
            .replace("&ntilde;", "ñ")
            .replace("&Aacute;", "Á")
            .replace("&Eacute;", "É")
            .replace("&Iacute;", "Í")
            .replace("&Oacute;", "Ó")
            .replace("&Uacute;", "Ú")
            .replace("&Ntilde;", "Ñ")
            .replace("&laquo;", "«")
            .replace("&raquo;", "»")
            .replace("&hellip;", "…")
            .replace("&middot;", "·")
            .replace("&ordm;", "º")
            .replace("&orda;", "ª")
            .replace("&bull;", "•")
    }

    private fun readItem(
        element: Element,
        sourceName: String,
        defaultCategory: String
    ): CulturalEvent {
        val title = getTagValue(element, "title")
        val link = getTagValue(element, "link").trim()
        val rawDescription = getTagValue(element, "description")
        val rawContent = getTagValue(element, "content:encoded").ifEmpty { getTagValue(element, "encoded") }
        val rawPubDate = getTagValue(element, "pubDate")

        val categories = mutableListOf<String>()
        val categoryNodes = element.getElementsByTagName("category")
        for (i in 0 until categoryNodes.length) {
            categoryNodes.item(i)?.textContent?.let { categories.add(it) }
        }

        var imageUrl = ""
        // 1. media:content
        val mediaNodes = element.getElementsByTagName("media:content")
        if (mediaNodes.length > 0) {
            val mediaElem = mediaNodes.item(0) as? Element
            imageUrl = mediaElem?.getAttribute("url") ?: ""
        }
        // 2. media:thumbnail
        if (imageUrl.isEmpty()) {
            val thumbNodes = element.getElementsByTagName("media:thumbnail")
            if (thumbNodes.length > 0) {
                val thumbElem = thumbNodes.item(0) as? Element
                imageUrl = thumbElem?.getAttribute("url") ?: ""
            }
        }
        // 3. enclosure
        if (imageUrl.isEmpty()) {
            val encNodes = element.getElementsByTagName("enclosure")
            if (encNodes.length > 0) {
                val encElem = encNodes.item(0) as? Element
                val url = encElem?.getAttribute("url") ?: ""
                if (isImageUrl(url)) {
                    imageUrl = url
                }
            }
        }
        // 4. img tag in HTML
        if (imageUrl.isEmpty()) {
            imageUrl = extractFirstImg(rawContent).ifEmpty { extractFirstImg(rawDescription) }
        }
        // 5. fallback
        if (imageUrl.isEmpty()) {
            imageUrl = DEFAULT_IMAGE
        }

        val sourceText = if (rawDescription.isNotBlank()) rawDescription else rawContent
        val cleanDescription = cleanHtml(sourceText)

        val (formattedDate, timestamp) = parseDate(rawPubDate)

        val finalCategory = classifyCategory(
            title = title,
            description = cleanDescription,
            categories = categories,
            defaultCategory = defaultCategory
        )

        val id = if (link.isNotBlank()) link else title.hashCode().toString()

        return CulturalEvent(
            id = id,
            title = decodeHtmlEntities(title.trim()),
            date = formattedDate,
            location = if (finalCategory == "COMARCA") "Comarca de Talavera" else "Talavera de la Reina",
            imageUrl = imageUrl,
            description = cleanDescription,
            sourceName = sourceName,
            sourceUrl = link,
            categoryTag = finalCategory,
            publishedTimestamp = timestamp
        )
    }

    private fun getTagValue(element: Element, tagName: String): String {
        val list = element.getElementsByTagName(tagName)
        return if (list.length > 0) {
            list.item(0)?.textContent ?: ""
        } else {
            ""
        }
    }

    private fun isImageUrl(url: String): Boolean {
        val lower = url.lowercase(Locale.ROOT)
        return lower.endsWith(".jpg") || lower.endsWith(".jpeg") ||
                lower.endsWith(".png") || lower.endsWith(".webp") || lower.contains("/image")
    }

    private fun extractFirstImg(html: String): String {
        if (html.isBlank()) return ""
        val matcher = IMG_PATTERN.matcher(html)
        return if (matcher.find()) {
            matcher.group(1) ?: ""
        } else {
            ""
        }
    }

    fun cleanHtml(html: String): String {
        if (html.isBlank()) return ""
        var text = WP_FOOTER_PATTERN.matcher(html).replaceAll("")
        text = text.replace(Regex("<[^>]*>"), " ")
        text = decodeHtmlEntities(text)
        return text.replace(Regex("\\s+"), " ").trim()
    }

    fun decodeHtmlEntities(input: String): String {
        var text = input
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&apos;", "'")
            .replace("&#8216;", "'")
            .replace("&#8217;", "'")
            .replace("&#8220;", "\"")
            .replace("&#8221;", "\"")
            .replace("&#8230;", "…")
            .replace("&mdash;", "—")
            .replace("&ndash;", "–")
            .replace("&eacute;", "é")
            .replace("&aacute;", "á")
            .replace("&iacute;", "í")
            .replace("&oacute;", "ó")
            .replace("&uacute;", "ú")
            .replace("&ntilde;", "ñ")

        val numPattern = Pattern.compile("&#(\\d+);")
        val matcher = numPattern.matcher(text)
        val sb = StringBuffer()
        while (matcher.find()) {
            try {
                val code = matcher.group(1)?.toInt() ?: 0
                matcher.appendReplacement(sb, code.toChar().toString())
            } catch (_: Exception) {
                matcher.appendReplacement(sb, "")
            }
        }
        matcher.appendTail(sb)
        return sb.toString()
    }

    fun parseDate(pubDateStr: String): Pair<String, Long> {
        if (pubDateStr.isBlank()) {
            return Pair("Hoy", System.currentTimeMillis())
        }

        val formats = listOf(
            SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss Z", Locale.US),
            SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.US),
            SimpleDateFormat("dd MMM yyyy HH:mm:ss Z", Locale.US),
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", Locale.US)
        )

        for (format in formats) {
            try {
                val date = format.parse(pubDateStr.trim())
                if (date != null) {
                    val timestamp = date.time
                    return Pair(formatFriendlyDate(date), timestamp)
                }
            } catch (_: Exception) {}
        }

        return Pair(pubDateStr.take(16), System.currentTimeMillis())
    }

    private fun formatFriendlyDate(date: Date): String {
        val now = Calendar.getInstance()
        val itemCal = Calendar.getInstance().apply { time = date }

        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        val isToday = now.get(Calendar.YEAR) == itemCal.get(Calendar.YEAR) &&
                now.get(Calendar.DAY_OF_YEAR) == itemCal.get(Calendar.DAY_OF_YEAR)

        val isYesterday = now.get(Calendar.YEAR) == itemCal.get(Calendar.YEAR) &&
                now.get(Calendar.DAY_OF_YEAR) - itemCal.get(Calendar.DAY_OF_YEAR) == 1

        return when {
            isToday -> "Hoy, ${timeFormat.format(date)}"
            isYesterday -> "Ayer, ${timeFormat.format(date)}"
            else -> {
                val esFormat = SimpleDateFormat("d 'de' MMMM", Locale.forLanguageTag("es-ES"))
                esFormat.format(date)
            }
        }
    }

    fun classifyCategory(
        title: String,
        description: String,
        categories: List<String>,
        defaultCategory: String
    ): String {
        if (defaultCategory == "COMARCA") return "COMARCA"

        val fullText = "$title $description ${categories.joinToString(" ")}".lowercase(Locale.ROOT)

        if (COMARCA_KEYWORDS.any { fullText.contains(it) }) {
            return "COMARCA"
        }
        if (SPORTS_KEYWORDS.any { fullText.contains(it) }) {
            return "DEPORTES"
        }
        if (CULTURE_KEYWORDS.any { fullText.contains(it) }) {
            return "CULTURA"
        }
        if (LEISURE_KEYWORDS.any { fullText.contains(it) }) {
            return "OCIO_GASTRO"
        }

        return "CIUDAD"
    }
}
