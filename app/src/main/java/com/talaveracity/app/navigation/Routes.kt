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
    data object CulturalEvents : Route
    
    @Serializable
    data object Exploration : Route

    @Serializable
    data object SavedNews : Route

    @Serializable
    data class EventDetail(val eventId: String) : Route

    @Serializable
    data class PoiDetail(val poiId: String) : Route

    @Serializable
    data object Feedback : Route
}
