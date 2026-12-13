# TASKS: Rebranding integral a Tuverá y experiencia "¿Qué hago hoy?"

**SPEC:** `docs/features/rebranding/SPEC.md` (`Aprobada`)  
**PLAN:** `docs/features/rebranding/PLAN.md` (`Aprobado`)  
**Diseño de referencia:** `.agent/skills/cobalto-fanzine-design/SKILL.md` · `docs/rebranding/VISUAL.md`  
**Voz y microcopy:** `.agent/skills/tuvera-brand-voice/SKILL.md` · `docs/rebranding/BRAND.md`  
**Estado:** Completada (`T-01`..`T-20` verificadas en Gradle y dispositivo físico `2412DPC0AG`)

---

## Leyenda
- `[ ]` Pendiente · `[~]` En curso · `[x]` Completada con evidencia verificada

---

## Etapa 1 — Tema `Cobalto Fanzine` y Recursos de Marca (`RF-09`)

- [x] **T-01:** Actualizar `Color.kt`, `Theme.kt` (`dynamicColor = false`, soporte claro/oscuro y preferencia de tema), `Shapes.kt` (`6.dp`, `8.dp`, `16.dp`, `24.dp`, `28.dp`, `PillShape`) y `ExpressiveMotion.kt` con los tokens exactos de Dirección 2 `Cobalto Fanzine`.
  - **Ref:** `RF-09`, `CA-09`
  - **Evidencia:** Implementado en `ui/theme/{Color,Theme,Shapes,ExpressiveMotion}.kt` con `TuveraTheme`/`CobaltoFanzineTheme` y `LocalTuveraColors`.
- [x] **T-02:** Actualizar `Typography.kt` con `Space Grotesk` (display/titulares), `DM Sans` (cuerpo/UI) y `Space Mono` (sellos/etiquetas ticket) mediante `androidx.compose.ui.text.googlefonts` (`res/values/font_certs.xml`) y fallback limpio offline a `FontFamily.SansSerif` y `FontFamily.Monospace`.
  - **Ref:** `RF-09`, `CA-09`
  - **Depende de:** `T-01`
  - **Evidencia:** Implementado `TuveraTypography` y `MonoTagStyle` en `ui/theme/Typography.kt` con fallback a `DeviceFontFamilyName("sans-serif")` / `("monospace")`.
- [x] **T-03:** Centralizar la marca **`Tuverá`** en `res/values/strings.xml`, actualizar textos de compartir/notificaciones en `IntentUtils.kt` y `NotificationHelper.kt` (eliminando restos visibles de `TalaveraCity`/`TalaGo`) y crear el icono adaptativo `ic_launcher` / `ic_launcher_round` mediante Android Vector Drawables fieles a `docs/rebranding/assets/logo_dir2_cobalto_fanzine.jpg` (sin alterar `applicationId`).
  - **Ref:** `RF-09`, `CA-09`
  - **Depende de:** `T-01`
  - **Evidencia:** Actualizados `res/values/strings.xml`, `res/values-en/strings.xml`, `IntentUtils.kt`, `NotificationHelper.kt` y launcher vector drawables; verificado 0 menciones visibles a `TalaveraCity`/`TalaGo` en `res/` y `ui/`.

---

## Etapa 2 — Datos, Dominio y Fuentes Sin Servidor (`RF-01`, `RF-03`, `RF-06`, `RF-07`)

- [x] **T-04:** Crear `PlanModels.kt` (`Plan`, `PlanMomento`, `PlanVibra`, `PlanCoste`, `PlanOrigen`, `WeatherSummary`, `LocalUtilityItem`), ampliar `PuntoInteres.kt` con metadatos de duración/experiencia/coste/momento, añadir `isActionableLeisurePlan()` en `CulturalEvent.kt` y reordenar `FeedbackModels.kt` priorizando `PROPONER_PLAN`.
  - **Ref:** `RF-01`, `RF-03`, `RF-05`, `RF-06`, `RF-08`
  - **Evidencia:** Modelos y helpers implementados en `domain/model/`.
- [x] **T-05:** Crear el catálogo inicial embebido `app/src/main/assets/evergreen_plans.json` con planes reales curados (urbanos 18–35 y escapadas en Talavera, Sierra de San Vicente, La Jara y Campana de Oropesa), horarios óptimos, coste orientativo y etiquetas de vibra.
  - **Ref:** `RF-01`, `RF-03`, `CA-01`, `CA-03`
  - **Depende de:** `T-04`
  - **Evidencia:** `evergreen_plans.json` creado y cubierto por `EvergreenPlansDeserializationTest`.
