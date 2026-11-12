package com.talaveracity.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.talaveracity.app.R
import com.talaveracity.app.ui.components.GrecaTalavera
import com.talaveracity.app.ui.components.TalaGoAtmosphericBackground
import com.talaveracity.app.ui.components.TalaGoGlassTokens
import com.talaveracity.app.ui.theme.PillShape
import com.talaveracity.app.ui.viewmodel.EventDetailUiState
import com.talaveracity.app.ui.viewmodel.EventDetailViewModel
import com.talaveracity.app.util.ComarcaImageResolver
import com.talaveracity.app.util.IntentUtils
import java.util.Locale

/**
 * Pantalla de lectura detallada de crónicas con atmósfera editorial translúcida ("Atardecer Cerámico").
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

    TalaGoAtmosphericBackground(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { },
                    navigationIcon = {
                        FilledTonalIconButton(
                            onClick = onBack,
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = TalaGoGlassTokens.GlassSurfaceMedium
                            ),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Atrás",
                                tint = TalaGoGlassTokens.TextWarmIvory
                            )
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
                                        containerColor = TalaGoGlassTokens.GlassSurfaceMedium
                                    ),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(Icons.Rounded.Share, "Compartir", tint = TalaGoGlassTokens.TextWarmIvory)
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                FilledTonalIconButton(
                                    onClick = { viewModel.conmutarGuardado(estado.evento) },
                                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                                        containerColor = TalaGoGlassTokens.GlassSurfaceMedium
                                    ),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = if (estado.isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        contentDescription = "Guardar",
                                        tint = if (estado.isSaved) TalaGoGlassTokens.GoldAmberOchre else TalaGoGlassTokens.TextWarmIvory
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
                            color = TalaGoGlassTokens.GoldAmberOchre,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    is EventDetailUiState.Exito -> {
                        val evento = estado.evento
                        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                            Box {
                                with(sharedTransitionScope) {
                                    AsyncImage(
                                        model = ComarcaImageResolver.resolveEventImage(evento),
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
                                        .height(130.dp)
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    Color.Black.copy(alpha = 0.65f),
                                                    Color.Transparent
                                                )
                                            )
                                        )
                                )
                            }

                            GrecaTalavera()

                            // Superficie de lectura translúcida con contraste AAA
                            Surface(
                                shape = RoundedCornerShape(26.dp),
                                color = Color(0xF209121F),
                                border = BorderStroke(1.dp, TalaGoGlassTokens.GlassBorderSubtle),
                                shadowElevation = 10.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Surface(
                                        shape = PillShape,
                                        color = Color(0x33122B4D),
                                        border = BorderStroke(1.dp, TalaGoGlassTokens.GlassBorderAmber)
                                    ) {
                                        Text(
                                            text = "${evento.sourceName.uppercase()} • ${evento.category.uppercase()}",
                                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.6.sp),
                                            fontWeight = FontWeight.ExtraBold,
                                            color = TalaGoGlassTokens.GoldAmberOchre,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Text(
                                        text = evento.title,
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFamily = FontFamily.Serif,
                                            lineHeight = 32.sp
                                        ),
                                        fontWeight = FontWeight.Bold,
                                        color = TalaGoGlassTokens.TextWarmIvory
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    InfoRow(icon = Icons.Rounded.CalendarToday, text = evento.date)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    InfoRow(icon = Icons.Rounded.LocationOn, text = evento.location)

                                    Spacer(modifier = Modifier.height(22.dp))

                                    if (evento.sourceUrl.isNotBlank()) {
                                        Button(
                                            onClick = { IntentUtils.openWebUrl(context, evento.sourceUrl) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(50.dp),
                                            shape = PillShape,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = TalaGoGlassTokens.GoldAmberOchre,
                                                contentColor = Color(0xFF09121F)
                                            )
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Leer crónica original en ${evento.sourceName}",
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(12.dp))
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            val uri = Uri.parse("geo:0,0?q=${Uri.encode(evento.location)}")
                                            val mapIntent = Intent(Intent.ACTION_VIEW, uri)
                                            runCatching { context.startActivity(mapIntent) }.onFailure {
                                                val web = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(evento.location)}"))
                                                context.startActivity(web)
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(46.dp),
                                        shape = PillShape,
                                        border = BorderStroke(1.dp, TalaGoGlassTokens.GlassBorderAmber),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = TalaGoGlassTokens.TextWarmIvory
                                        )
                                    ) {
                                        Icon(Icons.Rounded.Map, null, tint = TalaGoGlassTokens.GoldAmberOchre)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Ver ubicación en mapa", fontWeight = FontWeight.Bold)
                                    }

                                    HorizontalDivider(
                                        modifier = Modifier.padding(vertical = 20.dp),
                                        color = TalaGoGlassTokens.GlassBorderSubtle
                                    )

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
                                                "Recordatorio activado para ${evento.title}",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    )

                                    Spacer(modifier = Modifier.height(18.dp))

                                    Text(
                                        text = "Crónica en Modo Lectura",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = FontFamily.Serif
                                        ),
                                        fontWeight = FontWeight.Bold,
                                        color = TalaGoGlassTokens.GoldAmberOchre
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
                                                lineHeight = (28f * fontScale).sp
                                            ),
                                            color = TalaGoGlassTokens.TextWarmIvory.copy(alpha = 0.92f)
                                        )
                                        Spacer(modifier = Modifier.height(14.dp))
                                    }

                                    Spacer(modifier = Modifier.height(innerPadding.calculateBottomPadding() + 40.dp))
                                }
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
}
