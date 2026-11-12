package com.talaveracity.app.ui.components

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.talaveracity.app.domain.model.CulturalEvent
import com.talaveracity.app.ui.theme.PillShape
import com.talaveracity.app.util.ComarcaImageResolver
import com.talaveracity.app.util.IntentUtils

/**
 * Tarjeta de Crónicas y Actualidad en Cristal Esmerilado (Opción 2 de Stitch):
 * Fotografía cuadrada a la izquierda con marco ámbar, etiqueta dorada de fuente
 * (La Voz del Tajo / LOVE Talavera), titular en tipografía Serif y botón translúcido "Leer >".
 */
@Composable
fun NewsEditorialCard(
    news: CulturalEvent,
    isSaved: Boolean,
    onSaveToggle: () -> Unit,
    onClick: () -> Unit,
    context: Context,
    modifier: Modifier = Modifier
) {
    val isComarca = news.categoryTag == "COMARCA"
    val sourceLabel = news.sourceName.uppercase()

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = TalaGoGlassTokens.cardContainerColor(),
        border = TalaGoGlassTokens.cardBorder(),
        shadowElevation = 4.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Imagen cuadrada lateral con borde fino ámbar alfarero
            AsyncImage(
                model = ComarcaImageResolver.resolveEventImage(news),
                contentDescription = news.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(BorderStroke(1.dp, Color(0xFFD4A338).copy(alpha = 0.35f)), RoundedCornerShape(14.dp))
                    .background(Color(0xFF0A2B5E))
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Fila superior: Fuente en oro alfarero + botón guardar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = sourceLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            letterSpacing = 0.8.sp
                        ),
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFD4A338),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = onSaveToggle,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = if (isSaved) "Quitar de guardados" else "Guardar noticia",
                            tint = if (isSaved) Color(0xFFD4A338) else Color(0xFFD6C8AC),
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Titular de la crónica en Serif de alta legibilidad
                Text(
                    text = news.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = FontFamily.Serif,
                        fontSize = 15.sp,
                        lineHeight = 19.sp
                    ),
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (news.description.isNotBlank() && news.description.trim().length > 12 && !news.description.trim().equals("Leer", ignoreCase = true)) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = news.description,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 11.5.sp,
                            lineHeight = 15.sp
                        ),
                        color = Color(0xFFF7E7CE).copy(alpha = 0.78f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = Color(0xFFD4A338).copy(alpha = 0.20f)
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Fila inferior: Categoría y botón "Leer >"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${news.date.ifBlank { "Hoy" }} • ${news.readingTimeMinutes} min",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = Color(0xFFD6C8AC).copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Surface(
                        shape = PillShape,
                        color = Color(0xFF0A2B5E).copy(alpha = 0.70f),
                        border = BorderStroke(1.dp, Color(0xFFD4A338).copy(alpha = 0.40f)),
                        modifier = Modifier.clickable(onClick = onClick)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Leer",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF7E7CE)
                            )
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = Color(0xFFD4A338),
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Extrae día numérico y mes abreviado (3 letras) para el sello postal ("11 / NOV").
 */
fun extractDayAndMonth(rawDate: String): Pair<String, String> {
    val digits = Regex("\\b(\\d{1,2})\\b").find(rawDate)?.groupValues?.getOrNull(1)
    val day = digits?.padStart(2, '0') ?: "11"
    val lower = rawDate.lowercase()
    val month = when {
        "ene" in lower || "jan" in lower -> "ENE"
        "feb" in lower -> "FEB"
        "mar" in lower -> "MAR"
        "abr" in lower || "apr" in lower -> "ABR"
        "may" in lower -> "MAY"
        "jun" in lower -> "JUN"
        "jul" in lower -> "JUL"
        "ago" in lower || "aug" in lower -> "AGO"
        "sep" in lower -> "SEP"
        "oct" in lower -> "OCT"
        "nov" in lower -> "NOV"
        "dic" in lower || "dec" in lower -> "DIC"
        else -> "HOY"
    }
    return day to month
}
