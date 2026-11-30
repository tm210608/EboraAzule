package com.talaveracity.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.talaveracity.app.R
import com.talaveracity.app.domain.model.CulturalEvent
import com.talaveracity.app.ui.components.CeramicStampCard
import com.talaveracity.app.ui.components.StampBadgeStyle
import com.talaveracity.app.ui.components.StampMonoBadge
import com.talaveracity.app.ui.theme.AmarilloEsmalte
import com.talaveracity.app.ui.theme.CobaltoOutlineWidth
import com.talaveracity.app.ui.theme.MonoTagStyle
import com.talaveracity.app.ui.theme.OnAmarilloEsmalte
import com.talaveracity.app.ui.theme.PillShape
import com.talaveracity.app.ui.theme.TuveraShapes

@Composable
internal fun HoySupportPressBlock(
    headlines: List<CulturalEvent>,
    onEventClick: (String) -> Unit,
    onNavigateToNewsServices: () -> Unit,
    onOpenFeedback: () -> Unit,
    modifier: Modifier = Modifier
) {
    CeramicStampCard(modifier = modifier.fillMaxWidth(), containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.Newspaper, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            StampMonoBadge(text = "PRENSA LOCAL", style = StampBadgeStyle.INK)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(stringResource(R.string.home_press_title), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
        Text(stringResource(R.string.home_press_subtitle), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        if (headlines.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            headlines.take(3).forEachIndexed { index, event ->
                if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(TuveraShapes.small)
                        .clickable { onEventClick(event.id) }
                        .padding(vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text("${event.sourceName.uppercase()} · ${event.date}", style = MonoTagStyle, color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(event.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onNavigateToNewsServices,
                shape = PillShape,
                border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
            ) {
                Text(stringResource(R.string.home_press_cta), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(
                onClick = onOpenFeedback,
                shape = PillShape,
                border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = AmarilloEsmalte, contentColor = OnAmarilloEsmalte),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Icon(Icons.Rounded.Campaign, null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.inbox_card_cta), maxLines = 1)
            }
        }
    }
}

@Composable
internal fun HoyEmptyStateCard(
    searchQuery: String,
    onResetFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isSearchEmpty = searchQuery.isNotBlank()
    CeramicStampCard(modifier = modifier.fillMaxWidth(), containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
        Icon(Icons.Rounded.Explore, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (isSearchEmpty) stringResource(R.string.empty_search_title, searchQuery) else stringResource(R.string.empty_home_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(if (isSearchEmpty) R.string.empty_search_body else R.string.empty_home_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onResetFilters,
            shape = PillShape,
            border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline),
            modifier = Modifier.heightIn(min = 48.dp)
        ) {
            Text(stringResource(if (isSearchEmpty) R.string.empty_search_cta else R.string.empty_home_cta))
        }
    }
}

@Composable
internal fun HoyLoadingSkeleton(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        repeat(2) { idx ->
            CeramicStampCard(
                modifier = Modifier.fillMaxWidth().height(if (idx == 0) 240.dp else 110.dp),
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Box(modifier = Modifier.fillMaxWidth(0.55f).height(18.dp).clip(TuveraShapes.small).background(MaterialTheme.colorScheme.surfaceContainerHighest))
                Spacer(modifier = Modifier.height(10.dp))
                Box(modifier = Modifier.fillMaxWidth(0.85f).height(14.dp).clip(TuveraShapes.small).background(MaterialTheme.colorScheme.surfaceContainer))
            }
        }
    }
}
