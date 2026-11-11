# PLAN: Rediseño de Inicio y Bienvenida M3 Expressive + Rebranding a TalaGo

**Estado:** Aprobado  
**Basado en SPEC:** [`docs/features/06-rediseno-inicio-y-rebranding/SPEC.md`](SPEC.md) (`Aprobada`)

---

## Contexto técnico verificado

Se ha inspeccionado el estado actual del repositorio (Módulo único `:app`, Kotlin `2.2.10`, AGP `9.2.1`, `compileSdk = 37`, `minSdk = 24`, Jetpack Compose + Material 3 Expressive, Navigation 3 `1.1.1`, Dagger Hilt `2.55`, DataStore Preferences):

- **Arranque y navegación actual:** [`NavGraph.kt`](../../../app/src/main/java/com/talaveracity/app/navigation/NavGraph.kt) arranca con `rememberNavBackStack(Route.Splash)`. El destino `Route.Splash` llama a [`SplashScreen.kt`](../../../app/src/main/java/com/talaveracity/app/ui/screens/SplashScreen.kt), espera `900 ms` mostrando `"TC"` (`sharedElement(key = "logo_ea")`) y `"TalaveraCity"`, y navega incondicionalmente a `Route.CulturalEvents`.
- **Bienvenida desconectada:** `Route.Welcome` existe en [`Routes.kt`](../../../app/src/main/java/com/talaveracity/app/navigation/Routes.kt) y en [`NavGraph.kt`](../../../app/src/main/java/com/talaveracity/app/navigation/NavGraph.kt), pero es inalcanzable, usa `WelcomeScreen({}, ...)` y renderiza en [`WelcomeScreen.kt`](../../../app/src/main/java/com/talaveracity/app/ui/screens/WelcomeScreen.kt) una foto externa de Unsplash junto con textos heredados de alfarería/murallas.
- **Persistencia ya preparada en DI:** [`SettingsDataStore.kt`](../../../app/src/main/java/com/talaveracity/app/data/local/SettingsDataStore.kt) ya se provee como `@Singleton` en [`SettingsModule.kt`](../../../app/src/main/java/com/talaveracity/app/di/SettingsModule.kt) con `isFirstRun: Flow<Boolean>` (valor por defecto `true`) y `suspend fun setFirstRunCompleted()`, pero ningún ViewModel ni pantalla lo consume aún.
- **Restos visibles de marca antigua:** El término `"TalaveraCity"` o siglas `"EA"` / `"TC"` siguen visibles en:
  - [`strings.xml`](../../../app/src/main/res/values/strings.xml) y [`values-en/strings.xml`](../../../app/src/main/res/values-en/strings.xml) (`app_name`)
  - [`ic_launcher_foreground.xml`](../../../app/src/main/res/drawable/ic_launcher_foreground.xml), [`ic_launcher_background.xml`](../../../app/src/main/res/drawable/ic_launcher_background.xml) y [`mipmap-anydpi-v26/ic_launcher.xml`](../../../app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml)
  - [`SplashScreen.kt`](../../../app/src/main/java/com/talaveracity/app/ui/screens/SplashScreen.kt), [`WelcomeScreen.kt`](../../../app/src/main/java/com/talaveracity/app/ui/screens/WelcomeScreen.kt) y `TopHeaderBar` de [`CulturalEventsScreen.kt`](../../../app/src/main/java/com/talaveracity/app/ui/screens/CulturalEventsScreen.kt)
  - [`event_widget_layout.xml`](../../../app/src/main/res/layout/event_widget_layout.xml), [`EventWidgetProvider.kt`](../../../app/src/main/java/com/talaveracity/app/ui/widget/EventWidgetProvider.kt), [`EventDetailScreen.kt`](../../../app/src/main/java/com/talaveracity/app/ui/screens/EventDetailScreen.kt) y [`EventDetailViewModel.kt`](../../../app/src/main/java/com/talaveracity/app/ui/viewmodel/EventDetailViewModel.kt)
- **Compatibilidad interna:** Se mantienen intactos `applicationId = "com.talaveracity.app"`, el paquete `com.talaveracity.app`, `TalaveraCityDatabase` (`"TalaveraCity_database"`) y `TalaveraCityTheme` para no romper actualizaciones en el dispositivo ni perder favoritos o caché Room del usuario.

