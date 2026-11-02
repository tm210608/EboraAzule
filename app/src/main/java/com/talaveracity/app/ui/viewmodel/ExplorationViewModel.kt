package com.talaveracity.app.ui.viewmodel

import android.app.Application
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.talaveracity.app.domain.model.PuntoInteres
import com.talaveracity.app.domain.model.ZonaGuia
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale
import javax.inject.Inject

data class ExploracionUiState(
    val puntoInteresSeleccionado: PuntoInteres? = null,
    val puntoAudioActivo: PuntoInteres? = null,
    val selectedZona: ZonaGuia = ZonaGuia.TODAS,
    val estaReproduciendoAudio: Boolean = false,
    val progresoAudio: Float = 0f
) {
    val puntosFiltrados: List<PuntoInteres>
        get() = when (selectedZona) {
            ZonaGuia.TODAS -> PuntoInteres.values().toList()
            else -> PuntoInteres.values().filter { it.zona == selectedZona }
        }
}

@HiltViewModel
class ExplorationViewModel @Inject constructor(
    application: Application
) : AndroidViewModel(application), TextToSpeech.OnInitListener {

    private val _uiState = MutableStateFlow(ExploracionUiState())
    val uiState: StateFlow<ExploracionUiState> = _uiState.asStateFlow()

    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    init {
        tts = TextToSpeech(application.applicationContext, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.forLanguageTag("es-ES"))
            if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                isTtsReady = true
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _uiState.update { it.copy(estaReproduciendoAudio = true, progresoAudio = 0.2f) }
                    }

                    override fun onDone(utteranceId: String?) {
                        _uiState.update { it.copy(estaReproduciendoAudio = false, progresoAudio = 1f) }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _uiState.update { it.copy(estaReproduciendoAudio = false) }
                    }
                })
            }
        }
    }

    fun seleccionarZona(zona: ZonaGuia) {
        _uiState.update { it.copy(selectedZona = zona) }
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
            tts?.stop()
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
        tts?.shutdown()
        tts = null
    }
}
