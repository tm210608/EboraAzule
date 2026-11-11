# TASKS: Fase 06 — Rediseño de Inicio y Bienvenida M3 Expressive + Rebranding a TalaGo

**Estado:** Completada  
**Basado en PLAN:** [`PLAN.md`](PLAN.md) (`Aprobado`)  
**Basado en SPEC:** [`SPEC.md`](SPEC.md) (`Aprobada`)

---

## Checklist de Tareas Atómicas

- [x] **T-01 (RF-01, CA-01) — Rebranding de recursos, strings y widget:**
  - Actualizados `app_name`, `brand_name` y cadenas ES/EN (`res/values/strings.xml`, `res/values-en/strings.xml`) con textos de Bienvenida Bento y saludos horarios.
  - Actualizado `res/layout/event_widget_layout.xml` usando `@string/app_name` y color `#0052CC`.
- [x] **T-02 (RF-01, CA-01) — Nuevo icono adaptativo neo-cerámico `TalaGo`:**
  - Renovados `res/drawable/ic_launcher_background.xml` (cobalto esmaltado), `res/drawable/ic_launcher_foreground.xml` (Puente Romano + sol alfarero + onda del Tajo en zona segura) y creado `res/drawable/ic_launcher_monochrome.xml` para iconos temáticos Android 13+.
  - Actualizados `res/mipmap-anydpi-v26/ic_launcher.xml` y `ic_launcher_round.xml`.
- [x] **T-03 (RF-01, RF-03, RF-04, CA-01, CA-03) — Identidad compartida y lógica horaria:**
  - Creado `ui/components/TalaGoEmblem.kt` (`233` líneas) con `TalaGoCeramicEmblem`, `TalaGoBrandLockup`, `GreetingSlot`, `resolveGreetingSlot(hourOfDay)` y `@Preview` claro/oscuro.
  - Creado `test/.../ui/components/GreetingSlotTest.kt` (`3` tests pasando).
- [x] **T-04 (RF-02, RF-03, CA-02) — Controlador de arranque `StartupViewModel` y tests:**
  - Creado `ui/viewmodel/StartupViewModel.kt` (`@HiltViewModel`, retardo mínimo `450 ms` en paralelo con `SettingsDataStore.isFirstRun`, fallback seguro por timeout/error y `completeOnboarding(goToMap)` con persistencia previa).
  - Creado `test/.../ui/viewmodel/StartupViewModelTest.kt` (`6` tests pasando).
- [x] **T-05 (RF-02, RF-03, CA-02) — Rediseño `SplashScreen.kt`, `WelcomeScreen.kt` y `NavGraph.kt`:**
  - Renovado `SplashScreen.kt` (`192` líneas, 450 ms, `TalaGoCeramicEmblem`, claro/oscuro y `@Preview`).
  - Rediseñada `WelcomeScreen.kt` (`279` líneas) + `WelcomeComponents.kt` (`221` líneas) en cuadrícula Bento M3 Expressive con `@Preview` claro/oscuro y ajuste de `WindowInsets`/espaciado para barras de sistema.
  - Conectado `StartupViewModel` en `NavGraph.kt` con reemplazo seguro del `backStack` (`Splash` -> `Welcome` en primer uso o directo a `CulturalEvents`).
- [x] **T-06 (RF-01, RF-04, CA-01, CA-03) — Cabecera en portada y limpieza de restos de marca antigua:**
  - Renovada `TopHeaderBar` en `CulturalEventsScreen.kt` (`319` líneas) con saludo horario + fecha + `TalaGoBrandLockup`.
  - Actualizada marca `"TalaGo"` en `EventWidgetProvider.kt`, `EventDetailScreen.kt` (`R.string.share_footer` compatible con Lint) y `EventDetailViewModel.kt`.
- [x] **T-07 (Verificación Empírica CA-01..CA-03) — Auditoría, Gradle y prueba en dispositivo:**
  - Verificadas `0` apariciones visibles de `"TalaveraCity"`, `"logo_ea"`, `"EA"` o `"TC"` en `app/src` y todos los archivos Compose `< 400` líneas.
  - Ejecutado `.\gradlew.bat :app:compileDebugKotlin :app:testDebugUnitTest :app:lintDebug :app:assembleDebug` tras la última edición: **BUILD SUCCESSFUL** (`25/25` unit tests pasando, `0` fallos, `0` saltados; Lint sin errores).
  - Verificado en dispositivo físico `MVVSE6A6S4IVQ8MJ`: primera apertura mostrando Bienvenida Bento `TalaGo` y segunda apertura tras completar onboarding entrando directo a portada `"Hoy"` (`TopHeaderBar` con saludo y emblema verificada tras la compilación final).