---

## Solución propuesta

1. **Identidad compartida `TalaGo` y lógica horaria reutilizable:** Crear un componente Compose dedicado (`TalaGoEmblem.kt`) con el emblema vectorial neo-cerámico (azulejo cobalto esmaltado con arco del puente y sol alfarero), su lockup de marca y una función pura compartida para calcular el saludo horario (`06–12`, `13–20`, `21–05`) entre la bienvenida y la portada.
2. **Controlador de arranque inteligente (`StartupViewModel`):** Añadir un `@HiltViewModel` dedicado para leer `SettingsDataStore.isFirstRun` en paralelo con una pausa breve mínima de `450 ms`, resolviendo el destino inicial (`Welcome` solo en la primera apertura; `CulturalEvents` en sesiones siguientes, con timeout y fallback seguro a `CulturalEvents` si DataStore falla).
3. **Splash Expresivo + Bienvenida Bento M3 Expressive:** Rediseñar `SplashScreen` (< 500 ms, sin monogramas `EA`/`TC`, soporte claro/oscuro) y `WelcomeScreen` (cuadrícula Bento 100 % vectorial autocontenida con los 3 pilares reales: *Prensa unificada*, *Mapa Ciudad y Comarca*, *Lectura offline* + CTA pill *"Empezar ahora"* y acción secundaria *"Explorar el Mapa"*).
4. **Cabecera integrada en portada ("Hoy"):** Renovar `TopHeaderBar` en `CulturalEventsScreen.kt` para mostrar el saludo horario dinámico junto a la fecha local y la nueva marca/emblema **TalaGo**.
5. **Rebranding completo visible y nuevo icono de lanzador:** Actualizar iconos adaptativos (`background`, `foreground` y `monochrome` independiente para Android 13+), strings ES/EN, widget de escritorio, texto compartido y título de recordatorios.

---

## Módulos y componentes afectados

| Archivo / Componente | Cambio previsto | Justificación / RF |
| --- | --- | --- |
| `ui/components/TalaGoEmblem.kt` *(nuevo)* | `TalaGoCeramicEmblem`, `TalaGoBrandLockup`, `GreetingSlot`, `resolveGreetingSlot(hourOfDay)` y `@Preview` claro/oscuro. | RF-01, RF-03, RF-04; evita duplicar el icono y la lógica horaria entre pantallas. |
| `ui/viewmodel/StartupViewModel.kt` *(nuevo)* | `@HiltViewModel` con `StartupUiState`, resolución paralela de `450 ms` + `SettingsDataStore.isFirstRun` y acción `completeOnboarding(target)`. | RF-02, RF-03; desacopla DataStore y timing de la UI siguiendo UDF. |
| `ui/screens/SplashScreen.kt` | Transición de `450 ms`, emblema `TalaGoCeramicEmblem` (`key = "logo_talago"`), texto `TalaGo`, soporte claro/oscuro y `@Preview`. | RF-01, RF-02; elimina `"EA"`, `"TC"`, `"TalaveraCity"` y el bloqueo de `900 ms`. |
| `ui/screens/WelcomeScreen.kt` | Contenedor `WelcomeScreen` + presentación sin estado `WelcomeContent` en cuadrícula Bento M3 Expressive (claro/oscuro, scrollable, <= 380 líneas) y `@Preview`. | RF-03; sustituye la vista heredada manteniendo límite `< 400` líneas. |
| `navigation/NavGraph.kt` | Enrutado condicional desde `Route.Splash` a `Route.Welcome` o `Route.CulturalEvents` eliminando `Splash`/`Welcome` del `backStack` tras avanzar. | RF-02, RF-03; impide volver atrás al Splash o repetir onboarding. |
| `ui/screens/CulturalEventsScreen.kt` | Actualizar `TopHeaderBar` con saludo horario + fecha + emblema y marca `TalaGo` (delegando el emblema en `TalaGoEmblem.kt`). | RF-01, RF-04; mantiene el archivo `< 400` líneas. |
| `ui/screens/EventDetailScreen.kt` & `ui/viewmodel/EventDetailViewModel.kt` | Sustituir textos visibles de marca al compartir (`TalaGo`) y al generar notificaciones de recordatorio. | RF-01 (CA-01). |
| `ui/widget/EventWidgetProvider.kt` & `res/layout/event_widget_layout.xml` | Sustituir `"TalaveraCity"` por `"TalaGo"` / `@string/app_name`. | RF-01 (CA-01). |
| `res/values/strings.xml` & `res/values-en/strings.xml` | Actualizar `app_name` a `TalaGo` y añadir cadenas de la Bienvenida Bento y saludos en ES/EN. | RF-01, RF-03, RF-04. |
| `res/drawable/ic_launcher_background.xml`, `ic_launcher_foreground.xml`, `ic_launcher_monochrome.xml` *(nuevo)* y `res/mipmap-anydpi-v26/ic_launcher*.xml` | Nuevo icono adaptativo neo-cerámico cobalto de `TalaGo` + versión monocroma limpia para iconos temáticos del sistema. | RF-01 (CA-01). |
| `test/.../StartupViewModelTest.kt` & `test/.../GreetingSlotTest.kt` *(nuevos)* | Tests unitarios JUnit 5 + MockK + Turbine + `StandardTestDispatcher`. | Validación CA-02 y CA-03. |

