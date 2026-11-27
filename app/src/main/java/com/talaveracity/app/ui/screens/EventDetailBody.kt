package com.talaveracity.app.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.talaveracity.app.domain.model.CulturalEvent
import com.talaveracity.app.ui.theme.PillShape
import com.talaveracity.app.ui.theme.TalaveraCityTheme

fun shouldShowMapAction(evento: CulturalEvent): Boolean {
    return evento.categoryTag.equals("AGENDA", ignoreCase = true)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EventDetailBody(
    evento: CulturalEvent,
    fontScale: Float,
    isSpeaking: Boolean,
    bottomPadding: Dp,
    heroImage: @Composable () -> Unit,
    onToggleSpeak: () -> Unit,
    onDecreaseFont: () -> Unit,
    onIncreaseFont: () -> Unit,
    onRemindClick: () -> Unit,
    onOpenSource: () -> Unit,
    onOpenExternalMaps: () -> Unit,
    isLoadingArticle: Boolean = false
) {
    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
        Box(modifier = Modifier.fillMaxWidth()) {
            heroImage()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(330.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.40f),
                                Color.Transparent,
                                MaterialTheme.colorScheme.background.copy(alpha = 0.95f)
                            )
                        )
                    )
            )
        }

        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 3.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DetailContextChip(label = evento.sourceName.ifBlank { "Talavera" })
                    DetailContextChip(label = evento.categoryTag.ifBlank { "Actualidad" })
                    DetailContextChip(label = evento.location.ifBlank { "Talavera de la Reina" }, icon = Icons.Rounded.LocationOn)
                    DetailContextChip(label = evento.date.ifBlank { "Hoy" }, icon = Icons.Rounded.CalendarToday)
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = evento.title,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        lineHeight = 30.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Componente rediseñado para audio-cápsula: contenedor píldora dedicado, título de 1 sola línea
                AudioCapsulePill(
                    isSpeaking = isSpeaking,
                    readingTimeMinutes = evento.readingTimeMinutes,
                    onToggleSpeak = onToggleSpeak
                )

                // Barra de herramientas de lectura (tamaño de fuente y recordatorio) directamente sobre los párrafos
                ReaderControlsToolbar(
                    onDecreaseFont = onDecreaseFont,
                    onIncreaseFont = onIncreaseFont,
                    onRemindClick = onRemindClick
                )

                val paragraphs = remember(evento.description) {
                    evento.description
                        .split("\n\n")
                        .map { it.trim() }
                        .filter { it.isNotBlank() && !it.equals("leer", ignoreCase = true) }
                }
                if (paragraphs.isEmpty()) {
                    Text(
                        text = if (isLoadingArticle) {
                            "Cargando crónica completa…"
                        } else {
                            "Consulta el reportaje completo directamente en el medio original."
                        },
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = (15f * fontScale).sp,
                            lineHeight = (24f * fontScale).sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                } else {
                    paragraphs.forEach { paragraph ->
                        Text(
                            text = paragraph,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = (16f * fontScale).sp,
                                lineHeight = (26f * fontScale).sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                if (isLoadingArticle) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }

                if (evento.sourceUrl.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = onOpenSource,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = PillShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Leer crónica completa", fontWeight = FontWeight.Bold)
                    }
                }

                if (shouldShowMapAction(evento)) {
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = onOpenExternalMaps,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = PillShape,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Rounded.Map, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Abrir en Mapas Externos", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(bottomPadding + 32.dp))
    }
}

@Composable
private fun AudioCapsulePill(
    isSpeaking: Boolean,
    readingTimeMinutes: Int,
    onToggleSpeak: () -> Unit
) {
    Surface(
        shape = PillShape,
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilledTonalIconButton(
                onClick = onToggleSpeak,
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    imageVector = if (isSpeaking) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isSpeaking) "Pausar audio-cápsula" else "Escuchar audio-cápsula",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (isSpeaking) "Reproduciendo audio-cápsula" else "Escuchar audio-cápsula",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Lectura estimada • $readingTimeMinutes min",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = null,
                tint = if (isSpeaking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.5f),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun ReaderControlsToolbar(
    onDecreaseFont: () -> Unit,
    onIncreaseFont: () -> Unit,
    onRemindClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Tamaño:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FontScalePill(label = "A-", onClick = onDecreaseFont)
                FontScalePill(label = "A+", onClick = onIncreaseFont)
            }

            FilledTonalIconButton(
                onClick = onRemindClick,
                modifier = Modifier.size(36.dp),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    contentColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = "Recordatorio de evento",
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun FontScalePill(label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        modifier = Modifier.size(34.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun DetailContextChip(
    label: String,
    icon: ImageVector? = null
) {
    Surface(
        shape = PillShape,
        color = MaterialTheme.colorScheme.tertiaryContainer
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
    }
}

private val PreviewCulturalEvent = CulturalEvent(
    id = "1", title = "Ruta cerámica por el casco histórico", date = "Hoy, 11:00",
    location = "Talavera de la Reina", imageUrl = "",
    description = "Recorrido cultural por los murales cerámicos y el Museo Ruiz de Luna.",
    sourceName = "La Voz del Tajo", categoryTag = "CULTURA"
)

@Preview(name = "EventDetail Light", showBackground = true)
@Composable
private fun EventDetailLightPreview() {
    TalaveraCityTheme(darkTheme = false) {
        EventDetailPreviewContent(isSpeaking = false)
    }
}

@Preview(name = "EventDetail Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun EventDetailDarkPreview() {
    TalaveraCityTheme(darkTheme = true) {
        EventDetailPreviewContent(isSpeaking = true)
    }
}

@Composable
private fun EventDetailPreviewContent(isSpeaking: Boolean) {
    EventDetailBody(
        evento = PreviewCulturalEvent,
        fontScale = 1.0f,
        isSpeaking = isSpeaking,
        bottomPadding = 0.dp,
        heroImage = {
            Box(modifier = Modifier.fillMaxWidth().height(330.dp).background(MaterialTheme.colorScheme.primaryContainer))
        },
        onToggleSpeak = {}, onDecreaseFont = {}, onIncreaseFont = {},
        onRemindClick = {}, onOpenSource = {}, onOpenExternalMaps = {}
    )
}
