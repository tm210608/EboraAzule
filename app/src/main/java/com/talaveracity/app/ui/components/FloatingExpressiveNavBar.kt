package com.talaveracity.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.talaveracity.app.ui.theme.ExpressiveMotion
import com.talaveracity.app.ui.theme.FloatingBarShape
import com.talaveracity.app.ui.theme.PillShape
import com.talaveracity.app.ui.theme.TalaveraCityTheme

/**
 * Secciones de la Barra Flotante de TalaveraCity.
 * Enfoque exclusivo en información diaria, comarca y lectura personal.
 */
enum class NavSection(
    val label: String,
    val icon: ImageVector,
    val description: String
) {
    HOY(
        label = "Hoy",
        icon = Icons.Rounded.Home,
        description = "Noticias de hoy y agenda de Talavera y Comarca"
    ),
    MAPA(
        label = "Mapa",
        icon = Icons.Rounded.Explore,
        description = "Mapa de Talavera y rutas de la Comarca"
    ),
    GUARDADOS(
        label = "Guardados",
        icon = Icons.Rounded.Bookmark,
        description = "Noticias y planes guardados"
    )
}

/**
 * Barra Flotante de Navegación Material 3 Expressive (Neo-Cerámica Juvenil).
 * Flota sobre el contenido con efecto cápsula, elevación tonal y físicas spring.
 */
@Composable
fun FloatingExpressiveNavBar(
    currentSection: NavSection,
    onSectionSelected: (NavSection) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = FloatingBarShape,
            color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.94f),
            tonalElevation = 6.dp,
            shadowElevation = 8.dp,
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavSection.values().forEach { section ->
                    val isSelected = section == currentSection
                    ExpressiveNavItem(
                        section = section,
                        isSelected = isSelected,
                        onClick = { onSectionSelected(section) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpressiveNavItem(
    section: NavSection,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            Color.Transparent
        },
        animationSpec = ExpressiveMotion.SnappyColorSpring,
        label = "nav_container_color"
    )

    val contentColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = ExpressiveMotion.SnappyColorSpring,
        label = "nav_content_color"
    )

    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        color = containerColor,
        shape = PillShape,
        modifier = modifier
            .height(52.dp)
            .padding(horizontal = 4.dp)
            .clip(PillShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .semantics {
                role = Role.Tab
                contentDescription = "${section.label}: ${section.description}"
            }
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .animateContentSize(animationSpec = ExpressiveMotion.SnappySizeSpring),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = section.icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(22.dp)
            )

            AnimatedVisibility(
                visible = isSelected,
                enter = fadeIn(animationSpec = ExpressiveMotion.SnappySpring) +
                        slideInHorizontally(animationSpec = ExpressiveMotion.SnappyOffsetSpring) { -it / 2 },
                exit = fadeOut(animationSpec = ExpressiveMotion.SnappySpring) +
                        slideOutHorizontally(animationSpec = ExpressiveMotion.SnappyOffsetSpring) { -it / 2 }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = section.label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = contentColor,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Preview(name = "Light Mode", showBackground = true)
@Composable
fun FloatingExpressiveNavBarPreviewLight() {
    TalaveraCityTheme(darkTheme = false) {
        Box(modifier = Modifier.padding(16.dp)) {
            FloatingExpressiveNavBar(
                currentSection = NavSection.HOY,
                onSectionSelected = {}
            )
        }
    }
}

@Preview(name = "Dark Mode", showBackground = true)
@Composable
fun FloatingExpressiveNavBarPreviewDark() {
    TalaveraCityTheme(darkTheme = true) {
        Box(modifier = Modifier.padding(16.dp)) {
            FloatingExpressiveNavBar(
                currentSection = NavSection.MAPA,
                onSectionSelected = {}
            )
        }
    }
}
