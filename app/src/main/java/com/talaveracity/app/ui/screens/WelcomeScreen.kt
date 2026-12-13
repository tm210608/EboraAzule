package com.talaveracity.app.ui.screens

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.talaveracity.app.R
import com.talaveracity.app.ui.components.CeramicPillChip
import com.talaveracity.app.ui.components.CeramicStampCard
import com.talaveracity.app.ui.components.SegmentedFanzineToggle
import com.talaveracity.app.ui.components.StampBadgeStyle
import com.talaveracity.app.ui.components.StampMonoBadge
import com.talaveracity.app.ui.components.TuveraCeramicEmblem
import com.talaveracity.app.ui.theme.CobaltoOutlineWidth
import com.talaveracity.app.ui.theme.MonoTagStyle
import com.talaveracity.app.ui.theme.PillShape
import com.talaveracity.app.ui.theme.TuveraTheme
import com.talaveracity.app.ui.viewmodel.StartupViewModel

/**
 * Bienvenida exprés de 1 pantalla para Tuverah (solo primera apertura).
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun WelcomeScreen(
    isFinishingOnboarding: Boolean,
    onStartNow: () -> Unit,
    onExploreMap: () -> Unit = {},
    selectedInterests: Set<String> = emptySet(),
    selectedZone: String = StartupViewModel.ZONE_CITY,
    onToggleInterest: (String) -> Unit = {},
    onSelectZone: (String) -> Unit = {},
    onSkip: () -> Unit = onStartNow,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null
) {
    WelcomeContent(
        isFinishingOnboarding = isFinishingOnboarding,
        selectedInterests = selectedInterests,
        selectedZone = selectedZone,
        onToggleInterest = onToggleInterest,
        onSelectZone = onSelectZone,
        onStartNow = onStartNow,
        onSkip = onSkip,
        sharedTransitionScope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope
    )
}

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalLayoutApi::class)
@Composable
fun WelcomeContent(
    isFinishingOnboarding: Boolean,
    selectedInterests: Set<String>,
    selectedZone: String,
    onToggleInterest: (String) -> Unit,
    onSelectZone: (String) -> Unit,
    onStartNow: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null
) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f)
    val emblemModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedElement(rememberSharedContentState(key = "logo_tuvera"), animatedVisibilityScope)
        }
    } else Modifier
    val titleModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedElement(rememberSharedContentState(key = "titulo_tuvera"), animatedVisibilityScope)
        }
    } else Modifier

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding().navigationBarsPadding()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 28.dp.toPx()
            var x = 0f; while (x < size.width) { drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), 1f); x += step }
            var y = 0f; while (y < size.height) { drawLine(gridColor, Offset(0f, y), Offset(size.width, y), 1f); y += step }
        }

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TuveraCeramicEmblem(size = 44.dp, modifier = emblemModifier)
                        Text(stringResource(R.string.brand_name), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground, modifier = titleModifier)
                    }
                    StampMonoBadge(text = "SIN CUENTA", style = StampBadgeStyle.NEUTRAL)
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StampMonoBadge(text = stringResource(R.string.city_name), style = StampBadgeStyle.ENAMEL_YELLOW)
                    Text(stringResource(R.string.welcome_headline), style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
                    Text(stringResource(R.string.welcome_subtitle), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.welcome_interests_question).uppercase(), style = MonoTagStyle, color = MaterialTheme.colorScheme.onSurface)
                        StampMonoBadge(
                            text = "${selectedInterests.size} elegidos",
                            style = if (selectedInterests.isNotEmpty()) StampBadgeStyle.COBALT else StampBadgeStyle.NEUTRAL
                        )
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        StartupViewModel.DEFAULT_INTEREST_OPTIONS.forEach { interest ->
                            val isSelected = interest in selectedInterests
                            CeramicPillChip(
                                label = interest,
                                selected = isSelected,
                                onClick = { onToggleInterest(interest) },
                                leadingIcon = if (isSelected) Icons.Rounded.Check else null
                            )
                        }
                    }
                }

                CeramicStampCard(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.welcome_zone_question).uppercase(), style = MonoTagStyle, color = MaterialTheme.colorScheme.onSurface)
                        Text("Cambia cuando quieras", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SegmentedFanzineToggle(
                        options = StartupViewModel.DEFAULT_ZONE_OPTIONS,
                        selectedOption = selectedZone,
                        onOptionSelected = onSelectZone,
                        labelProvider = { it }
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.tertiary))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("100% PRIVADO · SIN REGISTRO · GUARDADO LOCAL", style = MonoTagStyle, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                }
            }

            Column(modifier = Modifier.fillMaxWidth().padding(top = 18.dp), verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Button(
                    onClick = onStartNow,
                    enabled = !isFinishingOnboarding,
                    shape = PillShape,
                    border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)
                ) {
                    if (isFinishingOnboarding) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                    } else {
                        Text(stringResource(R.string.welcome_cta_primary), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                    }
                }
                TextButton(onClick = onSkip, enabled = !isFinishingOnboarding, shape = PillShape, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(
                        text = stringResource(R.string.welcome_cta_skip),
                        style = MaterialTheme.typography.titleSmall.copy(textDecoration = TextDecoration.Underline, fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Preview(name = "Bienvenida Tuverah Light", showBackground = true, heightDp = 820)
@Composable
private fun WelcomeScreenLightPreview() {
    TuveraTheme(darkTheme = false) {
        WelcomeContent(false, setOf("Conciertos y cultura", "Tapeo y tardeo"), StartupViewModel.ZONE_CITY, {}, {}, {}, {})
    }
}

@Preview(name = "Bienvenida Tuverah Dark", showBackground = true, heightDp = 820, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun WelcomeScreenDarkPreview() {
    TuveraTheme(darkTheme = true) {
        WelcomeContent(false, setOf("Naturaleza y sierra"), StartupViewModel.ZONE_COMARCA, {}, {}, {}, {})
    }
}

@Preview(name = "Bienvenida Tuverah FontScale 1.3", showBackground = true, heightDp = 900, fontScale = 1.3f)
@Composable
private fun WelcomeScreenLargeFontPreview() {
    TuveraTheme(darkTheme = false) {
        WelcomeContent(false, setOf("Conciertos y cultura"), StartupViewModel.ZONE_BOTH, {}, {}, {}, {})
    }
}
