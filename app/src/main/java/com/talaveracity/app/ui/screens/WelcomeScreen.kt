package com.talaveracity.app.ui.screens

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.talaveracity.app.R
import com.talaveracity.app.ui.components.GreetingSlot
import com.talaveracity.app.ui.components.TalaGoCeramicEmblem
import com.talaveracity.app.ui.components.resolveGreetingSlot
import com.talaveracity.app.ui.theme.AmarilloAlfareroDark
import com.talaveracity.app.ui.theme.ExpressiveMotion
import com.talaveracity.app.ui.theme.PillShape
import com.talaveracity.app.ui.theme.TalaveraCityTheme
import com.talaveracity.app.ui.theme.TerracotaCoral
import com.talaveracity.app.ui.theme.VerdeTajoMenta
import com.talaveracity.app.ui.theme.VerdeTajoMentaDark
import java.util.Calendar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Pantalla con estado de Bienvenida Bento (solo en primera apertura de TalaGo).
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun WelcomeScreen(
    isFinishingOnboarding: Boolean,
    onStartNow: () -> Unit,
    onExploreMap: () -> Unit,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null
) {
    val hourOfDay = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val greetingSlot = remember(hourOfDay) { resolveGreetingSlot(hourOfDay) }

    WelcomeContent(
        greetingSlot = greetingSlot,
        isFinishingOnboarding = isFinishingOnboarding,
        onStartNow = onStartNow,
        onExploreMap = onExploreMap,
        sharedTransitionScope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope
    )
}

/**
 * Contenido sin estado de la Bienvenida Bento Material 3 Expressive.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun WelcomeContent(
    greetingSlot: GreetingSlot,
    isFinishingOnboarding: Boolean,
    onStartNow: () -> Unit,
    onExploreMap: () -> Unit,
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null
) {
    val isDark = isSystemInDarkTheme()
    val heroScale = remember { Animatable(0.95f) }
    val heroAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            delay(50)
            heroScale.animateTo(1f, animationSpec = ExpressiveMotion.BouncySpring)
        }
        launch {
            heroAlpha.animateTo(1f, animationSpec = tween(durationMillis = 300))
        }
    }

    val emblemModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedElement(
                rememberSharedContentState(key = "logo_talago"),
                animatedVisibilityScope = animatedVisibilityScope
            )
        }
    } else {
        Modifier
    }

    val titleModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedElement(
                rememberSharedContentState(key = "titulo_app"),
                animatedVisibilityScope = animatedVisibilityScope
            )
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TalaGoCeramicEmblem(size = 42.dp, modifier = emblemModifier)
                        Text(
                            text = stringResource(R.string.brand_name),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = titleModifier
                        )
                    }

                    Surface(
                        shape = PillShape,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = "${greetingSlot.emoji} ${stringResource(greetingSlot.greetingRes)}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.welcome_headline),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.welcome_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                WelcomeNewsBentoCard(
                    modifier = Modifier
                        .alpha(heroAlpha.value)
                        .graphicsLayer {
                            scaleX = heroScale.value
                            scaleY = heroScale.value
                        }
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BentoFeatureTile(
                        title = stringResource(R.string.bento_map_title),
                        description = stringResource(R.string.bento_map_desc),
                        icon = Icons.Rounded.Explore,
                        containerColor = if (isDark) {
                            VerdeTajoMenta.copy(alpha = 0.22f)
                        } else {
                            VerdeTajoMenta.copy(alpha = 0.13f)
                        },
                        accentColor = if (isDark) VerdeTajoMentaDark else VerdeTajoMenta,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )

                    BentoFeatureTile(
                        title = stringResource(R.string.bento_offline_title),
                        description = stringResource(R.string.bento_offline_desc),
                        icon = Icons.Rounded.BookmarkAdded,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(
                            alpha = if (isDark) 0.55f else 0.72f
                        ),
                        accentColor = if (isDark) AmarilloAlfareroDark else TerracotaCoral,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }

            WelcomeActionDock(
                isFinishingOnboarding = isFinishingOnboarding,
                onStartNow = onStartNow,
                onExploreMap = onExploreMap
            )
        }
    }
}

@Preview(name = "Bienvenida TalaGo Claro", showBackground = true, heightDp = 820)
@Composable
private fun WelcomeScreenLightPreview() {
    TalaveraCityTheme(darkTheme = false) {
        WelcomeContent(
            greetingSlot = GreetingSlot.MORNING,
            isFinishingOnboarding = false,
            onStartNow = {},
            onExploreMap = {}
        )
    }
}

@Preview(name = "Bienvenida TalaGo Oscuro", showBackground = true, heightDp = 820)
@Composable
private fun WelcomeScreenDarkPreview() {
    TalaveraCityTheme(darkTheme = true) {
        WelcomeContent(
            greetingSlot = GreetingSlot.NIGHT,
            isFinishingOnboarding = false,
            onStartNow = {},
            onExploreMap = {}
        )
    }
}
