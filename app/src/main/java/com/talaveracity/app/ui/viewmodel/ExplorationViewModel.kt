package com.talaveracity.app.ui.viewmodel

import android.app.Application
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import com.talaveracity.app.domain.model.CoordenadaGeo
import com.talaveracity.app.domain.model.DurationBucket
import com.talaveracity.app.domain.model.PlanExperienceType
import com.talaveracity.app.domain.model.PuntoInteres
import com.talaveracity.app.domain.model.ZonaGuia
import com.talaveracity.app.domain.model.normalizePlanText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale
import javax.inject.Inject
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

enum class ExplorationViewMode(val label: String) {
    MAPA("Mapa"),
    LISTA("Lista")
}

@Immutable
data class ExploracionUiState(
    val puntoInteresSeleccionado: PuntoInteres? = null,
    val puntoAudioActivo: PuntoInteres? = null,
    val selectedZona: ZonaGuia = ZonaGuia.TODAS,
    val selectedDuration: DurationBucket? = null,
    val selectedExperienceType: PlanExperienceType? = null,
    val searchQuery: String = "",
    val viewMode: ExplorationViewMode = ExplorationViewMode.MAPA,
    val locationPermissionDenied: Boolean = false,
    val showLocationBanner: Boolean = false,
    val userLocation: CoordenadaGeo? = null,
    val estaReproduciendoAudio: Boolean = false,
    val progresoAudio: Float = 0f
) {
    val puntosFiltrados: List<PuntoInteres>
        get() {
            val normalizedQuery = normalizePlanText(searchQuery)
            val queryTokens = if (normalizedQuery.isBlank()) emptyList() else normalizedQuery.split(" ")

            return PuntoInteres.entries.filter { poi ->
                val matchesZona = selectedZona == ZonaGuia.TODAS || poi.zona == selectedZona
                val matchesDuration = selectedDuration == null || poi.durationBucket == selectedDuration
                val matchesExperience = selectedExperienceType == null || poi.experienceType == selectedExperienceType
                val matchesQuery = if (queryTokens.isEmpty()) {
                    true
                } else {
                    val searchable = normalizePlanText(
                        "${poi.titulo} ${poi.municipio} ${poi.zona.label} ${poi.descripcion} ${poi.experienceType.label}"
                    )
                    queryTokens.all { token -> searchable.contains(token) }
                }
                matchesZona && matchesDuration && matchesExperience && matchesQuery
            }
        }
}

