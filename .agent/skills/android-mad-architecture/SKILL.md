---
name: android-mad-architecture
description: >-
  Estándares de arquitectura Google Modern Android Development (MAD), Clean Architecture,
  MVVM + UDF inmutable, Dagger Hilt, Navigation 3 y Room para TalaveraCity. Úsala al crear
  o refactorizar ViewModels, casos de uso, repositorios, entidades Room o pantallas Compose.
---

# Arquitectura Google MAD & Clean Architecture — TalaveraCity

## 1. Reglas Inquebrantables de Código

1. **Cero Monolitos de UI (< 400 líneas):**
   - Ningún archivo de pantalla o componente Compose debe superar las **400 líneas**.
   - Descompón las pantallas complejas en un contenedor con estado (`[Feature]Screen`) y un contenido sin estado (`[Feature]Content`) acompañado de subcomponentes modulares con *State Hoisting*.
2. **Unidirectional Data Flow (UDF) Estrictamente Inmutable:**
   - Todo `UiState` debe ser una `data class` o `sealed interface` donde **todas** las propiedades sean `val`.
   - Prohibido exponer `MutableStateFlow` o variables mutables fuera del `ViewModel`.
   - Toda actualización de estado se realiza con `_uiState.update { it.copy(...) }`.
3. **Recolección Consciente del Ciclo de Vida:**
   - En los Composables, usa **siempre** `collectAsStateWithLifecycle()` (de `androidx.lifecycle.compose.collectAsStateWithLifecycle`) en lugar de `collectAsState()`.
4. **ViewModels Acotados con Hilt:**
   - Anota cada ViewModel con `@HiltViewModel` e inyecta sus dependencias con `@Inject constructor(...)`.
   - Usa `SavedStateHandle` para argumentos de navegación y persistencia ante muerte del proceso.
5. **Navegación Type-Safe (Navigation 3):**
   - Todas las rutas deben definirse como objetos o `data class` `@Serializable` que implementen `NavKey` en `com.talaveracity.app.navigation.Route`.
6. **Offline-First y Resiliencia en Capa de Datos:**
   - Room (`TalaveraCityDatabase`) es la **Única Fuente de Verdad (SSOT)** para eventos en caché, favoritos y piezas de cerámica coleccionadas.
   - Los DAOs exponen `Flow<List<T>>` para lecturas reactivas y funciones `suspend` para escritura.
   - Las llamadas de red (`CulturalApiService` / `TalaveraRssParser`) se ejecutan en `Dispatchers.IO`, actualizan Room y nunca bloquean la UI ni ocultan errores en bloques `catch` vacíos.

## 2. Patrón Estándar de ViewModel + UDF

```kotlin
data class FeatureUiState(
    val isLoading: Boolean = false,
    val items: List<ItemUiModel> = emptyList(),
    val selectedFilter: FilterType = FilterType.ALL,
    val errorMessage: String? = null
)

sealed interface FeatureUiAction {
    data object Refresh : FeatureUiAction
    data class SelectFilter(val filter: FilterType) : FeatureUiAction
    data class ToggleFavorite(val itemId: String) : FeatureUiAction
}

@HiltViewModel
class FeatureViewModel @Inject constructor(
    private val repository: CulturalRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FeatureUiState(isLoading = true))
    val uiState: StateFlow<FeatureUiState> = _uiState.asStateFlow()

    fun onAction(action: FeatureUiAction) {
        when (action) {
            is FeatureUiAction.Refresh -> refreshData()
            is FeatureUiAction.SelectFilter -> updateFilter(action.filter)
            is FeatureUiAction.ToggleFavorite -> toggleFavorite(action.itemId)
        }
    }
}
```
