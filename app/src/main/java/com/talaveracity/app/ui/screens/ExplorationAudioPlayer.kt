package com.talaveracity.app.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.talaveracity.app.domain.model.PuntoInteres
import com.talaveracity.app.ui.theme.CobaltoOutlineWidth
import com.talaveracity.app.ui.theme.LocalTuveraColors
import com.talaveracity.app.ui.theme.MonoTagStyle
import com.talaveracity.app.ui.theme.TuveraShapes
import com.talaveracity.app.ui.theme.TuveraTheme

/**
 * Mini-reproductor flotante discreto de audio-guía para Explorar en Tuverah ("Cobalto Fanzine").
 */
@Composable
fun FloatingAudioMiniPlayer(
    punto: PuntoInteres,
    estaReproduciendo: Boolean,
    progreso: Float,
    onExpand: () -> Unit,
    onToggleAudio: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = TuveraShapes.medium,
        color = LocalTuveraColors.current.cardSurface,
        border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(TuveraShapes.medium)
            .clickable(onClick = onExpand)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onToggleAudio,
                    modifier = Modifier.size(48.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        imageVector = if (estaReproduciendo) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Reproducir o pausar",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = punto.titulo,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "AUDIO-GUÍA ACTIVA · TOCA PARA ABRIR",
                        style = MonoTagStyle,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onStop,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Detener audio",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { progreso.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outlineVariant
            )
        }
    }
}

@Preview(name = "FloatingAudioMiniPlayer Light", showBackground = true)
@Composable
private fun FloatingAudioMiniPlayerLightPreview() {
    TuveraTheme(darkTheme = false) {
        FloatingAudioMiniPlayer(
            punto = PuntoInteres.SendaViriatoBayuela,
            estaReproduciendo = true,
            progreso = 0.45f,
            onExpand = {},
            onToggleAudio = {},
            onStop = {}
        )
    }
}

@Preview(
    name = "FloatingAudioMiniPlayer Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun FloatingAudioMiniPlayerDarkPreview() {
    TuveraTheme(darkTheme = true) {
        FloatingAudioMiniPlayer(
            punto = PuntoInteres.PuenteArzobispoCeramica,
            estaReproduciendo = false,
            progreso = 0.25f,
            onExpand = {},
            onToggleAudio = {},
            onStop = {}
        )
    }
}