- [x] **T-06:** Implementar `PlanEntities.kt` (`CachedPlanEntity`, `SavedPlanEntity`, `ScheduledReminderEntity`) y `PlanDao.kt` (`Flow` reactivo), actualizar `TalaveraCityDatabase.kt` a `version = 8`, sustituir `.fallbackToDestructiveMigration()` en `DatabaseModule.kt` por `MIGRATION_7_8` conservando `saved_events`, y ampliar `SettingsDataStore.kt` con `selectedInterests`, `preferredZone` y `themeMode`.
  - **Ref:** `RF-03`, `RF-07`, `RF-09`, `CA-03`, `CA-07`
  - **Depende de:** `T-04`
  - **Evidencia:** Entidades, DAO, `MIGRATION_7_8` y `SettingsDataStore` implementados + `EntityMappingTest`.
- [x] **T-07:** Implementar `StaticPlansApiService.kt` (con URL estática parametrizada como constante vacía/desactivada por defecto hasta configurar GitHub Pages, evitando 404), `OpenMeteoApiService.kt`, actualización de `NetworkModule.kt` (`HttpLoggingInterceptor.Level.NONE` en release, `BASIC` en debug), refinamiento de `TalaveraRssParser.kt` (ocio vs prensa general) y repositorios `PlanRepositoryImpl.kt` + `WeatherRepositoryImpl.kt` vinculados en `RepositoryModule.kt`.
  - **Ref:** `RF-01`, `RF-03`, `RF-06`, `CA-03`, `CA-06`
  - **Depende de:** `T-05`, `T-06`
  - **Evidencia:** Servicios, parser y repositorios implementados + `PlanRepositoryImplTest`, `WeatherRepositoryImplTest`, `TalaveraRssParserTest`.
- [x] **T-08:** Implementar los casos de uso `GetTodayPlansUseCase.kt` (ordenación por relevancia temporal, preferencias locales y clima) y `PickRandomPlanUseCase.kt` (selección aleatoria sobre filtros activos sin repetir ID consecutivo cuando existan $\ge 2$ opciones).
  - **Ref:** `RF-01`, `RF-02`, `CA-01`, `CA-02`
  - **Depende de:** `T-07`
  - **Evidencia:** Casos de uso implementados + `GetTodayPlansUseCaseTest` y `PickRandomPlanUseCaseTest`.

---

## Etapa 3 — Navegación 4 Pestañas y Bienvenida Exprés (`RF-01`, `RF-09`)

- [x] **T-09:** Crear `BrandTopBar.kt` (cabecera `Tuverá` con monograma cerámico, sin avatar ni login, con búsqueda, selector de tema y acceso al Buzón Local) y `CeramicStampComponents.kt`, y rediseñar `FloatingExpressiveNavBar.kt` con barra oscura flotante `1.5.dp` anclada en `Scaffold.bottomBar` para las 4 pestañas definitivas (`Hoy`, `Explorar`, `Actualidad y Servicios`, `Mis Planes`).
  - **Ref:** `RF-09`, `CA-09`
  - **Depende de:** `T-01`, `T-02`, `T-03`
  - **Evidencia:** Implementados `BrandTopBar.kt` (288 líneas), `CeramicStampComponents.kt` (395 líneas) y `FloatingExpressiveNavBar.kt` (253 líneas) con `@Preview` Light/Dark.
- [x] **T-10:** Actualizar `Routes.kt` y `NavGraph.kt` con las 4 rutas de primer nivel, `Route.PlanDetail(planId)`, `Route.PoiDetail(poiId)`, `Route.EventDetail(eventId)`, `Route.Feedback`, `Route.Welcome` y `Route.Splash`, preservando estado de pestañas y gestos atrás.
  - **Ref:** `RF-01`, `RF-04`, `RF-05`, `RF-06`, `RF-07`, `CA-01`, `CA-11`
  - **Depende de:** `T-09`
  - **Evidencia:** `Routes.kt`, `NavGraph.kt` (`TuveraNavGraph`) y `MainActivity.kt` (reactivo a `ThemeModePreference`) cableados y limpios de pantallas legadas.
- [x] **T-11:** Adaptar `StartupViewModel.kt`, `SplashScreen.kt` y `WelcomeScreen.kt` (`< 400` líneas) a la bienvenida exprés de 1 pantalla con selector local de intereses/zona, botón saltar en 1 toque y nuevo branding `Tuverá`.
  - **Ref:** `RF-09`, `CA-01`, `CA-09`
  - **Depende de:** `T-06`, `T-09`, `T-10`
  - **Evidencia:** `StartupViewModel.kt` (162 líneas), `SplashScreen.kt` (197 líneas), `WelcomeScreen.kt` (238 líneas) y `StartupViewModelTest.kt`.

