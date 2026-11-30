package com.talaveracity.app.ui.screens

import android.content.res.Configuration
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.talaveracity.app.R
import com.talaveracity.app.domain.model.PuntoInteres
import com.talaveracity.app.domain.model.highlights
import com.talaveracity.app.domain.model.practicalTip
import com.talaveracity.app.ui.components.CeramicStampCard
import com.talaveracity.app.ui.components.StampBadgeStyle
import com.talaveracity.app.ui.components.StampMonoBadge
import com.talaveracity.app.ui.theme.CobaltoOutlineWidth
import com.talaveracity.app.ui.theme.LocalTuveraColors
import com.talaveracity.app.ui.theme.PillShape
import com.talaveracity.app.ui.theme.TuveraShapes
import com.talaveracity.app.ui.theme.TuveraTheme
import com.talaveracity.app.ui.viewmodel.estimateDriveMinutesFromTalavera
import com.talaveracity.app.util.IntentUtils
import java.util.Locale

@Composable
fun PoiDetailScreen(
    poiId: String,
    onBack: () -> Unit,
    onSharePoi: (title: String, text: String) -> Unit,
    onOpenMap: (latitude: Double, longitude: Double, label: String) -> Unit,
    onViewOnMap: () -> Unit = onBack
) {
    val punto = remember(poiId) { PuntoInteres.fromId(poiId) }
    val context = LocalContext.current
    var isSpeaking by remember(poiId) { mutableStateOf(false) }
    var ttsEngine by remember { mutableStateOf<TextToSpeech?>(null) }

    DisposableEffect(context, poiId) {
        var engine: TextToSpeech? = null
        engine = runCatching {
            TextToSpeech(context) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    engine?.language = Locale.forLanguageTag("es-ES")
                    engine?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) { isSpeaking = true }
                        override fun onDone(utteranceId: String?) { isSpeaking = false }
                        @Deprecated("Deprecated in Java")
                        @Suppress("OVERRIDE_DEPRECATION")
                        override fun onError(utteranceId: String?) { isSpeaking = false }
                        override fun onError(utteranceId: String?, errorCode: Int) { isSpeaking = false }
                    })
                }
            }
        }.getOrNull()
        ttsEngine = engine
        onDispose {
            runCatching { engine?.stop() }
            runCatching { engine?.shutdown() }
            isSpeaking = false
        }
    }

    if (punto == null) {
        PoiDetailNotFoundContent(onBack = onBack)
    } else {
        val shareBody = remember(punto) {
            IntentUtils.formatPlanShareText(
                title = punto.titulo,
                zone = "${punto.municipio} · ${punto.zona.label}",
                schedule = punto.duracionRuta
            )
        }
        PoiDetailContent(
            punto = punto,
            isSpeaking = isSpeaking,
            onBack = onBack,
            onToggleAudio = {
                if (isSpeaking) {
                    runCatching { ttsEngine?.stop() }
                    isSpeaking = false
                } else {
                    val speech = "${punto.titulo}, en ${punto.municipio}. ${punto.descripcion}"
                    runCatching {
                        ttsEngine?.speak(speech, TextToSpeech.QUEUE_FLUSH, null, "poi_${punto.id}")
                    }
                    isSpeaking = true
                }
            },
            onOpenMap = { onOpenMap(punto.coords.latitude, punto.coords.longitude, punto.titulo) },
            onSharePoi = { onSharePoi(punto.titulo, shareBody) },
            onViewOnMap = onViewOnMap
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PoiDetailContent(
    punto: PuntoInteres,
    isSpeaking: Boolean,
    onBack: () -> Unit,
    onToggleAudio: () -> Unit,
    onOpenMap: () -> Unit,
    onSharePoi: () -> Unit,
    onViewOnMap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val driveMin = estimateDriveMinutesFromTalavera(punto)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    TopCircleActionButton(
                        onClick = onBack,
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Volver atrás",
                        modifier = Modifier.padding(start = 8.dp)
                    )
                },
                actions = {
                    TopCircleActionButton(
                        onClick = onSharePoi,
                        icon = Icons.Rounded.Share,
                        contentDescription = stringResource(R.string.btn_share),
                        modifier = Modifier.padding(end = 8.dp)
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            ) {
                Image(
                    painter = painterResource(id = punto.imageRes),
                    contentDescription = punto.titulo,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.28f),
                                    Color.Transparent,
                                    MaterialTheme.colorScheme.background.copy(alpha = 0.90f)
                                )
                            )
                        )
                )
            }

            CeramicStampCard(
                shape = TuveraShapes.large,
                contentPadding = PaddingValues(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StampMonoBadge(
                        text = if (driveMin == 0) "EN TALAVERA" else "$driveMin MIN EN COCHE",
                        style = StampBadgeStyle.ENAMEL_YELLOW
                    )
                    StampMonoBadge(text = punto.zona.label, style = StampBadgeStyle.COBALT)
                    StampMonoBadge(text = punto.duracionRuta, style = StampBadgeStyle.COPPER_GREEN)
                    StampMonoBadge(text = punto.costTag.label, style = StampBadgeStyle.NEUTRAL)
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = punto.titulo,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        lineHeight = 30.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${punto.municipio} · ${punto.dificultad}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(14.dp))

                PoiAudioGuidePill(
                    narrador = punto.narrador,
                    isSpeaking = isSpeaking,
                    onToggleAudio = onToggleAudio
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "El plan paso a paso",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = punto.descripcion,
                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 25.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(16.dp))
                PoiHighlightsCard(highlights = punto.highlights)
                Spacer(modifier = Modifier.height(12.dp))
                PoiTipCard(tip = punto.practicalTip)
                Spacer(modifier = Modifier.height(12.dp))
                PoiTechnicalSheetCard(punto = punto)
                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onOpenMap,
                    shape = PillShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Directions, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.btn_directions), fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onSharePoi,
                        shape = PillShape,
                        border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.btn_share),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = onViewOnMap,
                        shape = PillShape,
                        border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Ver en mapa",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(innerPadding.calculateBottomPadding() + 28.dp))
        }
    }
}

@Preview(name = "PoiDetail Light", showBackground = true, heightDp = 820)
@Composable
private fun PoiDetailLightPreview() {
    TuveraTheme(darkTheme = false) {
        PoiDetailContent(
            punto = PuntoInteres.SendaViriatoBayuela,
            isSpeaking = false,
            onBack = {},
            onToggleAudio = {},
            onOpenMap = {},
            onSharePoi = {},
            onViewOnMap = {}
        )
    }
}

@Preview(name = "PoiDetail Dark", showBackground = true, heightDp = 820, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PoiDetailDarkPreview() {
    TuveraTheme(darkTheme = true) {
        PoiDetailContent(
            punto = PuntoInteres.PuenteArzobispoCeramica,
            isSpeaking = true,
            onBack = {},
            onToggleAudio = {},
            onOpenMap = {},
            onSharePoi = {},
            onViewOnMap = {}
        )
    }
}