---

## Datos y contratos

No se añaden tablas ni migraciones en Room ni nuevas claves en DataStore: se reutiliza íntegramente `SettingsDataStore.isFirstRun` (`booleanPreferencesKey("is_first_run")`, valor por defecto `true`) y `setFirstRunCompleted()`.

Contratos inmutables en memoria (`ui/viewmodel/StartupViewModel.kt` y `ui/components/TalaGoEmblem.kt`):

- `enum class GreetingSlot { MORNING, AFTERNOON, NIGHT }`
- `enum class StartupDestination { WELCOME, HOME, MAP }`
- `@Immutable data class StartupUiState(val resolvedDestination: StartupDestination? = null, val isFinishingOnboarding: Boolean = false)`

---

## Estado, operaciones y errores

1. **Resolución del Splash (`StartupViewModel`):**
   - Al inicializar el ViewModel, se lanzan en paralelo `delay(450L)` y la lectura `settingsDataStore.isFirstRun.take(1).catch { emit(false) }`.
   - Se protege la lectura con `withTimeoutOrNull(1_500L) ?: false`: ante cualquier retraso o error de I/O en DataStore, `resolvedDestination` pasa a `StartupDestination.HOME` sin bloquear nunca el arranque ni mostrar `Welcome` por error.
   - Si ocurre rotación de pantalla durante el arranque, `StateFlow` en `@HiltViewModel` conserva el estado y una guarda `hasNavigated` en la capa de navegación evita navegar dos veces.
2. **Completado del primer uso (`completeOnboarding(goToMap: Boolean)`):**
   - Pone `isFinishingOnboarding = true` para deshabilitar doble pulsación en los botones de `WelcomeScreen`.
   - Ejecuta `runCatching { settingsDataStore.setFirstRunCompleted() }` **antes** de emitir el evento de navegación (`HOME` o `MAP`) vía `Channel`/`SharedFlow` (`consumeAsFlow()` / `receiveAsFlow()`), garantizando que DataStore termine de escribir antes de que `Route.Welcome` sea retirado del `backStack` (evitando cancelaciones prematuras de `viewModelScope`), pero sin bloquear la entrada si la escritura fallara.
3. **Gestión del `backStack` (Navigation 3):**
   - Desde `Route.Splash`: se reemplaza `Route.Splash` por `Route.Welcome` o `Route.CulturalEvents`.
   - Desde `Route.Welcome` ("Empezar ahora"): se limpia `Route.Welcome` dejando únicamente `[Route.CulturalEvents]`.
   - Desde `Route.Welcome` ("Explorar el Mapa"): se reemplaza `Route.Welcome` por `[Route.CulturalEvents, Route.Exploration]` para que el usuario entre directamente al mapa y, al pulsar Atrás o la pestaña *"Hoy"*, acceda a portada sin volver jamás a `Welcome` ni a `Splash`.

---

## Dependencias y configuración

