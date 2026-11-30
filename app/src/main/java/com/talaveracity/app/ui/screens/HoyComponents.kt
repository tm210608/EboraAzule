package com.talaveracity.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.talaveracity.app.R
import com.talaveracity.app.domain.model.Plan
import com.talaveracity.app.domain.model.PlanCoste
import com.talaveracity.app.ui.components.CeramicStampCard
import com.talaveracity.app.ui.components.StampBadgeStyle
import com.talaveracity.app.ui.components.StampMonoBadge
import com.talaveracity.app.ui.theme.AmarilloEsmalte
import com.talaveracity.app.ui.theme.CobaltoOutlineWidth
import com.talaveracity.app.ui.theme.MonoTagStyle
import com.talaveracity.app.ui.theme.OnAmarilloEsmalte
import com.talaveracity.app.ui.theme.PillShape
import com.talaveracity.app.ui.theme.TuveraShapes
import com.talaveracity.app.util.ComarcaImageResolver

internal fun resolvePlanImageModel(plan: Plan): Any {
    return plan.imageUrl?.takeIf { it.isNotBlank() }
        ?: plan.localImageRes
        ?: ComarcaImageResolver.resolveZonaToDrawable(plan.zona)
}

internal fun resolvePlanFallbackDrawable(plan: Plan): Int {
    return plan.localImageRes ?: ComarcaImageResolver.resolveZonaToDrawable(plan.zona)
}

@Composable
internal fun HoySectionHeader(
    tag: String,
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = tag.uppercase(), style = MonoTagStyle, color = MaterialTheme.colorScheme.primary)
            Text(text = title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
        }
        if (actionLabel != null && onActionClick != null) {
            OutlinedButton(
                onClick = onActionClick,
                shape = PillShape,
                border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(text = actionLabel, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
internal fun HoyHeroBentoCard(
    plan: Plan,
    isSaved: Boolean,
    onClick: () -> Unit,
    onToggleSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fallbackRes = resolvePlanFallbackDrawable(plan)

    CeramicStampCard(modifier = modifier.fillMaxWidth(), contentPadding = PaddingValues(0.dp), onClick = onClick) {
        Box(modifier = Modifier.fillMaxWidth().height(210.dp)) {
            AsyncImage(
                model = resolvePlanImageModel(plan),
                contentDescription = plan.title,
                placeholder = painterResource(fallbackRes),
                error = painterResource(fallbackRes),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StampMonoBadge(text = plan.scheduleLabel, style = StampBadgeStyle.ENAMEL_YELLOW)
                StampMonoBadge(
                    text = if (plan.coste == PlanCoste.GRATIS) "GRATIS" else plan.priceLabel,
                    style = StampBadgeStyle.COBALT
                )
            }
            Surface(
                modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
                shape = TuveraShapes.small,
                color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f),
                border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.LocationOn, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(13.dp))
                    Text(plan.location, style = MonoTagStyle, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Text(text = plan.title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    onClick = onToggleSave,
                    shape = CircleShape,
                    color = if (isSaved) AmarilloEsmalte else MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = stringResource(if (isSaved) R.string.btn_saved else R.string.btn_save),
                            tint = if (isSaved) OnAmarilloEsmalte else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Text(text = plan.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    plan.vibras.take(2).forEach { vibra -> StampMonoBadge(text = vibra.label, style = StampBadgeStyle.NEUTRAL) }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(R.string.btn_explore_more), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
internal fun HoyComarcaEscapesRow(
    escapes: List<Plan>,
    onPlanClick: (Plan) -> Unit,
    onNavigateToExplorar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        HoySectionHeader(
            tag = "A menos de 30 min",
            title = "Escapadas por la comarca",
            actionLabel = stringResource(R.string.nav_explorar),
            onActionClick = onNavigateToExplorar
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(escapes, key = { it.id }) { plan ->
                val fallbackRes = resolvePlanFallbackDrawable(plan)
                CeramicStampCard(modifier = Modifier.width(236.dp), contentPadding = PaddingValues(0.dp), onClick = { onPlanClick(plan) }) {
                    Box(modifier = Modifier.fillMaxWidth().height(118.dp)) {
                        AsyncImage(
                            model = resolvePlanImageModel(plan),
                            contentDescription = plan.title,
                            placeholder = painterResource(fallbackRes),
                            error = painterResource(fallbackRes),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        StampMonoBadge(text = plan.zona.label, style = StampBadgeStyle.COPPER_GREEN, modifier = Modifier.align(Alignment.TopStart).padding(8.dp))
                    }
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(plan.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text("${plan.durationLabel} · ${plan.priceLabel}", style = MonoTagStyle, color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
internal fun HoyPlanRowCard(
    plan: Plan,
    isSaved: Boolean,
    onClick: () -> Unit,
    onToggleSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fallbackRes = resolvePlanFallbackDrawable(plan)
    CeramicStampCard(modifier = modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp), onClick = onClick) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AsyncImage(
                model = resolvePlanImageModel(plan),
                contentDescription = plan.title,
                placeholder = painterResource(fallbackRes),
                error = painterResource(fallbackRes),
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(82.dp).clip(TuveraShapes.small)
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StampMonoBadge(text = plan.momento.label, style = StampBadgeStyle.ENAMEL_YELLOW)
                    StampMonoBadge(text = if (plan.coste == PlanCoste.GRATIS) "GRATIS" else plan.priceLabel, style = StampBadgeStyle.NEUTRAL)
                }
                Text(plan.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(plan.location, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = onToggleSave, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = stringResource(if (isSaved) R.string.btn_saved else R.string.btn_save),
                    tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
