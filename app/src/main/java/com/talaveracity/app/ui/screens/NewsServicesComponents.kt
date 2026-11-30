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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.EventNote
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.talaveracity.app.R
import com.talaveracity.app.domain.model.CulturalEvent
import com.talaveracity.app.domain.model.LocalUtilityItem
import com.talaveracity.app.domain.model.NewsCategoryFilter
import com.talaveracity.app.domain.model.UtilityActionType
import com.talaveracity.app.ui.components.CeramicPillChip
import com.talaveracity.app.ui.components.CeramicStampCard
import com.talaveracity.app.ui.components.StampBadgeStyle
import com.talaveracity.app.ui.components.StampMonoBadge
import com.talaveracity.app.ui.theme.CobaltoOutlineWidth
import com.talaveracity.app.ui.theme.LocalTuveraColors
import com.talaveracity.app.ui.theme.MonoTagStyle
import com.talaveracity.app.ui.theme.PillShape
import com.talaveracity.app.ui.theme.TuveraShapes
import com.talaveracity.app.util.ComarcaImageResolver

private val NEWS_FILTER_ITEMS = listOf(
    NewsCategoryFilter.TODO,
    NewsCategoryFilter.TALAVERA,
    NewsCategoryFilter.COMARCA,
    NewsCategoryFilter.DEPORTES,
    NewsCategoryFilter.AGENDA,
    NewsCategoryFilter.OCIO_GASTRO
)

@Composable
fun UtilitiesTalaveraGrid(
    utilities: List<LocalUtilityItem>,
    onUtilityClick: (LocalUtilityItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                Text(stringResource(R.string.utilities_title).uppercase(), style = MonoTagStyle, color = MaterialTheme.colorScheme.onBackground)
            }
            Text("TALAVERA DE LA REINA", style = MonoTagStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        utilities.chunked(2).forEach { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { item -> UtilityGridCard(item = item, onClick = { onUtilityClick(item) }, modifier = Modifier.weight(1f)) }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun UtilityGridCard(item: LocalUtilityItem, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val isFeedback = item.actionType == UtilityActionType.INTERNAL_FEEDBACK
    val containerColor = if (isFeedback) LocalTuveraColors.current.stampYellow else LocalTuveraColors.current.cardSurface
    val titleColor = if (isFeedback) LocalTuveraColors.current.onStampYellow else MaterialTheme.colorScheme.onSurface
    val subtitleColor = if (isFeedback) LocalTuveraColors.current.onStampYellow.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant

    val (badgeText, badgeStyle, icon) = when (item.id) {
        "farmacias_24h" -> Triple("GUARDIAS", StampBadgeStyle.COPPER_GREEN, Icons.Rounded.LocalPharmacy)
        "buses_buho" -> Triple("L-3 / BÚHO", StampBadgeStyle.NEUTRAL, Icons.Rounded.DirectionsBus)
        "agenda_municipal" -> Triple("TEATRO & AVISOS", StampBadgeStyle.NEUTRAL, Icons.AutoMirrored.Rounded.EventNote)
        else -> Triple("COLABORA", StampBadgeStyle.INK, Icons.Rounded.MailOutline)
    }

    CeramicStampCard(
        onClick = onClick,
        containerColor = containerColor,
        contentPadding = PaddingValues(12.dp),
        modifier = modifier.defaultMinSize(minHeight = 132.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = TuveraShapes.small,
                color = if (isFeedback) Color.White else MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = if (isFeedback) LocalTuveraColors.current.onStampYellow else MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            StampMonoBadge(text = badgeText, style = badgeStyle)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = titleColor, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Spacer(modifier = Modifier.height(2.dp))
        Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = subtitleColor, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun NewsSearchField(query: String, onQueryChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text("Buscar en prensa local y comarca...", color = MaterialTheme.colorScheme.onSurfaceVariant) },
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
fun NewsFilterChipsRow(selectedFilter: NewsCategoryFilter, onFilterSelected: (NewsCategoryFilter) -> Unit, modifier: Modifier = Modifier) {
    LazyRow(modifier = modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(NEWS_FILTER_ITEMS, key = { it.name }) { filter ->
            val label = when (filter) {
                NewsCategoryFilter.AGENDA -> "Cultura"
                NewsCategoryFilter.OCIO_GASTRO -> "Gastro"
                else -> filter.label
            }
            CeramicPillChip(
                label = label,
                selected = filter == selectedFilter,
                onClick = { onFilterSelected(filter) },
                selectedContainerColor = MaterialTheme.colorScheme.secondary,
                selectedContentColor = MaterialTheme.colorScheme.onSecondary
            )
        }
    }
}

@Composable
fun FanzineNewsCard(
    article: CulturalEvent,
    isSaved: Boolean,
    onReadInApp: () -> Unit,
    onOpenOriginal: () -> Unit,
    onToggleSave: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    val badgeStyle = when {
        article.sourceName.contains("LOVE", ignoreCase = true) -> StampBadgeStyle.ENAMEL_YELLOW
        article.sourceName.contains("Cover", ignoreCase = true) -> StampBadgeStyle.COPPER_GREEN
        else -> StampBadgeStyle.COBALT
    }

    CeramicStampCard(onClick = onReadInApp, contentPadding = PaddingValues(14.dp), modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            StampMonoBadge(text = article.sourceName.ifBlank { "PRENSA LOCAL" }, style = badgeStyle)
            Text(
                text = "${article.date.ifBlank { "Hoy" }} · ${article.readingTimeMinutes} min lectura",
                style = MonoTagStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(article.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 3, overflow = TextOverflow.Ellipsis)
                if (article.description.isNotBlank()) {
                    Text(article.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            AsyncImage(
                model = ComarcaImageResolver.resolveEventImage(article),
                contentDescription = article.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(74.dp).clip(TuveraShapes.small).border(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline, TuveraShapes.small)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = onToggleSave, modifier = Modifier.size(48.dp)) {
                    Icon(if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, contentDescription = stringResource(R.string.btn_save), tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onShare, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.Share, contentDescription = stringResource(R.string.btn_share), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (article.sourceUrl.isNotBlank()) {
                    IconButton(onClick = onOpenOriginal, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Abrir medio original", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Text(
                text = "Leer en app →",
                style = MonoTagStyle,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clip(TuveraShapes.small).clickable(onClick = onReadInApp).padding(horizontal = 8.dp, vertical = 12.dp)
            )
        }
    }
}

@Composable
fun NewsServicesEmptyCard(isOfflineError: Boolean, onActionClick: () -> Unit, modifier: Modifier = Modifier) {
    CeramicStampCard(modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp), contentPadding = PaddingValues(20.dp)) {
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(if (isOfflineError) stringResource(R.string.offline_banner_title) else "Sin noticias con este filtro", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                text = if (isOfflineError) stringResource(R.string.offline_banner_body) else "Prueba otra categoría o limpia la búsqueda para ver los últimos 15 días.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(onClick = onActionClick, shape = PillShape, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                Text(if (isOfflineError) stringResource(R.string.btn_retry) else "Ver toda la actualidad")
            }
        }
    }
}
