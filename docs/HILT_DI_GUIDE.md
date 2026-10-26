# Guía de Inyección de Dependencias con Dagger Hilt — TalaveraCity

Este documento describe la configuración real de **Dagger Hilt** en `com.talaveracity.app` (sustituyendo la antigua documentación de `AppContainer` manual).

---

## 1. Componentes Configurados en el Proyecto

### A. Clase Application (`EboraApplication.kt`)
Raíz de la aplicación anotada con `@HiltAndroidApp`:
```kotlin
@HiltAndroidApp
class EboraApplication : Application()
```

### B. MainActivity (`MainActivity.kt`)
Anotada con `@AndroidEntryPoint` para habilitar la inyección en el grafo de Compose y Navigation 3:
```kotlin
@AndroidEntryPoint
class MainActivity : ComponentActivity()
```

### C. Módulos Hilt (`com.talaveracity.app.di`)
1. **`AppModule.kt`**: Provee dependencias globales de aplicación (`FusedLocationProviderClient`, helpers de sistema).
2. **`DatabaseModule.kt`**: Provee la instancia `@Singleton` de `TalaveraCityDatabase` y su `EventDao`.
3. **`NetworkModule.kt`**: Provee `OkHttpClient`, `Moshi`, `TalaveraRssParser`, `Retrofit` y `CulturalApiService`.
4. **`RepositoryModule.kt`**: Vincula (`@Binds` / `@Provides`) `CulturalRepositoryImpl` a la interfaz de dominio `CulturalRepository`.
5. **`SettingsModule.kt`**: Provee `SettingsDataStore` para preferencias de usuario (onboarding completado, modo oscuro, notificaciones).

---

## 2. Uso en ViewModels y Compose

### En el ViewModel
```kotlin
@HiltViewModel
class EventsViewModel @Inject constructor(
    private val getEventsUseCase: GetEventsUseCase,
    private val repository: CulturalRepository
) : ViewModel()
```

### En Navigation 3 / Pantallas Compose
Utiliza siempre `hiltViewModel()` de `androidx.hilt.navigation.compose.hiltViewModel`:
```kotlin
val viewModel: EventsViewModel = hiltViewModel()
val uiState by viewModel.uiState.collectAsStateWithLifecycle()
```
