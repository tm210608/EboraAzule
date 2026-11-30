package com.talaveracity.app.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface Route : NavKey {
    @Serializable
    data object Splash : Route

    @Serializable
    data object Welcome : Route

    @Serializable
    data object Hoy : Route

    @Serializable
    data object Explorar : Route

    @Serializable
    data object ActualidadServicios : Route

    @Serializable
    data object MisPlanes : Route

    @Serializable
    data class PlanDetail(val planId: String) : Route

    @Serializable
    data class EventDetail(val eventId: String) : Route

    @Serializable
    data class PoiDetail(val poiId: String) : Route

    @Serializable
    data object Feedback : Route
}
