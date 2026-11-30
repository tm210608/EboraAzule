package com.talaveracity.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.talaveracity.app.R
import com.talaveracity.app.domain.model.Plan
import com.talaveracity.app.domain.model.PlanCoste
import com.talaveracity.app.ui.components.CeramicStampCard
import com.talaveracity.app.ui.components.StampBadgeStyle
import com.talaveracity.app.ui.components.StampMonoBadge
import com.talaveracity.app.ui.components.TuveraCeramicEmblem
import com.talaveracity.app.ui.theme.AmarilloEsmalte
import com.talaveracity.app.ui.theme.CobaltoOutlineWidth
import com.talaveracity.app.ui.theme.LocalTuveraColors
import com.talaveracity.app.ui.theme.MonoTagStyle
import com.talaveracity.app.ui.theme.OnAmarilloEsmalte
import com.talaveracity.app.ui.theme.PillShape
import com.talaveracity.app.ui.theme.TuveraShapes

@Composable
internal fun PlanDetailTopBar(
    isSaved: Boolean,
    showActions: Boolean,
    onBack: () -> Unit,
    onToggleSave: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircleActionIconButton(Icons.AutoMirrored.Rounded.ArrowBack, "Volver atrás", onBack)
        Surface(
            shape = PillShape,
            color = LocalTuveraColors.current.cardSurface,
            border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TuveraCeramicEmblem(size = 24.dp)
                Text(stringResource(R.string.brand_name).uppercase(), style = MonoTagStyle, color = MaterialTheme.colorScheme.onSurface)
            }
        }
        if (showActions) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CircleActionIconButton(
                    icon = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = stringResource(if (isSaved) R.string.btn_saved else R.string.btn_save),
                    onClick = onToggleSave,
                    highlighted = isSaved
                )
                CircleActionIconButton(Icons.Rounded.Share, stringResource(R.string.btn_share), onShare)
            }
        } else {
            Spacer(modifier = Modifier.width(48.dp))
        }
    }
}

@Composable
private fun CircleActionIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    highlighted: Boolean = false
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (highlighted) AmarilloEsmalte else LocalTuveraColors.current.cardSurface,
        contentColor = if (highlighted) OnAmarilloEsmalte else MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline),
        modifier = Modifier.size(48.dp).semantics { this.contentDescription = contentDescription }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
internal fun PlanDetailHeroImage(plan: Plan, modifier: Modifier = Modifier) {
    val fallbackRes = resolvePlanFallbackDrawable(plan)
    CeramicStampCard(modifier = modifier.fillMaxWidth(), contentPadding = PaddingValues(0.dp)) {
        Box(modifier = Modifier.fillMaxWidth().height(224.dp)) {
            AsyncImage(
                model = resolvePlanImageModel(plan),
                contentDescription = plan.title,
                placeholder = painterResource(fallbackRes),
                error = painterResource(fallbackRes),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StampMonoBadge(text = plan.scheduleLabel, style = StampBadgeStyle.ENAMEL_YELLOW)
                StampMonoBadge(text = if (plan.coste == PlanCoste.GRATIS) "GRATIS" else plan.priceLabel, style = StampBadgeStyle.COBALT)
            }
            StampMonoBadge(text = plan.zona.label, style = StampBadgeStyle.INK, modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PlanDetailMetadataBlock(plan: Plan, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = plan.vibras.joinToString(" · ") { it.label.uppercase() }.ifBlank { plan.momento.label.uppercase() },
            style = MonoTagStyle,
            color = MaterialTheme.colorScheme.tertiary
        )
        Text(text = plan.title, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StampMonoBadge(text = plan.location, style = StampBadgeStyle.COBALT)
            StampMonoBadge(text = plan.durationLabel, style = StampBadgeStyle.NEUTRAL)
            StampMonoBadge(text = plan.momento.label, style = StampBadgeStyle.ENAMEL_YELLOW)
        }
    }
}

@Composable
internal fun PlanDetailEditorialCard(plan: Plan, onOpenSource: () -> Unit, modifier: Modifier = Modifier) {
    CeramicStampCard(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(text = "// CRÓNICA Y PLAN", style = MonoTagStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
            StampMonoBadge(text = plan.sourceName, style = StampBadgeStyle.NEUTRAL)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = plan.description, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)

        if (plan.highlights.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Qué ver y destacar", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                plan.highlights.forEachIndexed { index, item ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                        StampMonoBadge(text = "#${index + 1}", style = StampBadgeStyle.COBALT)
                        Text(item, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        if (plan.practicalTip.isNotBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            Surface(
                shape = TuveraShapes.small,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline)
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Rounded.Lightbulb, null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("CONSEJO PRÁCTICO", style = MonoTagStyle, color = MaterialTheme.colorScheme.tertiary)
                        Text(plan.practicalTip, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

        if (!plan.sourceUrl.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(14.dp))
            OutlinedButton(
                onClick = onOpenSource,
                shape = PillShape,
                border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Abrir cartelera o enlace original")
            }
        }
    }
}

@Composable
internal fun PlanDetailActionsDock(
    isReminderSet: Boolean,
    isSpeaking: Boolean,
    onOpenMaps: () -> Unit,
    onRemindClick: () -> Unit,
    onToggleAudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onOpenMaps,
                shape = PillShape,
                border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline),
                modifier = Modifier.weight(1f).heightIn(min = 50.dp)
            ) {
                Icon(Icons.Rounded.Directions, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.btn_directions), maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onRemindClick,
                shape = PillShape,
                border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isReminderSet) MaterialTheme.colorScheme.tertiary else AmarilloEsmalte,
                    contentColor = if (isReminderSet) MaterialTheme.colorScheme.onTertiary else OnAmarilloEsmalte
                ),
                modifier = Modifier.weight(1f).heightIn(min = 50.dp)
            ) {
                Icon(if (isReminderSet) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(if (isReminderSet) R.string.btn_reminder_set else R.string.btn_remind_me), maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Bold)
            }
        }
        OutlinedButton(
            onClick = onToggleAudio,
            shape = PillShape,
            border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
        ) {
            Icon(if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (isSpeaking) "DETENER AUDIO-GUÍA" else stringResource(R.string.btn_audio_guide).uppercase(), style = MonoTagStyle)
        }
    }
}
