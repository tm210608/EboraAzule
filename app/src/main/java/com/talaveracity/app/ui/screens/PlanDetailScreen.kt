package com.talaveracity.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.talaveracity.app.R
import com.talaveracity.app.domain.model.CoordenadaGeo
import com.talaveracity.app.domain.model.Plan
import com.talaveracity.app.domain.model.PlanCoste
import com.talaveracity.app.domain.model.PlanMomento
import com.talaveracity.app.domain.model.PlanOrigen
import com.talaveracity.app.domain.model.PlanVibra
import com.talaveracity.app.domain.model.ZonaGuia
import com.talaveracity.app.ui.components.CeramicStampCard
import com.talaveracity.app.ui.theme.CobaltoOutlineWidth
import com.talaveracity.app.ui.theme.PillShape
import com.talaveracity.app.ui.theme.TuveraTheme
import com.talaveracity.app.ui.viewmodel.PlanDetailFeedback
import com.talaveracity.app.ui.viewmodel.PlanDetailUiState
import com.talaveracity.app.ui.viewmodel.PlanDetailViewModel
import com.talaveracity.app.util.IntentUtils
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Ficha completa de un plan en Tuverah ("Cobalto Fanzine").
 */
@Composable
fun PlanDetailScreen(
    planId: String,
    onBack: () -> Unit,
    viewModel: PlanDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var isSpeaking by remember(planId) { mutableStateOf(false) }
    var ttsEngine by remember { mutableStateOf<TextToSpeech?>(null) }

    DisposableEffect(context, planId) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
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
        ttsEngine = engine
        onDispose {
            engine?.stop()
            engine?.shutdown()
            isSpeaking = false
        }
    }

    LaunchedEffect(planId) {
        viewModel.loadPlan(planId)
    }

    val savedMsg = stringResource(R.string.snackbar_plan_saved)
    val removedMsg = stringResource(R.string.snackbar_plan_removed)
    val reminderSetMsg = stringResource(R.string.btn_reminder_set)
    val notifDeniedMsg = "Avisos desactivados. Tu plan sigue guardado en Mis Planes."

    LaunchedEffect(viewModel) {
        viewModel.feedbackEvents.collect { feedback ->
            val msg = when (feedback) {
                PlanDetailFeedback.SAVED -> savedMsg
                PlanDetailFeedback.REMOVED -> removedMsg
                PlanDetailFeedback.REMINDER_SET -> reminderSetMsg
                PlanDetailFeedback.REMINDER_REMOVED -> "Recordatorio quitado."
            }
            snackbarHostState.showSnackbar(msg)
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.toggleReminder()
        } else {
            coroutineScope.launch { snackbarHostState.showSnackbar(notifDeniedMsg) }
        }
    }

    val primaryArgb = MaterialTheme.colorScheme.primary.toArgb()
    val sharePlanText = uiState.plan?.let { plan ->
        stringResource(
            R.string.share_plan_template,
            plan.title,
            "${plan.location} · ${plan.scheduleLabel}"
        )
    }

    PlanDetailContent(
        uiState = uiState,
        isSpeaking = isSpeaking,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onToggleSave = viewModel::toggleSave,
        onShare = {
            val plan = uiState.plan ?: return@PlanDetailContent
            val shareText = sharePlanText ?: plan.title
            IntentUtils.shareContent(context = context, title = plan.title, text = shareText)
        },
        onOpenMaps = {
            val plan = uiState.plan ?: return@PlanDetailContent
            val coords = plan.coordinates
            if (coords != null) {
                IntentUtils.openMapLocation(
                    context = context,
                    latitude = coords.latitude,
                    longitude = coords.longitude,
                    label = plan.title
                )
            } else {
                val query = Uri.encode("${plan.location}, Talavera de la Reina")
                IntentUtils.openWebUrl(context, "https://www.google.com/maps/search/?api=1&query=$query")
            }
        },
        onRemindClick = {
            if (uiState.isReminderSet) {
                viewModel.toggleReminder()
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                viewModel.toggleReminder()
            }
        },
        onToggleAudio = {
            val plan = uiState.plan ?: return@PlanDetailContent
            if (isSpeaking) {
                ttsEngine?.stop()
                isSpeaking = false
            } else {
                val speech = "${plan.title}. ${plan.location}. ${plan.description}"
                ttsEngine?.speak(speech, TextToSpeech.QUEUE_FLUSH, null, "plan_${plan.id}")
                isSpeaking = true
            }
        },
        onOpenSource = {
            val url = uiState.plan?.sourceUrl ?: return@PlanDetailContent
            IntentUtils.openInAppBrowser(
                context = context,
                url = url,
                toolbarColorArgb = primaryArgb
            )
        }
    )
}

