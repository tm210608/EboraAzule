package com.talaveracity.app.ui.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.talaveracity.app.data.local.SettingsDataStore
import com.talaveracity.app.domain.model.CulturalEvent
import com.talaveracity.app.domain.model.Plan
import com.talaveracity.app.domain.model.PlanMomento
import com.talaveracity.app.domain.model.PlanOrigen
import com.talaveracity.app.domain.model.PlanVibra
import com.talaveracity.app.domain.model.WeatherSummary
import com.talaveracity.app.domain.model.ZonaGuia
import com.talaveracity.app.domain.repository.CulturalRepository
import com.talaveracity.app.domain.repository.PlanRepository
import com.talaveracity.app.domain.repository.WeatherRepository
import com.talaveracity.app.domain.usecase.GetTodayPlansUseCase
import com.talaveracity.app.domain.usecase.PickRandomPlanUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@Immutable
data class HoyUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isOffline: Boolean = false,
    val plans: List<Plan> = emptyList(),
    val featuredPlan: Plan? = null,
    val comarcaEscapes: List<Plan> = emptyList(),
    val regularPlans: List<Plan> = emptyList(),
    val savedPlanIds: Set<String> = emptySet(),
    val selectedMomento: PlanMomento? = null,
    val selectedVibra: PlanVibra? = null,
    val searchQuery: String = "",
    val isSearchVisible: Boolean = false,
    val weatherSummary: WeatherSummary? = null,
    val surprisePlan: Plan? = null,
    val lastRandomPlanId: String? = null,
    val featuredHeadline: CulturalEvent? = null,
    val supportHeadlines: List<CulturalEvent> = emptyList(),
    val preferredInterests: Set<String> = emptySet(),
    val preferredZone: String = ""
)

private data class HoyFilterParams(
    val momento: PlanMomento? = null,
    val vibra: PlanVibra? = null,
    val searchQuery: String = "",
    val isSearchVisible: Boolean = false
)

private data class HoyTransientExtras(
    val isRefreshing: Boolean = false,
    val isOffline: Boolean = false,
    val weatherSummary: WeatherSummary? = null,
    val surprisePlan: Plan? = null,
    val lastRandomPlanId: String? = null,
    val featuredHeadline: CulturalEvent? = null,
    val supportHeadlines: List<CulturalEvent> = emptyList()
)

