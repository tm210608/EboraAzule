# Arquitectura del Proyecto: TalaveraCity

Este documento describe la arquitectura objetivo de **TalaveraCity**, basada en **Clean Architecture**, **MVVM (Model-View-ViewModel)**, **UDF (Unidirectional Data Flow)** y el lenguaje visual **Material 3 Expressive**, siguiendo las recomendaciones de Google Modern Android Development (MAD) y el flujo **SDMD**.

---

## 1. Vista General en Capas

```text
┌───────────────────────────────────────────────────────────────────┐
│               Capa de UI (Jetpack Compose + M3 Expressive)        │
│  - Screens & Componentes Modulares (< 400 líneas, State Hoisting) │
│  - ViewModels (@HiltViewModel, StateFlow<UiState> inmutable)      │
│  - Navigation 3 Type-Safe (@Serializable Route : NavKey)          │
└─────────────────────────────────┬─────────────────────────────────┘
                                  │
                                  ▼
┌───────────────────────────────────────────────────────────────────┐
│                         Capa de Dominio                           │
│  - Modelos de Negocio (CulturalEvent, PuntoInteres, CeramicPiece) │
│  - Interfaces de Repositorio (CulturalRepository)                 │
│  - Casos de Uso (GetEventsUseCase, etc.)                          │
└─────────────────────────────────┬─────────────────────────────────┘
                                  │
                                  ▼
┌───────────────────────────────────────────────────────────────────┐
│                          Capa de Datos                            │
│  - CulturalRepositoryImpl (Offline-First SSOT)                    │
│  - Local: Room (TalaveraCityDatabase, EventDao) + DataStore       │
│  - Remote: Retrofit (CulturalApiService) + TalaveraRssParser      │
└───────────────────────────────────────────────────────────────────┘
```

---

## 2. Organización de Paquetes (`com.talaveracity.app`)

El proyecto evoluciona desde una estructura por capas puras hacia una organización limpia y modular donde ninguna pantalla ni componente supera las **400 líneas**:

- **`data/local`**: Base de datos Room (`TalaveraCityDatabase`), `EventDao`, entidades (`CachedEventEntity`, `SavedEventEntity`, `CeramicPieceEntity`) y `SettingsDataStore`.
- **`data/remote`**: `CulturalApiService`, `TalaveraRssParser` y DTOs (`CulturalEventDto`).
- **`data/repository`**: `CulturalRepositoryImpl` (orquestador Offline-First entre RSS/API y Room).
- **`di`**: Módulos de Dagger Hilt (`AppModule`, `DatabaseModule`, `NetworkModule`, `RepositoryModule`, `SettingsModule`).
- **`domain`**: Modelos puros de dominio (`CulturalEvent`, `PuntoInteres`, `CeramicPiece`, `Resource`), contratos (`CulturalRepository`) y casos de uso (`GetEventsUseCase`).
- **`navigation`**: `Routes.kt` (`@Serializable sealed interface Route : NavKey`) y `NavGraph.kt`.
- **`ui/theme`**: Sistema de diseño **Material 3 Expressive** (`Color.kt`, `Theme.kt`, `Type.kt`, `Shapes.kt` expresivas y tokens de animación `spring`).
- **`ui/components`**: Componentes reutilizables M3 Expressive (`FloatingExpressiveNavBar`, `ExpressiveFilterChips`, `BentoCard`, `AudioCapsulePlayer`).
- **`ui/screens` & `ui/viewmodel`**: Pantallas desacopladas (contenedor con estado + contenido stateless con `@Preview`) y ViewModels acotados por pantalla.

---

## 3. Reglas de Flujo Unidireccional de Datos (UDF)

1. **Estado Único e Inmutable (`UiState`):**
   - Cada pantalla define su estado mediante `data class` o `sealed interface` donde todas las propiedades son `val`.
2. **Observación Segura con Ciclo de Vida:**
   - La UI recolecta el `StateFlow` mediante `collectAsStateWithLifecycle()`.
3. **Eventos y Acciones (`UiAction`):**
   - Los componentes visuales no mutan estados de negocio directamente; emiten acciones hacia el ViewModel mediante lambdas (`onAction(Action)`).
