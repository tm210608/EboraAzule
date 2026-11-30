package com.talaveracity.app.ui.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.talaveracity.app.domain.model.CulturalEvent
import com.talaveracity.app.domain.model.LocalUtilityItem
import com.talaveracity.app.domain.model.NewsCategoryFilter
import com.talaveracity.app.domain.model.UtilityActionType
import com.talaveracity.app.domain.model.normalizePlanText
import com.talaveracity.app.domain.repository.CulturalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val FIFTEEN_DAYS_MILLIS = 15L * 24L * 60L * 60L * 1000L

@Immutable
data class NewsServicesUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val utilities: List<LocalUtilityItem> = defaultTalaveraUtilities(),
    val allNews: List<CulturalEvent> = emptyList(),
    val savedNewsIds: Set<String> = emptySet(),
    val selectedFilter: NewsCategoryFilter = NewsCategoryFilter.TODO,
    val searchQuery: String = "",
    val isOfflineFallback: Boolean = false,
    val errorMessage: String? = null,
    val referenceNowMillis: Long = System.currentTimeMillis()
) {
    val filteredNews: List<CulturalEvent>
        get() {
            val cutoff = referenceNowMillis - FIFTEEN_DAYS_MILLIS
            var list = if (selectedFilter == NewsCategoryFilter.GUARDADOS) {
                allNews.filter { it.id in savedNewsIds }
            } else {
                allNews.filter { it.publishedTimestamp >= cutoff }
            }

            list = when (selectedFilter) {
                NewsCategoryFilter.TODO -> list
                NewsCategoryFilter.TALAVERA -> list.filter { it.categoryTag.equals("CIUDAD", ignoreCase = true) }
                NewsCategoryFilter.COMARCA -> list.filter { it.categoryTag.equals("COMARCA", ignoreCase = true) }
                NewsCategoryFilter.DEPORTES -> list.filter { it.categoryTag.equals("DEPORTES", ignoreCase = true) }
                NewsCategoryFilter.AGENDA -> list.filter {
                    it.categoryTag.equals("CULTURA", ignoreCase = true) ||
                        it.categoryTag.equals("AGENDA", ignoreCase = true)
                }
                NewsCategoryFilter.OCIO_GASTRO -> list.filter { it.categoryTag.equals("OCIO_GASTRO", ignoreCase = true) }
                NewsCategoryFilter.GUARDADOS -> list
            }

            val normalizedQuery = normalizePlanText(searchQuery)
            if (normalizedQuery.isNotBlank()) {
                val tokens = normalizedQuery.split(" ")
                list = list.filter { item ->
                    val searchable = normalizePlanText(
                        "${item.title} ${item.description} ${item.location} ${item.sourceName}"
                    )
                    tokens.all { token -> searchable.contains(token) }
                }
            }
            return list
        }
}

@HiltViewModel
class NewsServicesViewModel @Inject constructor(
    private val culturalRepository: CulturalRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    constructor(culturalRepository: CulturalRepository) : this(culturalRepository, SavedStateHandle())

    private val _uiState = MutableStateFlow(restoreInitialState())
    val uiState: StateFlow<NewsServicesUiState> = _uiState.asStateFlow()

    init {
        observeSavedNews()
        refreshNews()
    }

    private fun restoreInitialState(): NewsServicesUiState {
        val filterName = savedStateHandle.get<String>(KEY_FILTER)
        val query = savedStateHandle.get<String>(KEY_SEARCH).orEmpty()
        return NewsServicesUiState(
            selectedFilter = filterName?.let { runCatching { NewsCategoryFilter.valueOf(it) }.getOrNull() }
                ?: NewsCategoryFilter.TODO,
            searchQuery = query
        )
    }

    private fun observeSavedNews() {
        viewModelScope.launch {
            culturalRepository.getSavedEvents().collect { saved ->
                val ids = saved.map { it.id }.toSet()
                _uiState.update { it.copy(savedNewsIds = ids) }
            }
        }
    }

    fun refreshNews() {
        viewModelScope.launch {
            _uiState.update { current ->
                current.copy(
                    isLoading = current.allNews.isEmpty(),
                    isRefreshing = current.allNews.isNotEmpty(),
                    errorMessage = null
                )
            }

            try {
                val result = culturalRepository.getOfficialNews()
                result.fold(
                    onSuccess = { news ->
                        val now = System.currentTimeMillis()
                        _uiState.update { current ->
                            current.copy(
                                isLoading = false,
                                isRefreshing = false,
                                allNews = news.sortedByDescending { it.publishedTimestamp },
                                isOfflineFallback = false,
                                errorMessage = null,
                                referenceNowMillis = now
                            )
                        }
                    },
                    onFailure = {
                        _uiState.update { current ->
                            current.copy(
                                isLoading = false,
                                isRefreshing = false,
                                isOfflineFallback = current.allNews.isNotEmpty(),
                                errorMessage = if (current.allNews.isEmpty()) {
                                    "Sin cobertura ahora mismo."
                                } else {
                                    null
                                }
                            )
                        }
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        isRefreshing = false,
                        isOfflineFallback = current.allNews.isNotEmpty(),
                        errorMessage = if (current.allNews.isEmpty()) {
                            "Sin cobertura ahora mismo."
                        } else {
                            null
                        }
                    )
                }
            }
        }
    }

    fun selectFilter(filter: NewsCategoryFilter) {
        savedStateHandle[KEY_FILTER] = filter.name
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun onSearchQueryChange(query: String) {
        savedStateHandle[KEY_SEARCH] = query
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun resetFilters() {
        savedStateHandle[KEY_FILTER] = NewsCategoryFilter.TODO.name
        savedStateHandle[KEY_SEARCH] = ""
        _uiState.update {
            it.copy(
                selectedFilter = NewsCategoryFilter.TODO,
                searchQuery = ""
            )
        }
    }

    fun toggleSaveNews(event: CulturalEvent) {
        viewModelScope.launch {
            culturalRepository.toggleSaveEvent(event)
        }
    }

    private companion object {
        const val KEY_FILTER = "news_services_filter"
        const val KEY_SEARCH = "news_services_search"
    }
}

fun defaultTalaveraUtilities(): List<LocalUtilityItem> = listOf(
    LocalUtilityItem(
        id = "farmacias_24h",
        title = "Farmacias 24h",
        subtitle = "Guardias de hoy en Talavera",
        actionType = UtilityActionType.EXTERNAL_URL,
        target = "https://www.cof-toledo.org/farmacias-de-guardia"
    ),
    LocalUtilityItem(
        id = "buses_buho",
        title = "Buses y Búho",
        subtitle = "Horarios, paradas y nocturno de finde",
        actionType = UtilityActionType.EXTERNAL_URL,
        target = "https://www.talavera.es/content/transporte-urbano"
    ),
    LocalUtilityItem(
        id = "agenda_municipal",
        title = "Agenda Municipal",
        subtitle = "Victoria, Palenque y avisos locales",
        actionType = UtilityActionType.EXTERNAL_URL,
        target = "https://www.talavera.es/agenda"
    ),
    LocalUtilityItem(
        id = "buzon_local",
        title = "Buzón Local: Propón un plan",
        subtitle = "Envíanos tu bolo, expo o plan",
        actionType = UtilityActionType.INTERNAL_FEEDBACK,
        target = "feedback"
    )
)