@HiltViewModel
class HoyViewModel @Inject constructor(
    private val planRepository: PlanRepository,
    private val getTodayPlansUseCase: GetTodayPlansUseCase,
    private val pickRandomPlanUseCase: PickRandomPlanUseCase,
    private val weatherRepository: WeatherRepository,
    private val culturalRepository: CulturalRepository,
    private val settingsDataStore: SettingsDataStore,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    companion object {
        private const val KEY_MOMENTO = "hoy_selected_momento"
        private const val KEY_VIBRA = "hoy_selected_vibra"
        private const val KEY_SEARCH_QUERY = "hoy_search_query"
        private const val KEY_SEARCH_VISIBLE = "hoy_search_visible"
        private const val KEY_LAST_RANDOM_ID = "hoy_last_random_id"
        private const val MAX_SUPPORT_HEADLINES = 3
        private const val MAX_COMARCA_ESCAPES = 6
        private const val MAX_NEWS_AGE_DAYS = 15L
    }

    private val filterParams = MutableStateFlow(
        HoyFilterParams(
            momento = savedStateHandle.get<String>(KEY_MOMENTO)
                ?.let { runCatching { PlanMomento.valueOf(it) }.getOrNull() },
            vibra = savedStateHandle.get<String>(KEY_VIBRA)
                ?.let { runCatching { PlanVibra.valueOf(it) }.getOrNull() },
            searchQuery = savedStateHandle.get<String>(KEY_SEARCH_QUERY).orEmpty(),
            isSearchVisible = savedStateHandle.get<Boolean>(KEY_SEARCH_VISIBLE) ?: false
        )
    )

    private val transientExtras = MutableStateFlow(
        HoyTransientExtras(
            lastRandomPlanId = savedStateHandle.get<String>(KEY_LAST_RANDOM_ID)
        )
    )

    private val _uiState = MutableStateFlow(HoyUiState())
    val uiState: StateFlow<HoyUiState> = _uiState.asStateFlow()

    init {
        observeUnifiedState()
        refresh()
    }

    private fun observeUnifiedState() {
        val preferencesFlow = combine(
            settingsDataStore.selectedInterests.catch { emit(emptySet()) },
            settingsDataStore.preferredZone.catch { emit("") }
        ) { interests, zone -> interests to zone }

        val plansAndSavedFlow = combine(
            planRepository.observePlans().catch { emit(emptyList()) },
            planRepository.observeSavedPlans().catch { emit(emptyList()) }
        ) { plans, savedPlans -> plans to savedPlans.map { it.id }.toSet() }

        viewModelScope.launch {
            combine(
                plansAndSavedFlow,
                preferencesFlow,
                filterParams,
                transientExtras
            ) { (allPlans, savedIds), (interests, zone), filters, extras ->
                val filtered = getTodayPlansUseCase.filterAndSort(
                    plans = allPlans,
                    momento = filters.momento,
                    vibra = filters.vibra,
                    zona = ZonaGuia.TODAS,
                    searchQuery = filters.searchQuery,
                    preferredInterests = interests,
                    preferredZone = zone,
                    weather = extras.weatherSummary
                )

                val featured = filtered.firstOrNull {
                    it.isFeatured && it.momento != PlanMomento.ESTE_FINDE
                } ?: filtered.firstOrNull {
                    it.zona == ZonaGuia.TALAVERA_CIUDAD &&
                        (it.origen == PlanOrigen.CURADO_REMOTO || it.origen == PlanOrigen.RSS_OCIO) &&
                        it.momento != PlanMomento.ESTE_FINDE
                } ?: filtered.firstOrNull {
                    it.zona == ZonaGuia.TALAVERA_CIUDAD && it.momento != PlanMomento.ESTE_FINDE
                } ?: filtered.firstOrNull { it.isFeatured }
                    ?: filtered.firstOrNull()
                val remaining = if (featured != null) {
                    filtered.filterNot { it.id == featured.id }
                } else {
                    emptyList()
                }
                val escapes = remaining
                    .filter { it.zona != ZonaGuia.TALAVERA_CIUDAD && it.zona != ZonaGuia.TODAS }
                    .take(MAX_COMARCA_ESCAPES)
                val escapeIds = escapes.map { it.id }.toSet()
                val regular = remaining.filterNot { it.id in escapeIds }

                HoyUiState(
                    isLoading = false,
                    isRefreshing = extras.isRefreshing,
                    isOffline = extras.isOffline,
                    plans = filtered,
                    featuredPlan = featured,
                    comarcaEscapes = escapes,
                    regularPlans = regular,
                    savedPlanIds = savedIds,
                    selectedMomento = filters.momento,
                    selectedVibra = filters.vibra,
                    searchQuery = filters.searchQuery,
                    isSearchVisible = filters.isSearchVisible,
                    weatherSummary = extras.weatherSummary,
                    surprisePlan = extras.surprisePlan,
                    lastRandomPlanId = extras.lastRandomPlanId,
                    featuredHeadline = extras.featuredHeadline,
                    supportHeadlines = extras.supportHeadlines,
                    preferredInterests = interests,
                    preferredZone = zone
                )
            }.collect { nextState ->
                _uiState.value = nextState
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            transientExtras.update { it.copy(isRefreshing = true) }
            supervisorScope {
                val plansDeferred = async {
                    try {
                        planRepository.refreshPlans()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Result.failure(e)
                    }
                }
                val weatherDeferred = async {
                    try {
                        weatherRepository.getTalaveraWeather()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        null
                    }
                }
                val newsDeferred = async {
                    try {
                        culturalRepository.getOfficialNews()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Result.failure(e)
                    }
                }

                val plansResult = plansDeferred.await()
                val weather = weatherDeferred.await()
                val newsResult = newsDeferred.await()

                val cutoff = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(MAX_NEWS_AGE_DAYS)
                val allRecent = newsResult.getOrNull()
                    ?.filter { it.publishedTimestamp >= cutoff || it.publishedTimestamp == 0L }
                    .orEmpty()
                val leadHeadline = allRecent.firstOrNull {
                    !it.categoryTag.equals("COMARCA", ignoreCase = true)
                } ?: allRecent.firstOrNull()
                val headlines = if (allRecent.size > MAX_SUPPORT_HEADLINES && leadHeadline != null) {
                    allRecent.filterNot { it.id == leadHeadline.id }.take(MAX_SUPPORT_HEADLINES)
                } else {
                    allRecent.take(MAX_SUPPORT_HEADLINES)
                }

                val allRemoteFailed = plansResult.isFailure && newsResult.isFailure

                transientExtras.update { current ->
                    current.copy(
                        isRefreshing = false,
                        isOffline = allRemoteFailed,
                        weatherSummary = weather ?: current.weatherSummary,
                        featuredHeadline = leadHeadline ?: current.featuredHeadline,
                        supportHeadlines = if (headlines.isNotEmpty()) headlines else current.supportHeadlines
                    )
                }
            }
        }
    }

    fun selectMomento(momento: PlanMomento?) {
        val next = if (filterParams.value.momento == momento) null else momento
        savedStateHandle[KEY_MOMENTO] = next?.name
        filterParams.update { it.copy(momento = next) }
        transientExtras.update { it.copy(surprisePlan = null) }
    }

    fun selectVibra(vibra: PlanVibra?) {
        val next = if (vibra == null || filterParams.value.vibra == vibra) null else vibra
        savedStateHandle[KEY_VIBRA] = next?.name
        filterParams.update { it.copy(vibra = next) }
        transientExtras.update { it.copy(surprisePlan = null) }
    }

    fun updateSearchQuery(query: String) {
        savedStateHandle[KEY_SEARCH_QUERY] = query
        filterParams.update { it.copy(searchQuery = query) }
    }

    fun toggleSearchBar() {
        val nextVisible = !filterParams.value.isSearchVisible
        savedStateHandle[KEY_SEARCH_VISIBLE] = nextVisible
        if (!nextVisible && filterParams.value.searchQuery.isNotEmpty()) {
            savedStateHandle[KEY_SEARCH_QUERY] = ""
            filterParams.update { it.copy(isSearchVisible = false, searchQuery = "") }
        } else {
            filterParams.update { it.copy(isSearchVisible = nextVisible) }
        }
    }

    fun resetFilters() {
        savedStateHandle[KEY_MOMENTO] = null
        savedStateHandle[KEY_VIBRA] = null
        savedStateHandle[KEY_SEARCH_QUERY] = ""
        savedStateHandle[KEY_SEARCH_VISIBLE] = false
        filterParams.value = HoyFilterParams()
        transientExtras.update { it.copy(surprisePlan = null) }
    }

    fun surpriseMe() {
        val currentState = _uiState.value
        val picked = pickRandomPlanUseCase(
            candidates = currentState.plans,
            lastRandomPlanId = currentState.lastRandomPlanId
        ) ?: return
        savedStateHandle[KEY_LAST_RANDOM_ID] = picked.id
        transientExtras.update {
            it.copy(
                surprisePlan = picked,
                lastRandomPlanId = picked.id
            )
        }
        _uiState.update {
            it.copy(
                surprisePlan = picked,
                lastRandomPlanId = picked.id
            )
        }
    }

    fun dismissSurprise() {
        transientExtras.update { it.copy(surprisePlan = null) }
        _uiState.update { it.copy(surprisePlan = null) }
    }

    fun toggleSavePlan(plan: Plan) {
        viewModelScope.launch {
            planRepository.toggleSavePlan(plan)
        }
    }
}