---

## Etapa 4 — Pantalla Estrella `"¿Qué hago hoy?"` y Ficha de Plan (`RF-01`, `RF-02`, `RF-04`)

- [x] **T-12:** Crear `HoyViewModel.kt` con `@Immutable HoyUiState`, observación de `PlanRepository` + `SettingsDataStore`, filtros combinables (`PlanMomento`, `PlanVibra`, búsqueda con `SavedStateHandle`), resumen climático silencioso (`WeatherRepository`), `"Sorpréndeme"` (`PickRandomPlanUseCase`) y banda compacta de máximo 3 titulares RSS.
  - **Ref:** `RF-01`, `RF-02`, `RF-06`, `CA-01`, `CA-02`, `CA-03`, `CA-11`
  - **Depende de:** `T-08`
  - **Evidencia:** `HoyViewModel.kt` (311 líneas) y `HoyViewModelTest.kt` (JUnit 5 + MockK + Turbine).
- [x] **T-13:** Implementar `HoyScreen.kt` y subcomponentes modulares (`< 400` líneas por archivo) en estética `Cobalto Fanzine`: selector temporal, chips de vibra, chip climático, botón `"Sorpréndeme"`, Bento Hero 2x1 con bordes `1.5.dp`, escapadas comarcales, bloque compacto de 3 noticias y estados vacío/offline no bloqueantes.
  - **Ref:** `RF-01`, `RF-02`, `RF-06`, `CA-01`, `CA-02`, `CA-09`
  - **Depende de:** `T-09`, `T-10`, `T-12`
  - **Evidencia:** `HoyScreen.kt` (379 líneas), `HoyFiltersAndSurprise.kt` (309 líneas), `HoyComponents.kt` (256 líneas) y `HoySupportBlocks.kt` (155 líneas).
- [x] **T-14:** Implementar `PlanDetailViewModel.kt` y `PlanDetailScreen.kt` (`< 400` líneas) con tags `Space Mono`, acciones de guardar, compartir por sistema, abrir en mapas externos, programar recordatorio local (solicitando `POST_NOTIFICATIONS` solo bajo demanda) y audio-guía TTS discreta con liberación en `onDispose`.
  - **Ref:** `RF-04`, `CA-04`, `CA-11`
  - **Depende de:** `T-07`, `T-10`
  - **Evidencia:** `PlanDetailViewModel.kt` (169 líneas), `PlanDetailScreen.kt` (363 líneas), `PlanDetailComponents.kt` (278 líneas) y `PlanDetailViewModelTest.kt`.

---

## Etapa 5 — Explorar, Actualidad y Servicios, Mis Planes, Buzón y Widget (`RF-05`, `RF-06`, `RF-07`, `RF-08`, `RF-10`)

- [x] **T-15:** Evolucionar `ExplorationViewModel.kt`, `ExplorationScreen.kt` y crear `ExplorationListView.kt` (`< 400` líneas por archivo) con toggle `Mapa / Lista`, filtros por demarcación, duración y tipo de experiencia, estética `Cobalto Fanzine` en pines/sheet y adaptación de `PoiDetailScreen.kt`.
  - **Ref:** `RF-05`, `CA-05`, `CA-11`
  - **Depende de:** `T-04`, `T-09`, `T-10`
  - **Evidencia:** `ExplorationViewModel.kt` (312), `ExplorationScreen.kt` (313), `ExplorationListView.kt` (354), `ExplorationComponents.kt` (283), `PoiDetailScreen.kt` (388), `PoiDetailComponents.kt` (356) y `ExplorationViewModelTest.kt`.
- [x] **T-16:** Implementar `NewsServicesViewModel.kt` y `NewsServicesScreen.kt` (`< 400` líneas) integrando la tarjeta `"Utilidades Talavera"` (farmacias 24h, buses/búho, agenda municipal, Buzón Local) y el feed RSS de los últimos 15 días con lectura limpia in-app (`EventDetailScreen.kt` adaptado a `Cobalto Fanzine`).
  - **Ref:** `RF-06`, `CA-06`, `CA-09`
  - **Depende de:** `T-07`, `T-09`, `T-10`
  - **Evidencia:** `NewsServicesViewModel.kt` (230), `NewsServicesScreen.kt` (335), `NewsServicesComponents.kt` (275), `EventDetailScreen.kt` (331), `EventDetailBody.kt` (359) y `NewsServicesViewModelTest.kt`.
