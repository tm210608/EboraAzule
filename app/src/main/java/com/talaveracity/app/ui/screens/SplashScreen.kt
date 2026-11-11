package com.talaveracity.app.ui.screens

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.talaveracity.app.R
import com.talaveracity.app.ui.components.TalaGoCeramicEmblem
import com.talaveracity.app.ui.theme.ExpressiveMotion
import com.talaveracity.app.ui.theme.PillShape
import com.talaveracity.app.ui.theme.TalaveraCityTheme
import com.talaveracity.app.ui.viewmodel.StartupDestination
import kotlinx.coroutines.launch

/**
 * Contenedor con estado del arranque breve (< 500 ms) de TalaGo.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SplashScreen(
    resolvedDestination: StartupDestination?,
    onDestinationResolved: (StartupDestination) -> Unit,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null
) {
    var hasDispatched by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(resolvedDestination) {
        if (resolvedDestination != null && !hasDispatched) {
            hasDispatched = true
            onDestinationResolved(resolvedDestination)
        }
    }

    SplashContent(
        sharedTransitionScope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope
    )
}

/**
 * Contenido visual sin estado del arranque expresivo de TalaGo.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SplashContent(
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null
) {
    val scale = remember { Animatable(0.84f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            scale.animateTo(
                targetValue = 1f,
                animationSpec = ExpressiveMotion.BouncySpring
            )
        }
        launch {
            alpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 260)
            )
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
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .statusBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .scale(scale.value)
                .alpha(alpha.value)
                .padding(horizontal = 32.dp)
        ) {
            TalaGoCeramicEmblem(
                size = 108.dp,
                modifier = emblemModifier
            )

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = stringResource(R.string.brand_name),
                style = MaterialTheme.typography.displayMedium.copy(
                    letterSpacing = 1.sp
                ),
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Black,
                modifier = titleModifier
            )

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = PillShape,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
            ) {
                Text(
                    text = stringResource(R.string.city_name),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Preview(name = "Splash TalaGo Claro", showBackground = true)
@Composable
private fun SplashScreenLightPreview() {
    TalaveraCityTheme(darkTheme = false) {
        SplashContent()
    }
}

@Preview(name = "Splash TalaGo Oscuro", showBackground = true)
@Composable
private fun SplashScreenDarkPreview() {
    TalaveraCityTheme(darkTheme = true) {
        SplashContent()
    }
}
