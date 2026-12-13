package com.talaveracity.app.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.talaveracity.app.R
import com.talaveracity.app.ui.theme.AmarilloEsmalte
import com.talaveracity.app.ui.theme.CobaltoHairlineWidth
import com.talaveracity.app.ui.theme.LocalTuveraColors
import com.talaveracity.app.ui.theme.MonoTagStyle
import com.talaveracity.app.ui.theme.TuveraShapes
import com.talaveracity.app.ui.theme.TuveraTheme

/**
 * Cabecera oficial de Tuverah ("Cobalto Fanzine"):
 * emblema cerámico "T" + wordmark Tuverah a la izquierda (pulsable para reset/inicio)
 * y acciones locales sin cuenta a la derecha (búsqueda, cambio de tema y Buzón Local).
 * Sin avatares, perfil ni login.
 */
@Composable
fun BrandTopBar(
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    isOffline: Boolean = false,
    isDarkTheme: Boolean = LocalTuveraColors.current.isDark,
    windowInsets: WindowInsets = WindowInsets.statusBars,
    onLogoClick: (() -> Unit)? = null,
    onSearchClick: (() -> Unit)? = null,
    onThemeToggleClick: (() -> Unit)? = null,
    onInboxClick: (() -> Unit)? = null
) {
    val resolvedTitle = title ?: stringResource(R.string.brand_name)
    val resolvedSubtitle = subtitle.orEmpty()

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(windowInsets)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(TuveraShapes.medium)
                        .then(
                            if (onLogoClick != null) {
                                Modifier.clickable(role = Role.Button, onClick = onLogoClick)
                            } else {
                                Modifier
                            }
                        )
                        .padding(horizontal = 2.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TuveraCeramicEmblem(size = 38.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(verticalArrangement = Arrangement.Center) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = resolvedTitle,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(AmarilloEsmalte)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                            )
                        }
                        if (resolvedSubtitle.isNotBlank()) {
                            Text(
                                text = resolvedSubtitle.uppercase(),
                                style = MonoTagStyle.copy(fontWeight = FontWeight.Normal),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isOffline) {
                        StampMonoBadge(
                            text = stringResource(R.string.topbar_offline_badge),
                            style = StampBadgeStyle.COPPER_GREEN,
                            leadingIcon = Icons.Rounded.CloudOff
                        )
                    }

                    if (onSearchClick != null) {
                        TopBarActionButton(
                            icon = Icons.Rounded.Search,
                            contentDescription = stringResource(R.string.topbar_search_desc),
                            onClick = onSearchClick
                        )
                    }

                    if (onThemeToggleClick != null) {
                        TopBarActionButton(
                            icon = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = stringResource(
                                if (isDarkTheme) {
                                    R.string.topbar_theme_to_light_desc
                                } else {
                                    R.string.topbar_theme_to_dark_desc
                                }
                            ),
                            onClick = onThemeToggleClick
                        )
                    }

                    if (onInboxClick != null) {
                        TopBarActionButton(
                            icon = Icons.Rounded.Campaign,
                            contentDescription = stringResource(R.string.topbar_inbox_desc),
                            onClick = onInboxClick,
                            highlightYellow = true
                        )
                    }
                }
            }

            HorizontalDivider(
                thickness = CobaltoHairlineWidth,
                color = MaterialTheme.colorScheme.outlineVariant
            )
        }
    }
}

@Composable
private fun TopBarActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    highlightYellow: Boolean = false
) {
    val containerColor = if (highlightYellow) {
        AmarilloEsmalte
    } else {
        LocalTuveraColors.current.cardSurface
    }
    val iconTint = if (highlightYellow) {
        LocalTuveraColors.current.onStampYellow
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Surface(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .semantics { this.contentDescription = contentDescription },
        shape = CircleShape,
        color = containerColor,
        contentColor = iconTint,
        border = BorderStroke(
            CobaltoHairlineWidth,
            if (highlightYellow) AmarilloEsmalte else MaterialTheme.colorScheme.outlineVariant
        ),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Preview(name = "BrandTopBar Light", showBackground = true)
@Composable
private fun BrandTopBarLightPreview() {
    TuveraTheme(darkTheme = false) {
        BrandTopBar(
            subtitle = "ZINE CULTURAL • TALAVERA",
            isOffline = false,
            windowInsets = WindowInsets(0),
            onLogoClick = {},
            onSearchClick = {},
            onThemeToggleClick = {},
            onInboxClick = {}
        )
    }
}

@Preview(
    name = "BrandTopBar Dark Offline",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun BrandTopBarDarkPreview() {
    TuveraTheme(darkTheme = true) {
        BrandTopBar(
            subtitle = "TALAVERA Y COMARCA",
            isOffline = true,
            windowInsets = WindowInsets(0),
            onLogoClick = {},
            onSearchClick = {},
            onThemeToggleClick = {},
            onInboxClick = {}
        )
    }
}

@Preview(name = "BrandTopBar FontScale 1.3", showBackground = true, fontScale = 1.3f)
@Composable
private fun BrandTopBarLargeFontPreview() {
    TuveraTheme(darkTheme = false) {
        BrandTopBar(
            subtitle = "TALAVERA Y COMARCA",
            windowInsets = WindowInsets(0),
            onLogoClick = {},
            onSearchClick = {},
            onInboxClick = {}
        )
    }
}
