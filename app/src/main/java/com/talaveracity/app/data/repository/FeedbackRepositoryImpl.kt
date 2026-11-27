package com.talaveracity.app.data.repository

import com.talaveracity.app.data.remote.GoogleFormsConfig
import com.talaveracity.app.data.remote.GoogleFormsFeedbackApi
import com.talaveracity.app.domain.model.FeedbackSubmission
import com.talaveracity.app.domain.repository.FeedbackRepository
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class FeedbackRepositoryImpl @Inject constructor(
    private val api: GoogleFormsFeedbackApi
) : FeedbackRepository {

    override suspend fun submitFeedback(submission: FeedbackSubmission): Result<Unit> {
        if (!GoogleFormsConfig.isConfigured()) {
            return Result.failure(
                IllegalStateException("Formulario de Google aún no configurado. Añade tu FORM_ID en GoogleFormsConfig.kt.")
            )
        }
        return try {
            val aliasFinal = submission.alias.trim().ifBlank { "Anónimo" }
            val fields = mapOf(
                GoogleFormsConfig.ENTRY_CATEGORY to submission.category.label,
                GoogleFormsConfig.ENTRY_COMARCA to submission.comarca.label,
                GoogleFormsConfig.ENTRY_MESSAGE to "${submission.message.trim()} [v${submission.appVersion}]",
                GoogleFormsConfig.ENTRY_ALIAS to aliasFinal
            )
            val response = api.submitForm(GoogleFormsConfig.FORM_ID, fields)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(IllegalStateException("Error al enviar (${response.code()}). Inténtalo de nuevo."))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException("Sin conexión o error de red. Tu texto se ha conservado para reintentar.", e)
            )
        }
    }
}
