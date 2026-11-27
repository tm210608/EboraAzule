package com.talaveracity.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.talaveracity.app.R
import com.talaveracity.app.ui.viewmodel.EventDetailUiState
import com.talaveracity.app.ui.viewmodel.EventDetailViewModel
import com.talaveracity.app.util.ComarcaImageResolver
import com.talaveracity.app.util.IntentUtils
import java.util.Locale

/**
 * Pantalla de detalle editorial estilo Stitch Chronicle Travel Journal.
 */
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
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale.forLanguageTag("es-ES")
            }
        }
        ttsEngine = engine
        onDispose {
            engine?.stop()
            engine?.shutdown()
        }
    }

    LaunchedEffect(eventId) {
        viewModel.loadEvent(eventId)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    FilledTonalIconButton(
                        onClick = onBack,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.88f),
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Atrás")
                    }
                },
                actions = {
                    val shareFooter = stringResource(R.string.share_footer)
                    if (uiState is EventDetailUiState.Exito) {
                        val estado = uiState as EventDetailUiState.Exito
                        Row(modifier = Modifier.padding(end = 8.dp)) {
                            FilledTonalIconButton(
                                onClick = {
                                    val shareText = "${estado.evento.title}\n\n${estado.evento.description}\n\n${estado.evento.sourceUrl}\n\n$shareFooter"
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                        type = "text/plain"
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Compartir noticia"))
                                },
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.88f),
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = "Compartir")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            FilledTonalIconButton(
                                onClick = { viewModel.conmutarGuardado(estado.evento) },
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.88f),
                                    contentColor = if (estado.isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = if (estado.isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = "Guardar"
                                )
                            }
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
                                    contentDescription = "Imagen de ${evento.title}",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(330.dp)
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
                                ttsEngine?.stop()
                                isSpeaking = false
                            } else {
                                val speechText = "${evento.title}. ${evento.description}"
                                ttsEngine?.speak(speechText, TextToSpeech.QUEUE_FLUSH, null, "news_${evento.id}")
                                isSpeaking = true
                            }
                        },
                        onDecreaseFont = { fontScale = (fontScale - 0.1f).coerceAtLeast(0.85f) },
                        onIncreaseFont = { fontScale = (fontScale + 0.1f).coerceAtMost(1.4f) },
                        onRemindClick = {
                            viewModel.programarRecordatorio(evento)
                            Toast.makeText(context, "Recordatorio activado para ${evento.title}", Toast.LENGTH_SHORT).show()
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
                                val web = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(evento.location)}"))
                                context.startActivity(web)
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
