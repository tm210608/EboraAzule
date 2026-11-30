package com.talaveracity.app.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.talaveracity.app.R
import com.talaveracity.app.domain.model.CulturalEvent
import com.talaveracity.app.ui.components.CeramicStampCard
import com.talaveracity.app.ui.components.StampBadgeStyle
import com.talaveracity.app.ui.components.StampMonoBadge
import com.talaveracity.app.ui.theme.CobaltoOutlineWidth
import com.talaveracity.app.ui.theme.LocalTuveraColors
import com.talaveracity.app.ui.theme.PillShape
import com.talaveracity.app.ui.theme.TuveraShapes
import com.talaveracity.app.ui.theme.TuveraTheme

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
                    .height(300.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.30f),
                                Color.Transparent,
                                MaterialTheme.colorScheme.background.copy(alpha = 0.92f)
                            )
                        )
                    )
            )
        }

        CeramicStampCard(
            shape = TuveraShapes.large,
            contentPadding = PaddingValues(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StampMonoBadge(
                    text = evento.sourceName.ifBlank { "PRENSA LOCAL" },
                    style = StampBadgeStyle.COBALT
                )
                StampMonoBadge(
                    text = evento.categoryTag.ifBlank { "ACTUALIDAD" },
                    style = StampBadgeStyle.ENAMEL_YELLOW
                )
                StampMonoBadge(
                    text = "${evento.readingTimeMinutes} min de lectura",
                    style = StampBadgeStyle.COPPER_GREEN
                )
                StampMonoBadge(
                    text = evento.date.ifBlank { "Hoy" },
                    style = StampBadgeStyle.NEUTRAL
                )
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

            if (evento.location.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = evento.location,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            AudioCapsulePill(
                isSpeaking = isSpeaking,
                readingTimeMinutes = evento.readingTimeMinutes,
                onToggleSpeak = onToggleSpeak
            )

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
                        "Cargando artículo completo…"
                    } else {
                        "Sin conexión o resumen breve. Puedes abrir el artículo completo en el medio original cuando tengas red."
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = PillShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Abrir medio original", fontWeight = FontWeight.Bold)
                }
            }

            if (shouldShowMapAction(evento)) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onOpenExternalMaps,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = PillShape,
                    border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline)
                ) {
                    Icon(Icons.Rounded.Map, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.btn_directions), fontWeight = FontWeight.Bold)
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
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onToggleSpeak,
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isSpeaking) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isSpeaking) "Pausar audio-guía" else stringResource(R.string.btn_audio_guide)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isSpeaking) "Leyendo en voz alta" else stringResource(R.string.btn_audio_guide),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$readingTimeMinutes min de lectura",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = null,
                tint = if (isSpeaking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

private val PreviewCulturalEvent = CulturalEvent(
    id = "1",
    title = "Encuentro de ilustradores jóvenes y fanzines en El Salvador",
    date = "Hoy · 18:30",
    location = "Talavera de la Reina",
    imageUrl = "",
    description = "Más de 20 creadores locales muestran cerámica ilustrada, fanzines de tirada corta y serigrafía.",
    sourceName = "La Voz del Tajo",
    sourceUrl = "https://www.lavozdeltajo.com",
    categoryTag = "CULTURA"
)

@Preview(name = "EventDetail Light", showBackground = true)
@Composable
private fun EventDetailLightPreview() {
    TuveraTheme(darkTheme = false) {
        EventDetailPreviewContent(isSpeaking = false)
    }
}

@Preview(name = "EventDetail Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun EventDetailDarkPreview() {
    TuveraTheme(darkTheme = true) {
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer)
            )
        },
        onToggleSpeak = {},
        onDecreaseFont = {},
        onIncreaseFont = {},
        onRemindClick = {},
        onOpenSource = {},
        onOpenExternalMaps = {}
    )
}
