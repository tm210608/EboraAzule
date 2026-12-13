package com.talaveracity.app.ui.components

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.talaveracity.app.ui.theme.CobaltoOutlineWidth
import com.talaveracity.app.ui.theme.ExpressiveMotion
import com.talaveracity.app.ui.theme.FloatingNavBarShape
import com.talaveracity.app.ui.theme.LocalTuveraColors
import com.talaveracity.app.ui.theme.PillShape
import com.talaveracity.app.ui.theme.TuveraShapes
import com.talaveracity.app.ui.theme.TuveraTheme

/**
 * Las 4 pestañas oficiales de Tuverah ("Cobalto Fanzine").
 */
enum class NavSection(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val description: String
) {
    HOY(
        label = "Hoy",
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        description = "Planes para hoy y este finde en Talavera y comarca"
    ),
    EXPLORAR(
        label = "Explorar",
        selectedIcon = Icons.Rounded.Explore,
        unselectedIcon = Icons.Outlined.Explore,
        description = "Mapa y lista de Talavera, Sierra de San Vicente, La Jara y Campana de Oropesa"
    ),
    ACTUALIDAD(
        label = "Actualidad y Servicios",
        selectedIcon = Icons.Rounded.Newspaper,
        unselectedIcon = Icons.Outlined.Newspaper,
        description = "Prensa local de los últimos 15 días y utilidades ciudadanas"
    ),
    MIS_PLANES(
        label = "Mis Planes",
        selectedIcon = Icons.Rounded.Bookmark,
        unselectedIcon = Icons.Outlined.BookmarkBorder,
        description = "Planes, rutas y lecturas guardadas sin conexión"
    )
}

/**
 * Barra de navegación flotante oscura Cobalto Fanzine anclada en `Scaffold.bottomBar`.
 */
@Composable
fun FloatingExpressiveNavBar(
    currentSection: NavSection,
    onSectionSelected: (NavSection) -> Unit,
    modifier: Modifier = Modifier
) {
    val extraColors = LocalTuveraColors.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = FloatingNavBarShape,
            color = extraColors.floatingNavContainer,
            contentColor = extraColors.onFloatingNavContainer,
            border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline),
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clip(FloatingNavBarShape)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavSection.entries.forEach { section ->
                    FanzineNavItem(
                        section = section,
                        isSelected = section == currentSection,
                        onClick = { onSectionSelected(section) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun FanzineNavItem(
    section: NavSection,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extraColors = LocalTuveraColors.current
    val pillColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = ExpressiveMotion.SnappyColorSpring,
        label = "nav_pill_color"
    )
    val iconColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            extraColors.onFloatingNavContainer.copy(alpha = 0.78f)
        },
        animationSpec = ExpressiveMotion.SnappyColorSpring,
        label = "nav_icon_color"
    )
    val labelColor by animateColorAsState(
        targetValue = if (isSelected) {
            extraColors.onFloatingNavContainer
        } else {
            extraColors.onFloatingNavContainer.copy(alpha = 0.72f)
        },
        animationSpec = ExpressiveMotion.SnappyColorSpring,
        label = "nav_label_color"
    )

    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(TuveraShapes.medium)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 2.dp, vertical = 4.dp)
            .semantics {
                role = Role.Tab
                selected = isSelected
                contentDescription = "${section.label}: ${section.description}"
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .height(30.dp)
                .clip(PillShape)
                .background(pillColor)
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isSelected) section.selectedIcon else section.unselectedIcon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(19.dp)
            )
        }

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = section.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                lineHeight = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            ),
            color = labelColor,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview(name = "Barra Flotante Light", showBackground = true)
@Composable
private fun FloatingExpressiveNavBarLightPreview() {
    TuveraTheme(darkTheme = false) {
        FloatingExpressiveNavBar(
            currentSection = NavSection.HOY,
            onSectionSelected = {}
        )
    }
}

@Preview(
    name = "Barra Flotante Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun FloatingExpressiveNavBarDarkPreview() {
    TuveraTheme(darkTheme = true) {
        FloatingExpressiveNavBar(
            currentSection = NavSection.ACTUALIDAD,
            onSectionSelected = {}
        )
    }
}
