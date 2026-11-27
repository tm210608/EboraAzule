package com.talaveracity.app.data.remote

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.FieldMap
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * Configuración de Google Forms para recibir sugerencias en Google Sheets.
 */
object GoogleFormsConfig {
    const val FORM_ID = "1FAIpQLSdarYs8NBY9CDn1BDIPxJBFhjaEWNB9YtBEfMa78QOHzKk0YQ"
    const val ENTRY_CATEGORY = "entry.1205704673"
    const val ENTRY_COMARCA = "entry.679788256"
    const val ENTRY_MESSAGE = "entry.784976071"
    const val ENTRY_ALIAS = "entry.1765696029"

    fun isConfigured(): Boolean = FORM_ID.isNotBlank() && !FORM_ID.startsWith("REEMPLAZAR")
}

interface GoogleFormsFeedbackApi {
    @FormUrlEncoded
    @POST("forms/d/e/{formId}/formResponse")
    suspend fun submitForm(
        @Path("formId") formId: String,
        @FieldMap fields: Map<String, String>
    ): Response<ResponseBody>
}