@Composable
fun PlanDetailContent(
    uiState: PlanDetailUiState,
    isSpeaking: Boolean,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onToggleSave: () -> Unit,
    onShare: () -> Unit,
    onOpenMaps: () -> Unit,
    onRemindClick: () -> Unit,
    onToggleAudio: () -> Unit,
    onOpenSource: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            PlanDetailTopBar(
                isSaved = uiState.isSaved,
                showActions = uiState.plan != null,
                onBack = onBack,
                onToggleSave = onToggleSave,
                onShare = onShare
            )
        }
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }

            uiState.plan == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CeramicStampCard(contentPadding = PaddingValues(20.dp)) {
                        Text(
                            text = uiState.errorMessage ?: "Plan no disponible.",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onBack,
                            shape = PillShape,
                            border = BorderStroke(CobaltoOutlineWidth, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(text = "Volver a los planes")
                        }
                    }
                }
            }

            else -> {
                val plan = uiState.plan
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .consumeWindowInsets(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(
                            start = 16.dp,
                            end = 16.dp,
                            top = innerPadding.calculateTopPadding() + 6.dp,
                            bottom = innerPadding.calculateBottomPadding() + 28.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    PlanDetailHeroImage(plan = plan)
                    PlanDetailMetadataBlock(plan = plan)
                    PlanDetailEditorialCard(plan = plan, onOpenSource = onOpenSource)
                    PlanDetailActionsDock(
                        isReminderSet = uiState.isReminderSet,
                        isSpeaking = isSpeaking,
                        onOpenMaps = onOpenMaps,
                        onRemindClick = onRemindClick,
                        onToggleAudio = onToggleAudio
                    )
                }
            }
        }
    }
}

private fun previewPlan(): Plan = Plan(
    id = "evergreen_tapeo_plaza_pan",
    title = "Acústico al Atardecer + Cañas en el Puente",
    summary = "Directo acústico junto al río Tajo y terrazas abiertas.",
    description = "La brisa del Tajo al caer la tarde hace del Puente Romano el mejor refugio de Talavera. Guitarras en directo, mesas de madera y cañeo sin prisas.",
    momento = PlanMomento.HOY,
    vibras = setOf(PlanVibra.GRATIS, PlanVibra.CON_COLEGAS, PlanVibra.CULTURA_MUSICA),
    coste = PlanCoste.GRATIS,
    priceLabel = "Gratis",
    location = "Puente Romano, Talavera",
    zona = ZonaGuia.TALAVERA_CIUDAD,
    durationLabel = "2h aprox.",
    scheduleLabel = "HOY · 20:30",
    coordinates = CoordenadaGeo(39.9575, -4.8315),
    sourceName = "Selección Tuverah",
    origen = PlanOrigen.EVERGREEN,
    highlights = listOf(
        "Terraza junto al entarimado de la ribera sur",
        "Vistas directas a las arcadas iluminadas"
    ),
    practicalTip = "Llega 20 minutos antes si quieres pillar mesa mirando al río."
)

@Preview(name = "PlanDetail Light", showBackground = true, heightDp = 920)
@Composable
private fun PlanDetailLightPreview() {
    TuveraTheme(darkTheme = false) {
        PlanDetailContent(
            uiState = PlanDetailUiState(isLoading = false, plan = previewPlan(), isSaved = true),
            isSpeaking = false,
            snackbarHostState = SnackbarHostState(),
            onBack = {}, onToggleSave = {}, onShare = {},
            onOpenMaps = {}, onRemindClick = {}, onToggleAudio = {}, onOpenSource = {}
        )
    }
}

@Preview(
    name = "PlanDetail Dark",
    showBackground = true,
    heightDp = 920,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun PlanDetailDarkPreview() {
    TuveraTheme(darkTheme = true) {
        PlanDetailContent(
            uiState = PlanDetailUiState(
                isLoading = false,
                plan = previewPlan(),
                isReminderSet = true
            ),
            isSpeaking = true,
            snackbarHostState = SnackbarHostState(),
            onBack = {}, onToggleSave = {}, onShare = {},
            onOpenMaps = {}, onRemindClick = {}, onToggleAudio = {}, onOpenSource = {}
        )
    }
}
