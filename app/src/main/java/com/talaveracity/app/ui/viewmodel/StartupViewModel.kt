package com.talaveracity.app.ui.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.talaveracity.app.data.local.SettingsDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

/**
 * Posibles destinos del flujo de arranque inicial de Tuverah.
 */
enum class StartupDestination {
    WELCOME,
    HOME,
    MAP
}

@Immutable
data class StartupUiState(
    val resolvedDestination: StartupDestination? = null,
    val isFinishingOnboarding: Boolean = false,
    val selectedInterests: Set<String> = emptySet(),
    val selectedZone: String = StartupViewModel.ZONE_CITY
)

/**
 * ViewModel responsable del arranque rápido (< 500 ms) y la bienvenida exprés de Tuverah.
 * Lee [SettingsDataStore.isFirstRun] en paralelo con el retardo mínimo visual y guarda
 * intereses y zona de partida únicamente en local sin cuenta de usuario.
 */
@HiltViewModel
class StartupViewModel @Inject constructor(
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    companion object {
        const val MIN_SPLASH_DURATION_MS = 450L
        const val DATASTORE_TIMEOUT_MS = 1_500L

        const val ZONE_CITY = "Talavera Ciudad"
        const val ZONE_COMARCA = "Comarca"
        const val ZONE_BOTH = "Las dos"

        val DEFAULT_INTEREST_OPTIONS = listOf(
            "Conciertos y cultura",
            "Tapeo y tardeo",
            "Naturaleza y sierra",
            "Pueblos con encanto"
        )

        val DEFAULT_ZONE_OPTIONS = listOf(
            ZONE_CITY,
            ZONE_COMARCA,
            ZONE_BOTH
        )
    }

    private val _uiState = MutableStateFlow(StartupUiState())
    val uiState: StateFlow<StartupUiState> = _uiState.asStateFlow()

    private val _navigationEvents = Channel<StartupDestination>(Channel.BUFFERED)
    val navigationEvents = _navigationEvents.receiveAsFlow()

    init {
        resolveInitialDestination()
    }

    private fun resolveInitialDestination() {
        viewModelScope.launch {
            val minDelayDeferred = async { delay(MIN_SPLASH_DURATION_MS) }
            val isFirstRunDeferred = async {
                withTimeoutOrNull(DATASTORE_TIMEOUT_MS) {
                    settingsDataStore.isFirstRun
                        .catch { emit(false) }
                        .first()
                } ?: false
            }

            minDelayDeferred.await()
            val shouldShowWelcome = isFirstRunDeferred.await()

            _uiState.update {
                it.copy(
                    resolvedDestination = if (shouldShowWelcome) {
                        StartupDestination.WELCOME
                    } else {
                        StartupDestination.HOME
                    }
                )
            }
        }
    }

    fun toggleInterest(interest: String) {
        _uiState.update { state ->
            val updated = if (interest in state.selectedInterests) {
                state.selectedInterests - interest
            } else {
                state.selectedInterests + interest
            }
            state.copy(selectedInterests = updated)
        }
    }

    fun selectZone(zone: String) {
        if (zone.isBlank()) return
        _uiState.update { it.copy(selectedZone = zone) }
    }

    /**
     * Guarda preferencias locales (intereses + zona) y marca el primer uso como completado
     * antes de navegar a portada (`Hoy`) o a `Explorar`.
     */
    fun completeOnboarding(goToMap: Boolean = false) {
        val current = _uiState.value
        if (current.isFinishingOnboarding) return
        _uiState.update { it.copy(isFinishingOnboarding = true) }

        viewModelScope.launch {
            withContext(NonCancellable) {
                runCatching {
                    settingsDataStore.saveOnboardingPreferences(
                        interests = current.selectedInterests,
                        zone = current.selectedZone
                    )
                }
            }
            val destination = if (goToMap) StartupDestination.MAP else StartupDestination.HOME
            _navigationEvents.send(destination)
        }
    }

    /**
     * Salta la bienvenida en un toque entrando directo a `Hoy`.
     */
    fun skipOnboarding() {
        if (_uiState.value.isFinishingOnboarding) return
        _uiState.update { it.copy(isFinishingOnboarding = true) }

        viewModelScope.launch {
            withContext(NonCancellable) {
                runCatching { settingsDataStore.setFirstRunCompleted() }
            }
            _navigationEvents.send(StartupDestination.HOME)
        }
    }
}