- [x] **T-17:** Implementar `SavedPlansViewModel.kt` y `SavedPlansScreen.kt` (`< 400` líneas) con segmentos offline `Para hacer`, `Rutas` y `Lecturas` (preservando `saved_events` migrados), listado de recordatorios activos y Snackbar `"Deshacer"`.
  - **Ref:** `RF-07`, `CA-07`
  - **Depende de:** `T-06`, `T-09`, `T-10`
  - **Evidencia:** `SavedPlansViewModel.kt` (135), `SavedPlansScreen.kt` (334), `SavedPlansComponents.kt` (362) y `SavedPlansViewModelTest.kt`.
- [x] **T-18:** Adaptar `FeedbackScreen.kt` y `FeedbackViewModel.kt` al diseño `Cobalto Fanzine` y voz de `Tuverá` para proponer planes/eventos (manteniendo validación `10..500` y prevención de envíos duplicados), y actualizar `EventWidgetProvider.kt` + su layout XML al plan destacado vigente y marca `Tuverá`.
  - **Ref:** `RF-08`, `RF-10`, `CA-08`, `CA-10`
  - **Depende de:** `T-03`, `T-04`, `T-07`
  - **Evidencia:** `FeedbackViewModel.kt` (145), `FeedbackScreen.kt` (380), `EventWidgetProvider.kt` (131), `event_widget_layout.xml`, `FeedbackViewModelTest.kt` y `WidgetFormatterTest.kt`.

---

## Etapa 6 — QA, Regresión y Validación Final (`CA-01`..`CA-11`)

- [x] **T-19:** Auditar cumplimiento de `AGENTS.md` (ningún Composable `> 400` líneas, `UiState` inmutables, cero menciones visibles a `TalaveraCity`/`TalaGo`, contraste Light/Dark y áreas táctiles $\ge 48.\text{dp}$) y ejecutar la puerta completa de Gradle sin errores ni tests omitidos:
  - `.\gradlew.bat :app:compileDebugKotlin`
  - `.\gradlew.bat :app:testDebugUnitTest`
  - `.\gradlew.bat :app:lintDebug`
  - `.\gradlew.bat :app:assembleDebug`
  - **Ref:** `CA-01`..`CA-11`
  - **Depende de:** `T-11`, `T-13`, `T-14`, `T-15`, `T-16`, `T-17`, `T-18`
  - **Evidencia QA:** Puerta Gradle en verde tras los últimos cambios: `:app:compileDebugKotlin` (`BUILD SUCCESSFUL`), `:app:testDebugUnitTest` (**44 suites, 227 tests, 0 failures, 0 errors, 0 skipped**), `:app:lintDebug` (`BUILD SUCCESSFUL`, 0 errores) y `:app:assembleDebug` (`BUILD SUCCESSFUL`). Verificado en PowerShell que ningún archivo en `ui/` alcanza 400 líneas (máx. `CeramicStampComponents.kt` con 375 líneas) y `0` textos visibles con `TalaveraCity`/`TalaGo` en `ui/`, `res/`, `assets/`, `navigation/`, `MainActivity.kt` y `util/`. Pendiente revisión final de `@revisor`.
- [x] **T-20:** Validar en emulador o dispositivo físico Android los escenarios reales de `CA-01..CA-11`: bienvenida exprés, filtros y `"Sorpréndeme"` en `Hoy`, alternancia Mapa/Lista en `Explorar` (`osmdroid`), `Mis Planes` en modo avión + `"Deshacer"`, denegación de permisos de ubicación/notificaciones, rotación/segundo plano/`fontScale` grande, retorno desde Chrome Custom Tabs/Mapas y actualización del `AppWidget` en escritorio.
  - **Ref:** `CA-01`..`CA-11`
  - **Depende de:** `T-19`
  - **Evidencia:** Validado en móvil físico `2412DPC0AG` (`rodin_eea`, Android 17) tras `installDebug`: `Hoy` (titular RSS destacado, filtros en 1 fila, temperatura `13°C`), `Explorar` (mapa `osmdroid` acotado, `18 ENCLAVES`, carrusel inferior compacto), `Actualidad y Servicios` (`Utilidades Talavera` + 60 crónicas RSS) y `Mis Planes` (`Para hacer / Rutas / Lecturas`, badge `OFFLINE OK`), sin errores en `logcat` (`AndroidRuntime:E`).
