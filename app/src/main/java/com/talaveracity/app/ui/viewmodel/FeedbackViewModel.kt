package com.talaveracity.app.ui.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.talaveracity.app.domain.model.FeedbackCategory
import com.talaveracity.app.domain.model.FeedbackComarca
import com.talaveracity.app.domain.model.FeedbackSubmission
import com.talaveracity.app.domain.repository.FeedbackRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class FeedbackUiState(
    val selectedCategory: FeedbackCategory = FeedbackCategory.PROPONER_PLAN,
    val selectedComarca: FeedbackComarca = FeedbackComarca.GENERAL,
    val message: String = "",
    val alias: String = "",
    val isSubmitting: Boolean = false,
    val submitSuccess: Boolean = false,
    val errorMessage: String? = null
) {
    val messageLength: Int get() = message.length
    val isMessageValid: Boolean get() = message.trim().length in 10..500
    val canSubmit: Boolean get() = isMessageValid && !isSubmitting
}

@HiltViewModel
class FeedbackViewModel @Inject constructor(
    private val repository: FeedbackRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(restoreInitialState())
    val uiState: StateFlow<FeedbackUiState> = _uiState.asStateFlow()

    private fun restoreInitialState(): FeedbackUiState {
        val categoryName = savedStateHandle.get<String>(KEY_CATEGORY)
        val comarcaName = savedStateHandle.get<String>(KEY_COMARCA)
        return FeedbackUiState(
            selectedCategory = categoryName?.let { runCatching { FeedbackCategory.valueOf(it) }.getOrNull() }
                ?: FeedbackCategory.PROPONER_PLAN,
            selectedComarca = comarcaName?.let { runCatching { FeedbackComarca.valueOf(it) }.getOrNull() }
                ?: FeedbackComarca.GENERAL,
            message = savedStateHandle.get<String>(KEY_MESSAGE).orEmpty(),
            alias = savedStateHandle.get<String>(KEY_ALIAS).orEmpty()
        )
    }

    fun selectCategory(category: FeedbackCategory) {
        savedStateHandle[KEY_CATEGORY] = category.name
        _uiState.update { it.copy(selectedCategory = category, errorMessage = null) }
    }

    fun selectComarca(comarca: FeedbackComarca) {
        savedStateHandle[KEY_COMARCA] = comarca.name
        _uiState.update { it.copy(selectedComarca = comarca, errorMessage = null) }
    }

    fun onMessageChange(newMessage: String) {
        val clipped = newMessage.take(500)
        savedStateHandle[KEY_MESSAGE] = clipped
        _uiState.update {
            it.copy(message = clipped, errorMessage = null, submitSuccess = false)
        }
    }

    fun onAliasChange(newAlias: String) {
        val clipped = newAlias.take(40)
        savedStateHandle[KEY_ALIAS] = clipped
        _uiState.update { it.copy(alias = clipped, errorMessage = null) }
    }

    fun submit() {
        val current = _uiState.value
        if (!current.canSubmit) return

        // Bloqueamos sincrónicamente antes de lanzar la corrutina para evitar doble envío en clics rápidos.
        _uiState.update { it.copy(isSubmitting = true, errorMessage = null, submitSuccess = false) }

        viewModelScope.launch {
            try {
                val result = repository.submitFeedback(
                    FeedbackSubmission(
                        category = current.selectedCategory,
                        comarca = current.selectedComarca,
                        message = current.message.trim(),
                        alias = current.alias.trim()
                    )
                )
                result.fold(
                    onSuccess = {
                        savedStateHandle[KEY_MESSAGE] = ""
                        _uiState.update {
                            it.copy(
                                message = "",
                                isSubmitting = false,
                                submitSuccess = true,
                                errorMessage = null
                            )
                        }
                    },
                    onFailure = { error ->
                        _uiState.update {
                            it.copy(
                                isSubmitting = false,
                                submitSuccess = false,
                                errorMessage = error.message ?: "No se pudo enviar tu propuesta ahora mismo."
                            )
                        }
                    }
                )
            } catch (e: CancellationException) {
                _uiState.update { it.copy(isSubmitting = false) }
                throw e
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        submitSuccess = false,
                        errorMessage = "Sin conexión. Guarda el texto e inténtalo cuando tengas red."
                    )
                }
            }
        }
    }

    fun dismissStatus() {
        _uiState.update { it.copy(submitSuccess = false, errorMessage = null) }
    }

    private companion object {
        const val KEY_CATEGORY = "feedback_category"
        const val KEY_COMARCA = "feedback_comarca"
        const val KEY_MESSAGE = "feedback_message"
        const val KEY_ALIAS = "feedback_alias"
    }
}
