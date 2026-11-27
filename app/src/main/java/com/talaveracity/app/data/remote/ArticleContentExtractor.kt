package com.talaveracity.app.data.remote

import java.util.Locale

/**
 * Extractor ligero de contenido editorial a partir del HTML de una crónica local.
 * Diseñado en Kotlin puro para ejecutarse tanto en Android como en tests JVM.
 */
object ArticleContentExtractor {

    private val NON_CONTENT_BLOCK_REGEX = Regex(
        pattern = "(?is)<(script|style|noscript|svg|nav|header|footer|aside|form)\\b[^>]*>.*?</\\1>"
    )
    private val ARTICLE_TAG_REGEX = Regex("(?is)<article\\b[^>]*>(.*?)</article>")
    private val MAIN_TAG_REGEX = Regex("(?is)<main\\b[^>]*>(.*?)</main>")
    private val PARAGRAPH_REGEX = Regex("(?is)<p\\b[^>]*>(.*?)</p>")
    private val HTML_TAG_REGEX = Regex("<[^>]+>")
    private val WHITESPACE_REGEX = Regex("\\s+")

    private val BOILERPLATE_PHRASES = listOf(
        "cookies",
        "política de privacidad",
        "politica de privacidad",
        "aviso legal",
        "todos los derechos reservados",
        "suscríbete",
        "suscribete",
        "iniciar sesión",
        "iniciar sesion",
        "compartir en",
        "síguenos en",
        "siguenos en",
        "publicidad",
        "whatsapp",
        "newsletter",
        "déjanos tu comentario",
        "dejanos tu comentario",
        "los campos obligatorios",
        "guardar mi nombre"
    )

    private val entityDecoder = TalaveraRssParser()

    fun extractArticleText(
        html: String,
        maxParagraphs: Int = 14,
        maxChars: Int = 4200
    ): String {
        if (html.isBlank()) return ""

        val cleanedHtml = NON_CONTENT_BLOCK_REGEX.replace(html, " ")
        val scopedCandidates = buildList {
            ARTICLE_TAG_REGEX.find(cleanedHtml)?.groupValues?.getOrNull(1)?.let { add(it) }
            MAIN_TAG_REGEX.find(cleanedHtml)?.groupValues?.getOrNull(1)?.let { add(it) }
            add(cleanedHtml)
        }

        for (candidate in scopedCandidates) {
            val paragraphs = extractParagraphs(candidate, maxParagraphs, maxChars)
            if (paragraphs.size >= 2 || (paragraphs.size == 1 && paragraphs.first().length >= 120)) {
                return paragraphs.joinToString("\n\n")
            }
        }

        return extractParagraphs(cleanedHtml, maxParagraphs, maxChars).joinToString("\n\n")
    }

    private fun extractParagraphs(
        fragment: String,
        maxParagraphs: Int,
        maxChars: Int
    ): List<String> {
        val result = mutableListOf<String>()
        var totalLength = 0

        for (match in PARAGRAPH_REGEX.findAll(fragment)) {
            val rawInner = match.groupValues[1]
            val plain = entityDecoder.decodeHtmlEntities(HTML_TAG_REGEX.replace(rawInner, " "))
                .replace(WHITESPACE_REGEX, " ")
                .trim()

            if (!isUsefulEditorialParagraph(plain)) continue

            if (result.size >= maxParagraphs) break
            if (totalLength > 0 && totalLength + plain.length + 2 > maxChars) break

            result.add(plain)
            totalLength += plain.length + 2
        }

        return result
    }

    private fun isUsefulEditorialParagraph(text: String): Boolean {
        if (text.length < 35) return false
        val lower = text.lowercase(Locale.ROOT)
        if (BOILERPLATE_PHRASES.any { lower.contains(it) }) return false
        // Descarta líneas que sean principalmente enlaces o copyright
        if (lower.startsWith("©") || lower.startsWith("foto:") && text.length < 60) return false
        return true
    }
}
