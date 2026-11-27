package com.talaveracity.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.talaveracity.app.domain.model.CoordenadaGeo
import com.talaveracity.app.domain.model.CulturalEvent
import com.talaveracity.app.domain.model.NewsCategoryFilter
import com.talaveracity.app.domain.model.PuntoInteres
import com.talaveracity.app.domain.repository.CulturalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.Normalizer
import javax.inject.Inject

sealed class EventosUiState {
    data object Cargando : EventosUiState()
    
    data class Exito(
        val eventos: List<CulturalEvent> = emptyList(),
        val noticiasOficiales: List<CulturalEvent> = emptyList(),
        val idsEventosGuardados: Set<String> = emptySet(),
        val puntoCercano: PuntoInteres? = null,
        val selectedFilter: NewsCategoryFilter = NewsCategoryFilter.TODO,
        val searchQuery: String = "",
        val isRefreshing: Boolean = false,
        val lastUpdatedTimestamp: Long = System.currentTimeMillis()
    ) : EventosUiState() {
        
        val noticiasFiltradas: List<CulturalEvent>
            get() {
                var list = noticiasOficiales

                // Filtro defensivo temporal: noticias publicadas en los últimos 15 días (salvo guardados)
                val cutoffTimestamp = System.currentTimeMillis() - (15L * 24 * 60 * 60 * 1000L)
                if (selectedFilter != NewsCategoryFilter.GUARDADOS) {
                    list = list.filter { it.publishedTimestamp >= cutoffTimestamp }
                }

                // Filtro por categoría o guardados
                list = when (selectedFilter) {
                    NewsCategoryFilter.TODO -> list
                    NewsCategoryFilter.TALAVERA -> list.filter { it.categoryTag == "CIUDAD" }
                    NewsCategoryFilter.COMARCA -> list.filter { it.categoryTag == "COMARCA" }
                    NewsCategoryFilter.DEPORTES -> list.filter { it.categoryTag == "DEPORTES" }
                    NewsCategoryFilter.AGENDA -> list.filter { it.categoryTag == "CULTURA" }
                    NewsCategoryFilter.OCIO_GASTRO -> list.filter { it.categoryTag == "OCIO_GASTRO" }
                    NewsCategoryFilter.GUARDADOS -> list.filter { idsEventosGuardados.contains(it.id) }
                }

                // Filtro por búsqueda de texto
                if (searchQuery.isNotBlank()) {
                    val normalizedQuery = searchQuery.normalizeForSearch()
                    list = list.filter { item ->
                        item.title.normalizeForSearch().contains(normalizedQuery) ||
                        item.description.normalizeForSearch().contains(normalizedQuery) ||
                        item.location.normalizeForSearch().contains(normalizedQuery) ||
                        item.sourceName.normalizeForSearch().contains(normalizedQuery)
                    }
                }

                return list
            }
    }

    data class Error(val mensaje: String) : EventosUiState()
}

@HiltViewModel
class EventsViewModel @Inject constructor(
    private val repository: CulturalRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<EventosUiState>(EventosUiState.Cargando)
    val uiState: StateFlow<EventosUiState> = _uiState.asStateFlow()
    private var cachedSavedIds: Set<String> = emptySet()

    init {
        recargarTodo()
        observarEventosGuardados()
    }

    fun recargarTodo() {
        viewModelScope.launch {
            val currentState = _uiState.value
            if (currentState !is EventosUiState.Exito) {
                _uiState.value = EventosUiState.Cargando
            } else {
                _uiState.update { (it as EventosUiState.Exito).copy(isRefreshing = true) }
            }

            val deferredNoticias = async { repository.getOfficialNews() }
            val deferredEventos = async { repository.getEvents() }

            val resultNoticias = deferredNoticias.await()
            val resultEventos = deferredEventos.await()

            if (resultNoticias.isSuccess || resultEventos.isSuccess) {
                val noticias = resultNoticias.getOrNull() ?: emptyList()
                val eventos = resultEventos.getOrNull() ?: emptyList()

                val savedIds = (_uiState.value as? EventosUiState.Exito)?.idsEventosGuardados ?: cachedSavedIds
                val currentFilter = (_uiState.value as? EventosUiState.Exito)?.selectedFilter ?: NewsCategoryFilter.TODO
                val currentSearch = (_uiState.value as? EventosUiState.Exito)?.searchQuery ?: ""

                _uiState.value = EventosUiState.Exito(
                    eventos = eventos,
                    noticiasOficiales = noticias,
                    idsEventosGuardados = savedIds,
                    selectedFilter = currentFilter,
                    searchQuery = currentSearch,
                    isRefreshing = false,
                    lastUpdatedTimestamp = System.currentTimeMillis()
                )
            } else {
                _uiState.value = EventosUiState.Error(
                    resultNoticias.exceptionOrNull()?.message ?: "Error al actualizar las noticias"
                )
            }
        }
    }

    fun seleccionarFiltro(filter: NewsCategoryFilter) {
        val actual = _uiState.value
        if (actual is EventosUiState.Exito) {
            _uiState.update {
                (it as EventosUiState.Exito).copy(selectedFilter = filter)
            }
        }
    }

    fun actualizarBusqueda(query: String) {
        val actual = _uiState.value
        if (actual is EventosUiState.Exito) {
            _uiState.update {
                (it as EventosUiState.Exito).copy(searchQuery = query)
            }
        }
    }

    fun resetFilters() {
        val actual = _uiState.value
        if (actual is EventosUiState.Exito) {
            _uiState.update {
                (it as EventosUiState.Exito).copy(
                    selectedFilter = NewsCategoryFilter.TODO,
                    searchQuery = ""
                )
            }
        }
    }

    fun conmutarGuardadoEvento(evento: CulturalEvent) {
        viewModelScope.launch {
            repository.toggleSaveEvent(evento)
        }
    }

    fun actualizarUbicacion(coordenada: CoordenadaGeo) {
        val actual = _uiState.value
        if (actual is EventosUiState.Exito) {
            val puntoMasCercano = PuntoInteres.values().find { punto ->
                calcularDistancia(coordenada, punto.coords) < punto.radioMetros
            }
            if (actual.puntoCercano != puntoMasCercano) {
                _uiState.update {
                    (it as EventosUiState.Exito).copy(puntoCercano = puntoMasCercano)
                }
            }
        }
    }

    private fun calcularDistancia(start: CoordenadaGeo, end: CoordenadaGeo): Double {
        val results = FloatArray(1)
        android.location.Location.distanceBetween(
            start.latitude, start.longitude,
            end.latitude, end.longitude,
            results
        )
        return results[0].toDouble()
    }

    private fun observarEventosGuardados() {
        viewModelScope.launch {
            repository.getSavedEvents().collect { eventosGuardados ->
                cachedSavedIds = eventosGuardados.map { item -> item.id }.toSet()
                val actual = _uiState.value
                if (actual is EventosUiState.Exito) {
                    _uiState.update {
                        (it as EventosUiState.Exito).copy(
                            idsEventosGuardados = cachedSavedIds
                        )
                    }
                }
            }
        }
    }
}

private val REGEX_UNACCENT = "\\p{InCombiningDiacriticalMarks}+".toRegex()

fun String.normalizeForSearch(): String {
    val temp = Normalizer.normalize(this, Normalizer.Form.NFD)
    return REGEX_UNACCENT.replace(temp, "").trim().lowercase()
}
