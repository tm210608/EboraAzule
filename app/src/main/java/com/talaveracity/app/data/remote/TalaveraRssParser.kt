package com.talaveracity.app.data.remote

import com.talaveracity.app.domain.model.CulturalEvent
import com.talaveracity.app.domain.model.ZonaGuia
import com.talaveracity.app.domain.model.normalizePlanText
import org.w3c.dom.Element
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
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

        private val MUNICIPIOS_COMARCA = linkedMapOf(
            "cazalegas" to "Cazalegas",
            "pepino" to "Pepino",
            "mejorada" to "Mejorada",
            "segurilla" to "Segurilla",
            "calzada de oropesa" to "Calzada de Oropesa",
            "oropesa" to "Oropesa",
            "lagartera" to "Lagartera",
            "calera y chozas" to "Calera y Chozas",
            "velada" to "Velada",
            "cebolla" to "Cebolla",
            "castillo de bayuela" to "Castillo de Bayuela",
            "real de san vicente" to "El Real de San Vicente",
            "hinojosa de san vicente" to "Hinojosa de San Vicente",
            "navamorcuende" to "Navamorcuende",
            "almendral de la cañada" to "Almendral de la Cañada",
            "sotillo de las palomas" to "Sotillo de las Palomas",
            "marrupe" to "Marrupe",
            "cervera de los montes" to "Cervera de los Montes",
            "cardiel de los montes" to "Cardiel de los Montes",
            "belvís de la jara" to "Belvís de la Jara",
            "belvis de la jara" to "Belvís de la Jara",
            "los navalmorales" to "Los Navalmorales",
            "los navalucillos" to "Los Navalucillos",
            "alcaudete de la jara" to "Alcaudete de la Jara",
            "la nava de ricomalillo" to "La Nava de Ricomalillo",
            "alcolea de tajo" to "Alcolea de Tajo",
            "puente del arzobispo" to "El Puente del Arzobispo",
            "aldeanueva de barbarroya" to "Aldeanueva de Barbarroya",
            "espinoso del rey" to "Espinoso del Rey",
            "torrico" to "Torrico",
            "valdeverdeja" to "Valdeverdeja",
            "parrillas" to "Parrillas",
            "herreruela" to "Herreruela de Oropesa",
            "caleruela" to "Caleruela",
            "la pueblanueva" to "La Pueblanueva",
            "las herencias" to "Las Herencias",
            "san bartolomé de las abiertas" to "San Bartolomé de las Abiertas",
            "santa ana de pusa" to "Santa Ana de Pusa",
            "montearagón" to "Montearagón",
            "gamonal" to "Gamonal",
            "talavera la nueva" to "Talavera la Nueva",
            "sierra de san vicente" to "Sierra de San Vicente",
            "la jara" to "Comarca de La Jara",
            "campana de oropesa" to "Campana de Oropesa"
        )

        private val MUNICIPIOS_ZONA = mapOf(
            "cazalegas" to ZonaGuia.SIERRA_SAN_VICENTE,
            "pepino" to ZonaGuia.SIERRA_SAN_VICENTE,
            "mejorada" to ZonaGuia.SIERRA_SAN_VICENTE,
            "segurilla" to ZonaGuia.SIERRA_SAN_VICENTE,
            "castillo de bayuela" to ZonaGuia.SIERRA_SAN_VICENTE,
            "real de san vicente" to ZonaGuia.SIERRA_SAN_VICENTE,
            "hinojosa de san vicente" to ZonaGuia.SIERRA_SAN_VICENTE,
            "navamorcuende" to ZonaGuia.SIERRA_SAN_VICENTE,
            "almendral de la cañada" to ZonaGuia.SIERRA_SAN_VICENTE,
            "sotillo de las palomas" to ZonaGuia.SIERRA_SAN_VICENTE,
            "marrupe" to ZonaGuia.SIERRA_SAN_VICENTE,
            "cervera de los montes" to ZonaGuia.SIERRA_SAN_VICENTE,
            "cardiel de los montes" to ZonaGuia.SIERRA_SAN_VICENTE,
            "sierra de san vicente" to ZonaGuia.SIERRA_SAN_VICENTE,
            "pielago" to ZonaGuia.SIERRA_SAN_VICENTE,
            "piélago" to ZonaGuia.SIERRA_SAN_VICENTE,
            "calzada de oropesa" to ZonaGuia.CAMPANA_OROPESA,
            "oropesa" to ZonaGuia.CAMPANA_OROPESA,
            "lagartera" to ZonaGuia.CAMPANA_OROPESA,
            "velada" to ZonaGuia.CAMPANA_OROPESA,
            "parrillas" to ZonaGuia.CAMPANA_OROPESA,
            "herreruela" to ZonaGuia.CAMPANA_OROPESA,
            "caleruela" to ZonaGuia.CAMPANA_OROPESA,
            "campana de oropesa" to ZonaGuia.CAMPANA_OROPESA,
            "calera y chozas" to ZonaGuia.CAMPANA_OROPESA,
            "via verde de la jara" to ZonaGuia.LA_JARA,
            "vía verde de la jara" to ZonaGuia.LA_JARA,
            "belvís de la jara" to ZonaGuia.LA_JARA,
            "belvis de la jara" to ZonaGuia.LA_JARA,
            "los navalmorales" to ZonaGuia.LA_JARA,
            "los navalucillos" to ZonaGuia.LA_JARA,
            "alcaudete de la jara" to ZonaGuia.LA_JARA,
            "la nava de ricomalillo" to ZonaGuia.LA_JARA,
            "alcolea de tajo" to ZonaGuia.LA_JARA,
            "puente del arzobispo" to ZonaGuia.LA_JARA,
            "aldeanueva de barbarroya" to ZonaGuia.LA_JARA,
            "espinoso del rey" to ZonaGuia.LA_JARA,
            "torrico" to ZonaGuia.LA_JARA,
            "valdeverdeja" to ZonaGuia.LA_JARA,
            "la pueblanueva" to ZonaGuia.LA_JARA,
            "las herencias" to ZonaGuia.LA_JARA,
            "san bartolomé de las abiertas" to ZonaGuia.LA_JARA,
            "santa ana de pusa" to ZonaGuia.LA_JARA,
            "la jara" to ZonaGuia.LA_JARA,
            "cebolla" to ZonaGuia.SIERRA_SAN_VICENTE,
            "montearagón" to ZonaGuia.SIERRA_SAN_VICENTE,
            "gamonal" to ZonaGuia.TALAVERA_CIUDAD,
            "talavera la nueva" to ZonaGuia.TALAVERA_CIUDAD
        )

        private val COMARCA_KEYWORDS = MUNICIPIOS_COMARCA.keys + listOf(
            "calera", "chozas", "bayuela", "san vicente", "hinojosa",
            "belvis", "navalmorales", "navalucillos", "alcaudete", "alcolea", "comarca"
        )

        private val SPORTS_KEYWORDS = listOf(
            "fútbol", "futbol", "cf talavera", "deporte", "deportes", "baloncesto",
            "fs talavera", "atletismo", "piragüismo", "triatlón"
        )

        private val AGENDA_KEYWORDS = listOf(
            "agenda", "programación", "programacion", "concierto", "festival",
            "teatro palenque", "teatro victoria", "entradas", "este fin de semana",
            "mercado medieval", "mercadillo", "visita guiada", "ruta guiada",
            "taller", "tardeo", "música en directo", "musica en directo"
        )

        private val BLOCKED_PRESS_KEYWORDS = listOf(
            "pleno municipal", "detenido", "detenida", "guardia civil", "policia nacional",
            "policía nacional", "accidente", "siniestro", "suceso", "juzgado", "tribunal",
            "condena", "mocion", "moción", "presupuestos", "licitacion", "licitación",
            "corte de trafico", "corte de tráfico", "huelga", "movilidad y transporte urbano"
        )

        private val CULTURE_KEYWORDS = listOf(
            "cultura", "teatro", "exposición", "exposicion", "museo", "agenda",
            "concierto", "música", "musica", "danza", "cerámica", "ceramica", "patrimonio"
        )

        private val LEISURE_KEYWORDS = listOf(
            "gastro", "gastronomía", "gastronomia", "tapas", "tapeo", "restaurante", "ocio",
            "fiestas", "feria", "mondas", "san isidro", "san mateo", "tardeo"
        )

        private val IMG_PATTERN = Pattern.compile("<img[^>]+src=[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE)
        private val WP_FOOTER_PATTERN = Pattern.compile("La entrada .* aparece primero en .*", Pattern.CASE_INSENSITIVE)
        private val NOISE_PARAGRAPHS = setOf(
            "leer", "leer más", "leer mas", "leer noticia", "seguir leyendo",
            "ver más", "ver mas", "ampliar", "read more", "continuar leyendo"
        )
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

        val cleanDesc = cleanHtml(rawDescription)
        val cleanContent = cleanHtml(rawContent)
        val cleanDescription = if (cleanContent.length > cleanDesc.length) cleanContent else cleanDesc

        val (formattedDate, timestamp) = parseDate(rawPubDate)

        val finalCategory = classifyCategory(
            title = title,
            description = cleanDescription,
            categories = categories,
            defaultCategory = defaultCategory
        )

        val resolvedLocation = resolveLocation(
            title = title,
            description = cleanDescription,
            finalCategory = finalCategory
        )

        val id = if (link.isNotBlank()) link else title.hashCode().toString()

        return CulturalEvent(
            id = id,
            title = decodeHtmlEntities(title.trim()),
            date = formattedDate,
            location = resolvedLocation,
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
        // Preservar saltos de párrafo para Modo Lectura In-App
        text = text.replace(Regex("(?i)</p>|</div>|</h[1-6]>|</li>|<br\\s*/?>"), "\n\n")
        text = text.replace(Regex("<[^>]*>"), " ")
        text = decodeHtmlEntities(text)
        return text
            .split(Regex("\n\\s*\n+"))
            .map { paragraph -> paragraph.replace(Regex("\\s+"), " ").trim() }
            .filter {
                it.isNotBlank() &&
                    !it.startsWith("La entrada ", ignoreCase = true) &&
                    it.lowercase(Locale.ROOT).trimEnd('.', '…', ':') !in NOISE_PARAGRAPHS
            }
            .joinToString("\n\n")
    }

    fun resolveLocation(
        title: String,
        description: String,
        finalCategory: String
    ): String {
        val lowerTitle = title.lowercase(Locale.ROOT)
        for ((keyword, displayName) in MUNICIPIOS_COMARCA) {
            if (lowerTitle.contains(keyword)) return displayName
        }
        val lowerDesc = description.lowercase(Locale.ROOT)
        for ((keyword, displayName) in MUNICIPIOS_COMARCA) {
            if (lowerDesc.contains(keyword)) return displayName
        }
        return if (finalCategory == "COMARCA") "Comarca de Talavera" else "Talavera de la Reina"
    }

    /**
     * Comprueba si un titular o descripción de un medio provincial/regional guarda relación
     * directa con Talavera de la Reina o alguno de los municipios y comarcas de su entorno.
     */
    fun isTalaveraOrComarcaRelevant(
        title: String,
        description: String,
        sourceUrl: String = ""
    ): Boolean {
        val combined = "$title $description $sourceUrl".lowercase(Locale.ROOT)
        val normalizedCombined = normalizePlanText(combined)
        val coreKeywords = listOf(
            "talavera",
            "talaveran",
            "ebora",
            "tierras de talavera",
            "cf talavera",
            "ceramica de talavera",
            "pielago"
        )
        if (coreKeywords.any { combined.contains(it) || normalizedCombined.contains(it) }) {
            return true
        }
        return MUNICIPIOS_COMARCA.keys.any { keyword ->
            combined.contains(keyword) || normalizedCombined.contains(normalizePlanText(keyword))
        }
    }

    /**
     * Resuelve la [ZonaGuia] exacta a partir del título, descripción o localidad detectada.
     */
    fun resolveZonaGuia(
        title: String,
        description: String,
        location: String = ""
    ): ZonaGuia {
        val combined = "$title $location $description".lowercase(Locale.ROOT)
        val normalizedCombined = normalizePlanText(combined)

        // Priorizar coincidencias específicas como "via verde de la jara" antes que municipios aislados
        for ((keyword, zona) in MUNICIPIOS_ZONA) {
            if (combined.contains(keyword) || normalizedCombined.contains(normalizePlanText(keyword))) {
                return zona
            }
        }
        return ZonaGuia.TALAVERA_CIUDAD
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
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US),
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") },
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
        val isBlockedPress = BLOCKED_PRESS_KEYWORDS.any { fullText.contains(it) }
        if (!isBlockedPress && AGENDA_KEYWORDS.any { fullText.contains(it) }) {
            return "AGENDA"
        }
        if (!isBlockedPress && LEISURE_KEYWORDS.any { fullText.contains(it) }) {
            return "OCIO_GASTRO"
        }
        if (CULTURE_KEYWORDS.any { fullText.contains(it) }) {
            return "CULTURA"
        }

        return "CIUDAD"
    }
}