No se requieren nuevas librerías ni permisos en `build.gradle.kts` o `AndroidManifest.xml` (Hilt, Navigation 3, DataStore Preferences, JUnit 5, MockK y Turbine ya están configurados).  
El manifiesto de Android seguirá usando `@string/app_name`, `@mipmap/ic_launcher` y `@mipmap/ic_launcher_round`.

---

## Estrategia de validación

| Criterio | Verificación técnica planificada | Evidencia esperada |
| --- | --- | --- |
| **CA-01 (Rebranding `TalaGo` e icono)** | Búsqueda global en `app/src` de restos visibles de `TalaveraCity`, `logo_ea`, `"EA"` o `"TC"` + compilación y Lint + verificación visual en lanzador y pantallas del dispositivo conectado (`2412DPC0AG`). | 0 ocurrencias visibles de marca antigua; `:app:lintDebug` y `:app:assembleDebug` sin errores; nuevo icono y nombre `TalaGo` en el dispositivo. |
| **CA-02 (Splash < 500 ms + First-run Welcome)** | Tests unitarios en `StartupViewModelTest` con MockK, Turbine y `StandardTestDispatcher`: (1) `isFirstRun = true` resuelve `WELCOME` tras 450 ms; (2) `isFirstRun = false` resuelve `HOME`; (3) error/timeout en DataStore hace fallback seguro a `HOME`; (4) `completeOnboarding` invoca `setFirstRunCompleted()` y emite evento destino. Prueba real en dispositivo tras limpiar datos/reinstalar (`Welcome` en 1.ª apertura, directo a `"Hoy"` en 2.ª apertura). | `:app:testDebugUnitTest` 100 % verde y comportamiento comprobado en vivo en el teléfono. |
| **CA-03 (Saludo horario y UI M3 Expressive)** | Tests unitarios puros en `GreetingSlotTest` sobre fronteras `05:59`, `06:00`, `12:59`, `13:00`, `20:59`, `21:00` + `@Preview` claro/oscuro en `TalaGoEmblem`, `SplashScreen`, `WelcomeScreen` y `CulturalEventsScreen` + revisión de límite `< 400` líneas por archivo Compose. | Tests unitarios verdes, todos los archivos Compose `< 400` líneas e interfaz legible sin solapamientos en claro y oscuro. |

---

## Orden de implementación

1. Crear `docs/features/06-rediseno-inicio-y-rebranding/TASKS.md` (Etapa 3) tras la aprobación de este plan.
2. Rebranding de recursos base: `strings.xml`, `values-en/strings.xml`, drawables del icono adaptativo (`background`, `foreground`, `monochrome`), `mipmap-anydpi-v26/ic_launcher*.xml` y `event_widget_layout.xml`.
3. Componente compartido `TalaGoEmblem.kt` + lógica horaria `GreetingSlot` + tests `GreetingSlotTest.kt`.
4. `StartupViewModel.kt` + tests `StartupViewModelTest.kt`.
5. Rediseño de `SplashScreen.kt`, `WelcomeScreen.kt` y actualización de `NavGraph.kt`.
6. Actualización de `TopHeaderBar` en `CulturalEventsScreen.kt` y textos de marca en `EventWidgetProvider.kt`, `EventDetailScreen.kt` y `EventDetailViewModel.kt`.
7. Verificación de conteo de líneas (`< 400`), ejecución completa de `:app:compileDebugKotlin`, `:app:testDebugUnitTest`, `:app:lintDebug`, instalación en dispositivo conectado (`:app:installDebug`) y comprobación en vivo de primer arranque vs. segundo arranque.

---

## Riesgos y decisiones pendientes

- **Riesgo — Monocromo del icono adaptativo en Android 13+:** Si el usuario activa iconos temáticos en el lanzador, reutilizar directamente `ic_launcher_foreground.xml` multicolor podría aplanar las capas. *Mitigación:* crear `ic_launcher_monochrome.xml` vectorial independiente en silueta limpia para `<monochrome>` en `mipmap-anydpi-v26`.
- **Riesgo — Límite de 400 líneas en `CulturalEventsScreen.kt`:** Está en 334 líneas; añadir allí componentes visuales complejos lo acercaría al límite. *Mitigación:* extraer el emblema/lockup y saludo compartido a `TalaGoEmblem.kt`.
- **Decisiones pendientes:** Ninguna.
