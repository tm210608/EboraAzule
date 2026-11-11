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
 * Posibles destinos del flujo de arranque inicial.
 */
enum class StartupDestination {
    WELCOME,
    HOME,
    MAP
}

@Immutable
data class StartupUiState(
    val resolvedDestination: StartupDestination? = null,
    val isFinishingOnboarding: Boolean = false
)

/**
 * ViewModel responsable del arranque rápido (< 500 ms) y del onboarding de primer uso.
 * Lee [SettingsDataStore.isFirstRun] en paralelo con el retardo mínimo visual y provee
 * fallback seguro a portada si DataStore falla o excede el timeout.
 */
@HiltViewModel
class StartupViewModel @Inject constructor(
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    companion object {
        const val MIN_SPLASH_DURATION_MS = 450L
        const val DATASTORE_TIMEOUT_MS = 1_500L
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

    /**
     * Marca la bienvenida de primer uso como completada antes de navegar
     * al destino elegido (portada o mapa).
     */
    fun completeOnboarding(goToMap: Boolean) {
        if (_uiState.value.isFinishingOnboarding) return
        _uiState.update { it.copy(isFinishingOnboarding = true) }

        viewModelScope.launch {
            withContext(NonCancellable) {
                runCatching { settingsDataStore.setFirstRunCompleted() }
            }
            val destination = if (goToMap) StartupDestination.MAP else StartupDestination.HOME
            _navigationEvents.send(destination)
        }
    }
}