@HiltViewModel
class ExplorationViewModel @Inject constructor(
    application: Application,
    private val savedStateHandle: SavedStateHandle
) : AndroidViewModel(application), TextToSpeech.OnInitListener {

    constructor(application: Application) : this(application, SavedStateHandle())

    private val _uiState = MutableStateFlow(restoreInitialState())
    val uiState: StateFlow<ExploracionUiState> = _uiState.asStateFlow()

    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    init {
        tts = runCatching { TextToSpeech(application.applicationContext, this) }.getOrNull()
    }

    private fun restoreInitialState(): ExploracionUiState {
        val zonaName = savedStateHandle.get<String>(KEY_ZONA)
        val durationName = savedStateHandle.get<String>(KEY_DURATION)
        val experienceName = savedStateHandle.get<String>(KEY_EXPERIENCE)
        val modeName = savedStateHandle.get<String>(KEY_VIEW_MODE)
        val query = savedStateHandle.get<String>(KEY_SEARCH).orEmpty()

        return ExploracionUiState(
            selectedZona = zonaName?.let { runCatching { ZonaGuia.valueOf(it) }.getOrNull() } ?: ZonaGuia.TODAS,
            selectedDuration = durationName?.let { runCatching { DurationBucket.valueOf(it) }.getOrNull() },
            selectedExperienceType = experienceName?.let { runCatching { PlanExperienceType.valueOf(it) }.getOrNull() },
            viewMode = modeName?.let { runCatching { ExplorationViewMode.valueOf(it) }.getOrNull() } ?: ExplorationViewMode.MAPA,
            searchQuery = query
        )
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.forLanguageTag("es-ES"))
            if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                isTtsReady = true
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _uiState.update { it.copy(estaReproduciendoAudio = true, progresoAudio = 0.25f) }
                    }

                    override fun onDone(utteranceId: String?) {
                        _uiState.update { it.copy(estaReproduciendoAudio = false, progresoAudio = 1f) }
                    }

                    @Deprecated("Deprecated in Java")
                    @Suppress("OVERRIDE_DEPRECATION")
                    override fun onError(utteranceId: String?) {
                        _uiState.update { it.copy(estaReproduciendoAudio = false) }
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        _uiState.update { it.copy(estaReproduciendoAudio = false) }
                    }
                })
            }
        }
    }

    fun cambiarVista(mode: ExplorationViewMode) {
        savedStateHandle[KEY_VIEW_MODE] = mode.name
        _uiState.update { it.copy(viewMode = mode) }
    }

    fun seleccionarZona(zona: ZonaGuia) {
        savedStateHandle[KEY_ZONA] = zona.name
        _uiState.update { it.copy(selectedZona = zona) }
    }

    fun seleccionarDuracion(duration: DurationBucket?) {
        val next = if (_uiState.value.selectedDuration == duration) null else duration
        savedStateHandle[KEY_DURATION] = next?.name
        _uiState.update { it.copy(selectedDuration = next) }
    }

    fun seleccionarExperiencia(type: PlanExperienceType?) {
        val next = if (_uiState.value.selectedExperienceType == type) null else type
        savedStateHandle[KEY_EXPERIENCE] = next?.name
        _uiState.update { it.copy(selectedExperienceType = next) }
    }

    fun actualizarBusqueda(query: String) {
        savedStateHandle[KEY_SEARCH] = query
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun resetFiltros() {
        savedStateHandle[KEY_ZONA] = ZonaGuia.TODAS.name
        savedStateHandle[KEY_DURATION] = null
        savedStateHandle[KEY_EXPERIENCE] = null
        savedStateHandle[KEY_SEARCH] = ""
        _uiState.update {
            it.copy(
                selectedZona = ZonaGuia.TODAS,
                selectedDuration = null,
                selectedExperienceType = null,
                searchQuery = "",
                puntoInteresSeleccionado = null
            )
        }
    }

    fun onLocationPermissionResult(granted: Boolean, location: CoordenadaGeo? = null) {
        if (granted) {
            val nearest = location?.let { userCoords ->
                _uiState.value.puntosFiltrados.minByOrNull { poi ->
                    haversineKm(userCoords, poi.coords)
                }
            }
            _uiState.update {
                it.copy(
                    locationPermissionDenied = false,
                    showLocationBanner = false,
                    userLocation = location,
                    puntoInteresSeleccionado = nearest ?: it.puntoInteresSeleccionado
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    locationPermissionDenied = true,
                    showLocationBanner = true
                )
            }
        }
    }

    fun dismissLocationBanner() {
        _uiState.update { it.copy(showLocationBanner = false) }
    }

    fun seleccionarPuntoInteres(punto: PuntoInteres?) {
        if (punto == null) {
            minimizarFichaPoi()
            return
        }
        val cambiandoDePunto = _uiState.value.puntoAudioActivo != null &&
            _uiState.value.puntoAudioActivo != punto
        if (cambiandoDePunto) {
            detenerAudio()
        }
        _uiState.update {
            it.copy(puntoInteresSeleccionado = punto)
        }
    }

    fun minimizarFichaPoi() {
        _uiState.update {
            it.copy(puntoInteresSeleccionado = null)
        }
    }

    fun conmutarAudio() {
        val actual = _uiState.value.estaReproduciendoAudio
        val punto = _uiState.value.puntoInteresSeleccionado
            ?: _uiState.value.puntoAudioActivo
            ?: return

        if (actual) {
            detenerAudio()
        } else {
            reproducirAudio(punto)
        }
    }

    private fun reproducirAudio(punto: PuntoInteres) {
        _uiState.update {
            it.copy(
                puntoAudioActivo = punto,
                estaReproduciendoAudio = true,
                progresoAudio = 0.35f
            )
        }
        if (isTtsReady && tts != null) {
            val speechText = "${punto.titulo}, ${punto.municipio}. ${punto.descripcion}"
            tts?.speak(speechText, TextToSpeech.QUEUE_FLUSH, null, punto.id)
        }
    }

    fun detenerAudio() {
        if (isTtsReady && tts != null) {
            runCatching { tts?.stop() }
        }
        _uiState.update {
            it.copy(
                puntoAudioActivo = null,
                estaReproduciendoAudio = false,
                progresoAudio = 0f
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        detenerAudio()
        runCatching { tts?.shutdown() }
        tts = null
    }

    private companion object {
        const val KEY_ZONA = "explore_zona"
        const val KEY_DURATION = "explore_duration"
        const val KEY_EXPERIENCE = "explore_experience"
        const val KEY_VIEW_MODE = "explore_view_mode"
        const val KEY_SEARCH = "explore_search"
    }
}

private val TALAVERA_CENTER = CoordenadaGeo(39.9583, -4.8322)

fun estimateDriveMinutesFromTalavera(punto: PuntoInteres): Int {
    if (punto.zona == ZonaGuia.TALAVERA_CIUDAD) return 0
    val km = haversineKm(TALAVERA_CENTER, punto.coords)
    return (km * 1.45).roundToInt().coerceAtLeast(10)
}

fun suggestedNextPoi(current: PuntoInteres, pool: List<PuntoInteres>): PuntoInteres? {
    if (pool.size <= 1) return null
    val idx = pool.indexOfFirst { it.id == current.id }
    return if (idx in pool.indices) {
        pool[(idx + 1) % pool.size]
    } else {
        pool.firstOrNull { it.id != current.id }
    }
}

private fun haversineKm(a: CoordenadaGeo, b: CoordenadaGeo): Double {
    val r = 6371.0
    val dLat = Math.toRadians(b.latitude - a.latitude)
    val dLon = Math.toRadians(b.longitude - a.longitude)
    val lat1 = Math.toRadians(a.latitude)
    val lat2 = Math.toRadians(b.latitude)
    val sinDLat = sin(dLat / 2)
    val sinDLon = sin(dLon / 2)
    val c = 2 * atan2(
        sqrt(sinDLat * sinDLat + cos(lat1) * cos(lat2) * sinDLon * sinDLon),
        sqrt(1 - (sinDLat * sinDLat + cos(lat1) * cos(lat2) * sinDLon * sinDLon))
    )
    return r * c
}
