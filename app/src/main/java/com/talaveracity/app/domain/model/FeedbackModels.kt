package com.talaveracity.app.domain.model

enum class FeedbackCategory(val label: String) {
    PROPONER_PLAN("Proponer plan o evento"),
    SUGERIR_RUTA("Sugerir ruta o pueblo"),
    DATO_DESACTUALIZADO("Dato desactualizado"),
    ERROR_MEJORA("Error o mejora")
}

enum class FeedbackComarca(val label: String) {
    GENERAL("General"),
    TALAVERA("Talavera"),
    SIERRA_SAN_VICENTE("Sierra de San Vicente"),
    LA_JARA("La Jara"),
    CAMPANA_OROPESA("Campana de Oropesa")
}

data class FeedbackSubmission(
    val category: FeedbackCategory,
    val comarca: FeedbackComarca,
    val message: String,
    val alias: String,
    val appVersion: String = "1.0"
)
