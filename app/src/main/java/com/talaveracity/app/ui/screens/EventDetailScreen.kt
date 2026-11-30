package com.talaveracity.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.talaveracity.app.R
import com.talaveracity.app.ui.components.CeramicStampCard
import com.talaveracity.app.ui.theme.CobaltoOutlineWidth
import com.talaveracity.app.ui.theme.LocalTuveraColors
import com.talaveracity.app.ui.theme.PillShape
import com.talaveracity.app.ui.theme.TuveraShapes
import com.talaveracity.app.ui.viewmodel.EventDetailUiState
import com.talaveracity.app.ui.viewmodel.EventDetailViewModel
import com.talaveracity.app.util.ComarcaImageResolver
import com.talaveracity.app.util.IntentUtils
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun EventDetailScreen(
    eventId: String,
    viewModel: EventDetailViewModel,
    onBack: () -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var fontScale by rememberSaveable { mutableFloatStateOf(1.0f) }
    var isSpeaking by remember { mutableStateOf(false) }
    var ttsEngine by remember { mutableStateOf<TextToSpeech?>(null) }

    DisposableEffect(context) {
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

    LaunchedEffect(eventId) {
        viewModel.loadEvent(eventId)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    DetailTopCircleButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Atrás",
                        onClick = onBack,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                },
                actions = {
                    if (uiState is EventDetailUiState.Exito) {
                        val estado = uiState as EventDetailUiState.Exito
                        Row(modifier = Modifier.padding(end = 8.dp)) {
                            DetailTopCircleButton(
                                icon = Icons.Rounded.Share,
                                contentDescription = stringResource(R.string.btn_share),
                                onClick = {
                                    val shareText = IntentUtils.formatShareContent(
                                        title = estado.evento.title,
                                        text = estado.evento.description,
                                        url = estado.evento.sourceUrl.takeIf { it.isNotBlank() }
                                    )
                                    IntentUtils.shareContent(
                                        context = context,
                                        title = estado.evento.title,
                                        text = shareText
                                    )
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            DetailTopCircleButton(
                                icon = if (estado.isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = if (estado.isSaved) stringResource(R.string.btn_saved) else stringResource(R.string.btn_save),
                                highlighted = estado.isSaved,
                                onClick = { viewModel.conmutarGuardado(estado.evento) }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            when (val estado = uiState) {
                is EventDetailUiState.Cargando -> {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                is EventDetailUiState.Exito -> {
                    val evento = estado.evento
                    val primaryColorArgb = MaterialTheme.colorScheme.primary.toArgb()
                    EventDetailBody(
                        evento = evento,
                        fontScale = fontScale,
                        isSpeaking = isSpeaking,
                        bottomPadding = innerPadding.calculateBottomPadding(),
                        isLoadingArticle = estado.isLoadingArticle,
                        heroImage = {
                            with(sharedTransitionScope) {
                                AsyncImage(
                                    model = ComarcaImageResolver.resolveEventImage(evento),
                                    contentDescription = evento.title,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(300.dp)
                                        .sharedElement(
                                            rememberSharedContentState(key = "image_${evento.id}"),
                                            animatedVisibilityScope = animatedVisibilityScope
                                        ),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        },
                        onToggleSpeak = {
                            if (isSpeaking) {
                                runCatching { ttsEngine?.stop() }
                                isSpeaking = false
                            } else {
                                val speechText = "${evento.title}. ${evento.description}"
                                runCatching {
                                    ttsEngine?.speak(speechText, TextToSpeech.QUEUE_FLUSH, null, "news_${evento.id}")
                                }
                                isSpeaking = true
                            }
                        },
                        onDecreaseFont = { fontScale = (fontScale - 0.1f).coerceAtLeast(0.85f) },
                        onIncreaseFont = { fontScale = (fontScale + 0.1f).coerceAtMost(1.4f) },
                        onRemindClick = {
                            viewModel.programarRecordatorio(evento)
                            Toast.makeText(context, "Recordatorio puesto para ${evento.title}", Toast.LENGTH_SHORT).show()
                        },
                        onOpenSource = {
                            IntentUtils.openInAppBrowser(
                                context = context,
                                url = evento.sourceUrl,
                                toolbarColorArgb = primaryColorArgb
                            )
                        },
                        onOpenExternalMaps = {
                            val uri = Uri.parse("geo:0,0?q=${Uri.encode(evento.location)}")
                            val mapIntent = Intent(Intent.ACTION_VIEW, uri)
                            runCatching { context.startActivity(mapIntent) }.onFailure {
                                IntentUtils.openWebUrl(
                                    context,
                                    "https://www.google.com/maps/search/?api=1&query=${Uri.encode(evento.location)}"
                                )
                            }
                        }
                    )
                }

                is EventDetailUiState.Error -> {
                    EventDetailErrorContent(mensaje = estado.mensaje, onBack = onBack)
                }
            }
        }
    }
}

@Composable
private fun DetailTopCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (highlighted) LocalTuveraColors.current.stampYellow else LocalTuveraColors.current.cardSurface.copy(alpha = 0.94f),
        contentColor = if (highlighted) LocalTuveraColors.current.onStampYellow else MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline),
        modifier = modifier.size(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(imageVector = icon, contentDescription = contentDescription)
        }
    }
}

@Composable
internal fun ReaderControlsToolbar(
    onDecreaseFont: () -> Unit,
    onIncreaseFont: () -> Unit,
    onRemindClick: () -> Unit
) {
    Surface(
        shape = TuveraShapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Letra:",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FontScalePill(label = "A-", onClick = onDecreaseFont)
                FontScalePill(label = "A+", onClick = onIncreaseFont)
            }
            Surface(
                onClick = onRemindClick,
                shape = CircleShape,
                color = LocalTuveraColors.current.stampYellow,
                contentColor = LocalTuveraColors.current.onStampYellow,
                border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = stringResource(R.string.btn_remind_me),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FontScalePill(label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = LocalTuveraColors.current.cardSurface,
        border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline),
        modifier = Modifier.size(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun EventDetailErrorContent(mensaje: String, onBack: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        CeramicStampCard(contentPadding = PaddingValues(20.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(32.dp)
                )
                Text(
                    text = mensaje,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = onBack,
                    shape = PillShape,
                    border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(text = "Volver atrás")
                }
            }
        }
    }
}
