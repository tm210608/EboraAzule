package com.talaveracity.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.talaveracity.app.R
import com.talaveracity.app.domain.model.DurationBucket
import com.talaveracity.app.domain.model.PlanExperienceType
import com.talaveracity.app.domain.model.PuntoInteres
import com.talaveracity.app.domain.model.ZonaGuia
import com.talaveracity.app.ui.components.CeramicPillChip
import com.talaveracity.app.ui.components.CeramicStampCard
import com.talaveracity.app.ui.components.StampBadgeStyle
import com.talaveracity.app.ui.components.StampMonoBadge
import com.talaveracity.app.ui.theme.CobaltoOutlineWidth
import com.talaveracity.app.ui.theme.LocalTuveraColors
import com.talaveracity.app.ui.theme.MonoTagStyle
import com.talaveracity.app.ui.theme.PillShape
import com.talaveracity.app.ui.theme.TuveraShapes
import com.talaveracity.app.ui.viewmodel.estimateDriveMinutesFromTalavera

private val ZONA_FILTER_ORDER = listOf(
    ZonaGuia.TODAS,
    ZonaGuia.TALAVERA_CIUDAD,
    ZonaGuia.SIERRA_SAN_VICENTE,
    ZonaGuia.LA_JARA,
    ZonaGuia.CAMPANA_OROPESA
)

@Composable
fun ExplorationSearchField(query: String, onQueryChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text("Buscar pueblo, ruta o enclave...", color = MaterialTheme.colorScheme.onSurfaceVariant) },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = stringResource(R.string.topbar_search_desc), tint = MaterialTheme.colorScheme.primary) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.Clear, contentDescription = stringResource(R.string.empty_search_cta))
                }
            }
        },
        singleLine = true,
        shape = PillShape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = LocalTuveraColors.current.cardSurface,
            unfocusedContainerColor = LocalTuveraColors.current.cardSurface,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline
        ),
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp)
    )
}

@Composable
fun ComarcasFilterChips(selectedZona: ZonaGuia, onZonaSelected: (ZonaGuia) -> Unit, modifier: Modifier = Modifier) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        items(ZONA_FILTER_ORDER, key = { it.name }) { zona ->
            CeramicPillChip(
                label = if (zona == ZonaGuia.TALAVERA_CIUDAD) "Talavera" else zona.label,
                selected = zona == selectedZona,
                onClick = { onZonaSelected(zona) }
            )
        }
    }
}

@Composable
fun DurationAndExperienceChips(
    selectedDuration: DurationBucket?,
    selectedExperienceType: PlanExperienceType?,
    onDurationSelected: (DurationBucket) -> Unit,
    onExperienceSelected: (PlanExperienceType) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        items(DurationBucket.entries, key = { "dur_${it.name}" }) { bucket ->
            CeramicPillChip(
                label = bucket.label,
                selected = bucket == selectedDuration,
                onClick = { onDurationSelected(bucket) },
                selectedContainerColor = MaterialTheme.colorScheme.tertiary,
                selectedContentColor = MaterialTheme.colorScheme.onTertiary
            )
        }
        items(PlanExperienceType.entries, key = { "exp_${it.name}" }) { exp ->
            CeramicPillChip(
                label = exp.label,
                selected = exp == selectedExperienceType,
                onClick = { onExperienceSelected(exp) },
                selectedContainerColor = LocalTuveraColors.current.stampYellow,
                selectedContentColor = LocalTuveraColors.current.onStampYellow
            )
        }
    }
}

@Composable
fun LocationPermissionNoticeBanner(onRequestPermission: () -> Unit, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    CeramicStampCard(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.access_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Rounded.Close, contentDescription = "Cerrar aviso")
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onRequestPermission, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.btn_allow_location), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun CompactPoiBottomSheet(
    punto: PuntoInteres,
    suggestedNext: PuntoInteres?,
    estaReproduciendo: Boolean,
    onClose: () -> Unit,
    onToggleAudio: () -> Unit,
    onOpenExternalMaps: () -> Unit,
    onOpenDetail: () -> Unit,
    onShare: () -> Unit,
    onSelectNext: (PuntoInteres) -> Unit,
    modifier: Modifier = Modifier
) {
    val driveMin = estimateDriveMinutesFromTalavera(punto)
    Surface(
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = LocalTuveraColors.current.cardSurface,
        border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
            Box(modifier = Modifier.width(42.dp).height(4.dp).background(MaterialTheme.colorScheme.outline, PillShape).align(Alignment.CenterHorizontally))
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    StampMonoBadge(text = if (driveMin == 0) "EN TALAVERA" else "$driveMin MIN EN COCHE", style = StampBadgeStyle.ENAMEL_YELLOW)
                    StampMonoBadge(text = punto.durationBucket.label, style = StampBadgeStyle.COPPER_GREEN)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onShare, modifier = Modifier.size(48.dp)) { Icon(Icons.Rounded.Share, contentDescription = stringResource(R.string.btn_share)) }
                    IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) { Icon(Icons.Rounded.Close, contentDescription = "Cerrar ficha") }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth().clip(TuveraShapes.medium).clickable(onClick = onOpenDetail),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = punto.imageRes,
                    contentDescription = punto.titulo,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(88.dp).clip(TuveraShapes.small).border(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline, TuveraShapes.small)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(punto.titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text("${punto.zona.label} · ${punto.municipio}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(punto.descripcion, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    onClick = onToggleAudio,
                    shape = CircleShape,
                    color = if (estaReproduciendo) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(if (estaReproduciendo) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = stringResource(R.string.btn_audio_guide))
                    }
                }
                Surface(
                    onClick = onOpenExternalMaps,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Directions, contentDescription = stringResource(R.string.btn_directions)) }
                }
                Button(
                    onClick = onOpenDetail,
                    shape = PillShape,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Text("Ver ficha completa", style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
            if (suggestedNext != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().clip(TuveraShapes.small).clickable { onSelectNext(suggestedNext) }.padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("SIGUIENTE ENCLAVE SUGERIDO", style = MonoTagStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(suggestedNext.titulo, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                }
            }
        }
    }
}
