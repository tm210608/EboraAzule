package com.talaveracity.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.talaveracity.app.domain.model.ThemeModePreference
import com.talaveracity.app.domain.model.WeatherSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsDataStore(private val context: Context) {
    private val IS_FIRST_RUN = booleanPreferencesKey("is_first_run")
    private val PREFERRED_INTERESTS = stringSetPreferencesKey("preferred_interests")
    private val PREFERRED_ZONE = stringPreferencesKey("preferred_zone")
    private val THEME_MODE = stringPreferencesKey("theme_mode")

    private val WEATHER_TEMP = intPreferencesKey("weather_cache_temp")
    private val WEATHER_CONDITION = stringPreferencesKey("weather_cache_condition")
    private val WEATHER_OUTDOOR = booleanPreferencesKey("weather_cache_outdoor")
    private val WEATHER_HINT = stringPreferencesKey("weather_cache_hint")
    private val WEATHER_FETCHED_AT = longPreferencesKey("weather_cache_fetched_at")

    private val safeData: Flow<Preferences> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }

    val isFirstRun: Flow<Boolean> = safeData.map { preferences ->
        preferences[IS_FIRST_RUN] ?: true
    }

    val selectedInterests: Flow<Set<String>> = safeData.map { preferences ->
        preferences[PREFERRED_INTERESTS] ?: emptySet()
    }

    val preferredZone: Flow<String> = safeData.map { preferences ->
        preferences[PREFERRED_ZONE].orEmpty()
    }

    val themeMode: Flow<ThemeModePreference> = safeData.map { preferences ->
        val raw = preferences[THEME_MODE]
        if (raw.isNullOrBlank()) {
            ThemeModePreference.SYSTEM
        } else {
            runCatching { ThemeModePreference.valueOf(raw) }.getOrDefault(ThemeModePreference.SYSTEM)
        }
    }

    val cachedWeatherSummary: Flow<WeatherSummary?> = safeData.map { preferences ->
        val temp = preferences[WEATHER_TEMP] ?: return@map null
        val condition = preferences[WEATHER_CONDITION] ?: return@map null
        val fetchedAt = preferences[WEATHER_FETCHED_AT] ?: return@map null
        WeatherSummary(
            temperatureCelsius = temp,
            conditionLabel = condition,
            isOutdoorFriendly = preferences[WEATHER_OUTDOOR] ?: true,
            recommendationHint = preferences[WEATHER_HINT].orEmpty(),
            fetchedAtMillis = fetchedAt
        )
    }

    suspend fun setFirstRunCompleted() {
        context.dataStore.edit { preferences ->
            preferences[IS_FIRST_RUN] = false
        }
    }

    suspend fun setSelectedInterests(interests: Set<String>) {
        context.dataStore.edit { preferences ->
            preferences[PREFERRED_INTERESTS] = interests
        }
    }

    suspend fun setPreferredZone(zone: String) {
        context.dataStore.edit { preferences ->
            preferences[PREFERRED_ZONE] = zone
        }
    }

    suspend fun saveOnboardingPreferences(interests: Set<String>, zone: String) {
        context.dataStore.edit { preferences ->
            preferences[IS_FIRST_RUN] = false
            preferences[PREFERRED_INTERESTS] = interests
            preferences[PREFERRED_ZONE] = zone
        }
    }

    suspend fun setThemeMode(mode: ThemeModePreference) {
        context.dataStore.edit { preferences ->
            preferences[THEME_MODE] = mode.name
        }
    }

    suspend fun saveWeatherSummary(summary: WeatherSummary) {
        context.dataStore.edit { preferences ->
            preferences[WEATHER_TEMP] = summary.temperatureCelsius
            preferences[WEATHER_CONDITION] = summary.conditionLabel
            preferences[WEATHER_OUTDOOR] = summary.isOutdoorFriendly
            preferences[WEATHER_HINT] = summary.recommendationHint
            preferences[WEATHER_FETCHED_AT] = summary.fetchedAtMillis
        }
    }
}
