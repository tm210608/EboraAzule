package com.talaveracity.app.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object IntentUtils {

    private const val SHARE_SIGNATURE = "Visto en Tuverah."

    /**
     * Formatea el contenido compartible en texto plano combinando título, descripción y URL opcional
     * con la firma oficial de Tuverah.
     */
    fun formatShareContent(title: String, text: String, url: String? = null): String {
        val parts = buildList {
            if (title.isNotBlank()) add(title.trim())
            if (text.isNotBlank()) add(text.trim())
            if (!url.isNullOrBlank()) add(url.trim())
            add(SHARE_SIGNATURE)
        }
        return parts.joinToString("\n\n")
    }

    /**
     * Formatea la invitación directa para compartir un plan con la voz de Tuverah.
     */
    fun formatPlanShareText(title: String, zone: String, schedule: String): String {
        val cleanTitle = title.trim().ifBlank { "Plan en Talavera" }
        val meta = listOf(zone.trim(), schedule.trim())
            .filter { it.isNotBlank() }
            .joinToString(" · ")
        return if (meta.isNotBlank()) {
            "Oye, ¿nos apuntamos a esto? 👉 $cleanTitle ($meta). $SHARE_SIGNATURE"
        } else {
            "Oye, ¿nos apuntamos a esto? 👉 $cleanTitle. $SHARE_SIGNATURE"
        }
    }

    /**
     * Construye una URI `geo:` estándar con etiqueta codificada opcional.
     */
    fun buildGeoUriString(latitude: Double, longitude: Double, label: String? = null): String {
        return if (!label.isNullOrBlank()) {
            val encodedLabel = URLEncoder
                .encode(label.trim(), StandardCharsets.UTF_8.name())
                .replace("+", "%20")
            "geo:$latitude,$longitude?q=$latitude,$longitude($encodedLabel)"
        } else {
            "geo:$latitude,$longitude"
        }
    }

    /**
     * Construye la URL web de respaldo para mapas cuando no hay aplicación que gestione `geo:`.
     */
    fun buildMapWebFallbackUrl(latitude: Double, longitude: Double): String {
        return "https://www.google.com/maps/search/?api=1&query=$latitude,$longitude"
    }

    /**
     * Abre el selector nativo del sistema para compartir contenido en texto plano.
     */
    fun shareContent(
        context: Context,
        title: String,
        text: String,
        subject: String = title
    ): Boolean {
        return runCatching {
            val shareBody = text.ifBlank { title }.ifBlank { "Tuverah" }
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareBody)
                if (subject.isNotBlank()) {
                    putExtra(Intent.EXTRA_SUBJECT, subject)
                }
            }
            val chooser = Intent.createChooser(sendIntent, "Compartir con...").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        }.getOrElse { false }
    }

    /**
     * Abre una URL web integrada dentro de la propia app mediante Chrome Custom Tabs,
     * aplicando el color de barra de Tuverah y con respaldo automático al navegador externo.
     */
    fun openInAppBrowser(
        context: Context,
        url: String,
        toolbarColorArgb: Int? = null
    ): Boolean {
        if (url.isBlank()) return false
        return runCatching {
            val builder = CustomTabsIntent.Builder()
                .setShowTitle(true)
            if (toolbarColorArgb != null) {
                val colorParams = CustomTabColorSchemeParams.Builder()
                    .setToolbarColor(toolbarColorArgb)
                    .build()
                builder.setDefaultColorSchemeParams(colorParams)
            }
            val customTabsIntent = builder.build()
            customTabsIntent.intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            customTabsIntent.launchUrl(context, Uri.parse(url))
            true
        }.getOrElse {
            openWebUrl(context, url)
        }
    }

    /**
     * Abre de forma segura una URL web en el navegador del dispositivo.
     */
    fun openWebUrl(context: Context, url: String): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrElse { false }
    }

    /**
     * Abre de forma segura una ubicación en Google Maps o app compatible,
     * con respaldo automático al navegador web si falla el esquema `geo:`.
     */
    fun openMapLocation(context: Context, latitude: Double, longitude: Double, label: String? = null): Boolean {
        val launchedGeo = runCatching {
            val uri = Uri.parse(buildGeoUriString(latitude, longitude, label))
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrElse { false }

        return if (launchedGeo) {
            true
        } else {
            openWebUrl(context, buildMapWebFallbackUrl(latitude, longitude))
        }
    }
}
