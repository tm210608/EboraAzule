package com.talaveracity.app.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.ExploreOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.talaveracity.app.R
import com.talaveracity.app.domain.model.PuntoInteres
import com.talaveracity.app.ui.components.CeramicStampCard
import com.talaveracity.app.ui.components.StampBadgeStyle
import com.talaveracity.app.ui.components.StampMonoBadge
import com.talaveracity.app.ui.theme.CobaltoOutlineWidth
import com.talaveracity.app.ui.theme.PillShape
import com.talaveracity.app.ui.theme.TuveraShapes
import com.talaveracity.app.ui.theme.TuveraTheme
import com.talaveracity.app.ui.viewmodel.estimateDriveMinutesFromTalavera

/**
 * Vista de listado de Explorar sincronizada con los mismos filtros activos del mapa.
 */
@Composable
fun ExplorationListView(
    puntos: List<PuntoInteres>,
    puntoAudioActivo: PuntoInteres?,
    estaReproduciendoAudio: Boolean,
    onPoiClick: (PuntoInteres) -> Unit,
    onOpenMaps: (PuntoInteres) -> Unit,
    onToggleAudio: (PuntoInteres) -> Unit,
    onResetFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (puntos.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            CeramicStampCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ExploreOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = stringResource(R.string.empty_home_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.empty_home_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onResetFilters,
                        shape = PillShape,
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(text = stringResource(R.string.empty_search_cta))
                    }
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(puntos, key = { it.id }) { punto ->
            val driveMin = estimateDriveMinutesFromTalavera(punto)
            val isThisAudioPlaying = estaReproduciendoAudio && puntoAudioActivo == punto
            ExplorationListCard(
                punto = punto,
                driveMin = driveMin,
                isAudioPlaying = isThisAudioPlaying,
                onClick = { onPoiClick(punto) },
                onOpenMaps = { onOpenMaps(punto) },
                onToggleAudio = { onToggleAudio(punto) }
            )
        }
    }
}

@Composable
private fun ExplorationListCard(
    punto: PuntoInteres,
    driveMin: Int,
    isAudioPlaying: Boolean,
    onClick: () -> Unit,
    onOpenMaps: () -> Unit,
    onToggleAudio: () -> Unit
) {
    CeramicStampCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StampMonoBadge(
                text = if (driveMin == 0) "EN TALAVERA" else "A $driveMin MIN",
                style = if (driveMin == 0) StampBadgeStyle.COPPER_GREEN else StampBadgeStyle.ENAMEL_YELLOW
            )
            StampMonoBadge(
                text = punto.duracionRuta,
                style = StampBadgeStyle.NEUTRAL
            )
            StampMonoBadge(
                text = punto.experienceType.label,
                style = StampBadgeStyle.COBALT
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = punto.imageRes,
                contentDescription = punto.titulo,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(88.dp)
                    .clip(TuveraShapes.small)
                    .border(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline, TuveraShapes.small)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = punto.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${punto.zona.label} · ${punto.municipio}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = punto.descripcion,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onToggleAudio,
                shape = CircleShape,
                color = if (isAudioPlaying) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isAudioPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(R.string.btn_audio_guide)
                    )
                }
            }
            Surface(
                onClick = onOpenMaps,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Directions,
                        contentDescription = stringResource(R.string.btn_directions)
                    )
                }
            }
            Button(
                onClick = onClick,
                shape = PillShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
            ) {
                Text(
                    text = "Ver ficha completa",
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun PoiMapCarousel(
    puntos: List<PuntoInteres>,
    onPoiClick: (PuntoInteres) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(puntos, key = { it.id }) { punto ->
            val driveMin = estimateDriveMinutesFromTalavera(punto)
            CeramicStampCard(
                onClick = { onPoiClick(punto) },
                contentPadding = PaddingValues(10.dp),
                modifier = Modifier.width(248.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = punto.imageRes,
                        contentDescription = punto.titulo,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(68.dp)
                            .clip(TuveraShapes.small)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = punto.titulo,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        val distanceLabel = if (driveMin == 0) "Talavera" else "$driveMin min"
                        Text(
                            text = "$distanceLabel · ${punto.duracionRuta}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "ExplorationList Light", showBackground = true)
@Composable
private fun ExplorationListLightPreview() {
    TuveraTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ExplorationListView(
                puntos = listOf(PuntoInteres.PielagoSanVicente, PuntoInteres.PuenteViejo),
                puntoAudioActivo = null,
                estaReproduciendoAudio = false,
                onPoiClick = {},
                onOpenMaps = {},
                onToggleAudio = {},
                onResetFilters = {}
            )
        }
    }
}

@Preview(
    name = "ExplorationList Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun ExplorationListDarkPreview() {
    TuveraTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ExplorationListView(
                puntos = listOf(PuntoInteres.ViaVerdeJara, PuntoInteres.CastilloOropesa),
                puntoAudioActivo = PuntoInteres.ViaVerdeJara,
                estaReproduciendoAudio = true,
                onPoiClick = {},
                onOpenMaps = {},
                onToggleAudio = {},
                onResetFilters = {}
            )
        }
    }
}
