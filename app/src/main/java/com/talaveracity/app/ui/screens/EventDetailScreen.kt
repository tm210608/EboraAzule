package com.talaveracity.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.talaveracity.app.R
import com.talaveracity.app.ui.components.GrecaTalavera
import com.talaveracity.app.ui.theme.PillShape
import com.talaveracity.app.ui.viewmodel.EventDetailUiState
import com.talaveracity.app.ui.viewmodel.EventDetailViewModel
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
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    FilledTonalIconButton(
                        onClick = onBack,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
                        )
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Atrás")
                    }
                },
                actions = {
                    val shareFooter = stringResource(R.string.share_footer)
                    if (uiState is EventDetailUiState.Exito) {
                        val estado = uiState as EventDetailUiState.Exito
                        Row(modifier = Modifier.padding(end = 8.dp)) {
                            // Botón de Compartir Noticia
                            FilledTonalIconButton(
                                onClick = {
                                    val shareText = buildString {
                                        append("📰 ${estado.evento.title}\n\n")
                                        append("${estado.evento.description}\n\n")
                                        if (estado.evento.sourceUrl.isNotBlank()) {
                                            append("Leer más en ${estado.evento.sourceName}: ${estado.evento.sourceUrl}\n\n")
                                        }
                                        append(shareFooter)
                                    }
                                    val sendIntent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                        type = "text/plain"
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Compartir noticia"))
                                },
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
                                )
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = "Compartir")
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            // Botón de Guardar en Favoritos
                            FilledTonalIconButton(
                                onClick = { viewModel.conmutarGuardado(estado.evento) },
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
                                )
                            ) {
                                Icon(
                                    imageVector = if (estado.isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = "Guardar",
                                    tint = if (estado.isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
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
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is EventDetailUiState.Exito -> {
                    val evento = estado.evento
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        Box {
                            with(sharedTransitionScope) {
                                AsyncImage(
                                    model = evento.imageUrl,
                                    contentDescription = "Imagen de ${evento.title}",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(340.dp)
                                        .sharedElement(
                                            rememberSharedContentState(key = "image_${evento.id}"),
                                            animatedVisibilityScope = animatedVisibilityScope
                                        ),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Black.copy(alpha = 0.5f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )
                        }

                        GrecaTalavera()

                        Column(modifier = Modifier.padding(24.dp)) {
                            // Metadatos: Medio y Ámbito
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = PillShape,
                                    color = if (evento.categoryTag == "COMARCA") {
                                        MaterialTheme.colorScheme.tertiaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.primaryContainer
                                    }
                                ) {
                                    Text(
                                        text = "${evento.sourceName} • ${evento.category}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (evento.categoryTag == "COMARCA") {
                                            MaterialTheme.colorScheme.onTertiaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = evento.title,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onBackground
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            InfoRow(icon = Icons.Rounded.CalendarToday, text = evento.date)
                            Spacer(modifier = Modifier.height(10.dp))
                            InfoRow(icon = Icons.Rounded.LocationOn, text = evento.location)

                            Spacer(modifier = Modifier.height(24.dp))

                            // Botón de Apertura de Noticia Original en Web
                            if (evento.sourceUrl.isNotBlank()) {
                                Button(
                                    onClick = { IntentUtils.openWebUrl(context, evento.sourceUrl) },
                                    modifier = Modifier.fillMaxWidth().height(52.dp),
                                    shape = PillShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    )
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Leer artículo completo en ${evento.sourceName}",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                            }

                            OutlinedButton(
                                onClick = {
                                    val gmmIntentUri = Uri.parse("geo:0,0?q=${Uri.encode(evento.location)}")
                                    val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri).apply {
                                        setPackage("com.google.android.apps.maps")
                                    }
                                    runCatching { context.startActivity(mapIntent) }.onFailure {
                                        val browserIntent = Intent(
                                            Intent.ACTION_VIEW,
                                            Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(evento.location)}")
                                        )
                                        context.startActivity(browserIntent)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = PillShape
                            ) {
                                Icon(Icons.Rounded.Map, null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Ver ubicación en mapa", fontWeight = FontWeight.Bold)
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 20.dp))

                            ReaderModeToolbar(
                                readingTimeMinutes = evento.readingTimeMinutes,
                                isSpeaking = isSpeaking,
                                onToggleSpeak = {
                                    if (isSpeaking) {
                                        ttsEngine?.stop()
                                        isSpeaking = false
                                    } else {
                                        val speechText = "${evento.title}. ${evento.description}"
                                        ttsEngine?.speak(
                                            speechText,
                                            TextToSpeech.QUEUE_FLUSH,
                                            null,
                                            "news_${evento.id}"
                                        )
                                        isSpeaking = true
                                    }
                                },
                                onDecreaseFont = { fontScale = (fontScale - 0.1f).coerceAtLeast(0.85f) },
                                onIncreaseFont = { fontScale = (fontScale + 0.1f).coerceAtMost(1.4f) },
                                onRemindClick = {
                                    viewModel.programarRecordatorio(evento)
                                    Toast.makeText(
                                        context,
                                        "🔔 Recordatorio activado para ${evento.title}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            Text(
                                text = "Artículo en Modo Lectura",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            val paragraphs = remember(evento.description) {
                                evento.description.split("\n\n").filter { it.isNotBlank() }
                            }
                            paragraphs.forEach { paragraph ->
                                Text(
                                    text = paragraph,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontSize = (17f * fontScale).sp,
                                        lineHeight = (27f * fontScale).sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                            }

                            Spacer(modifier = Modifier.height(innerPadding.calculateBottomPadding() + 40.dp))
                        }
                    }
                }
                is EventDetailUiState.Error -> {
                    EventDetailErrorContent(mensaje = estado.mensaje, onBack = onBack)
                }
            }
        }
    }
}
