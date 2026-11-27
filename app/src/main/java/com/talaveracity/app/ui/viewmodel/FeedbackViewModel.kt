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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class FeedbackUiState(
    val selectedCategory: FeedbackCategory = FeedbackCategory.ERROR_MEJORA,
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

    private val _uiState = MutableStateFlow(
        FeedbackUiState(
            message = savedStateHandle.get<String>(KEY_MESSAGE).orEmpty(),
            alias = savedStateHandle.get<String>(KEY_ALIAS).orEmpty()
        )
    )
    val uiState: StateFlow<FeedbackUiState> = _uiState.asStateFlow()

    fun selectCategory(category: FeedbackCategory) {
        _uiState.update { it.copy(selectedCategory = category, errorMessage = null) }
    }

    fun selectComarca(comarca: FeedbackComarca) {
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

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, submitSuccess = false) }
            val result = repository.submitFeedback(
                FeedbackSubmission(
                    category = current.selectedCategory,
                    comarca = current.selectedComarca,
                    message = current.message,
                    alias = current.alias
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
                            errorMessage = error.message ?: "No se pudo enviar la sugerencia."
                        )
                    }
                }
            )
        }
    }

    fun dismissStatus() {
        _uiState.update { it.copy(submitSuccess = false, errorMessage = null) }
    }

    private companion object {
        const val KEY_MESSAGE = "feedback_message"
        const val KEY_ALIAS = "feedback_alias"
    }
}
