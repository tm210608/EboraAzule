package com.talaveracity.app.util

import android.content.Context
import android.content.Intent
import android.net.Uri

object IntentUtils {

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
     * Abre de forma segura una ubicación en Google Maps o app compatible.
     */
    fun openMapLocation(context: Context, latitude: Double, longitude: Double, label: String? = null): Boolean {
        return runCatching {
            val uri = if (label != null) {
                Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude(${Uri.encode(label)})")
            } else {
                Uri.parse("geo:$latitude,$longitude")
            }
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrElse { false }
    }
}
