# TASKS: Rebranding integral a Tuverá y experiencia "¿Qué hago hoy?"

**SPEC:** `docs/features/rebranding/SPEC.md` (`Aprobada`)  
**PLAN:** `docs/features/rebranding/PLAN.md` (`Aprobado`)  
**Diseño de referencia:** `.agent/skills/cobalto-fanzine-design/SKILL.md` · `docs/rebranding/VISUAL.md`  
**Voz y microcopy:** `.agent/skills/tuvera-brand-voice/SKILL.md` · `docs/rebranding/BRAND.md`  
**Estado:** Pendiente (`T-01`..`T-20`)

---

## Leyenda
- `[ ]` Pendiente · `[~]` En curso · `[x]` Completada con evidencia verificada

---

## Etapa 1 — Tema `Cobalto Fanzine` y Recursos de Marca (`RF-09`)

- [ ] **T-01:** Actualizar `Color.kt`, `Theme.kt` (`dynamicColor = false`, soporte claro/oscuro y preferencia de tema), `Shapes.kt` (`6.dp`, `8.dp`, `16.dp`, `24.dp`, `28.dp`, `PillShape`) y `ExpressiveMotion.kt` con los tokens exactos de Dirección 2 `Cobalto Fanzine`.
  - **Ref:** `RF-09`, `CA-09`
  - **Verificación prevista:** `@Preview` Light/Dark del sistema de diseño + `.\gradlew.bat :app:compileDebugKotlin`.
- [ ] **T-02:** Actualizar `Typography.kt` con `Space Grotesk` (display/titulares), `DM Sans` (cuerpo/UI) y `Space Mono` (sellos/etiquetas ticket) mediante `androidx.compose.ui.text.googlefonts` (`res/values/font_certs.xml`) y fallback limpio offline a `FontFamily.SansSerif` y `FontFamily.Monospace`.
  - **Ref:** `RF-09`, `CA-09`
  - **Depende de:** `T-01`
  - **Verificación prevista:** `@Preview` tipográfico con `fontScale = 1.3f` + `.\gradlew.bat :app:compileDebugKotlin`.
- [ ] **T-03:** Centralizar la marca **`Tuverá`** en `res/values/strings.xml`, actualizar textos de compartir/notificaciones en `IntentUtils.kt` y `NotificationHelper.kt` (eliminando restos visibles de `TalaveraCity`/`TalaGo`) y crear el icono adaptativo `ic_launcher` / `ic_launcher_round` mediante Android Vector Drawables fieles a `docs/rebranding/assets/logo_dir2_cobalto_fanzine.jpg` (sin alterar `applicationId`).
  - **Ref:** `RF-09`, `CA-09`
  - **Depende de:** `T-01`
  - **Verificación prevista:** Inspección de recursos `strings.xml` y `mipmap-*` + `.\gradlew.bat :app:lintDebug :app:compileDebugKotlin`.

---

## Etapa 2 — Datos, Dominio y Fuentes Sin Servidor (`RF-01`, `RF-03`, `RF-06`, `RF-07`)

- [ ] **T-04:** Crear `PlanModels.kt` (`Plan`, `PlanMomento`, `PlanVibra`, `PlanCoste`, `PlanOrigen`, `WeatherSummary`, `LocalUtilityItem`), ampliar `PuntoInteres.kt` con metadatos de duración/experiencia/coste/momento, añadir `isActionableLeisurePlan()` en `CulturalEvent.kt` y reordenar `FeedbackModels.kt` priorizando `PROPONER_PLAN`.
  - **Ref:** `RF-01`, `RF-03`, `RF-05`, `RF-06`, `RF-08`
  - **Verificación prevista:** Compilación de dominio + `.\gradlew.bat :app:compileDebugKotlin`.
- [ ] **T-05:** Crear el catálogo inicial embebido `app/src/main/assets/evergreen_plans.json` con planes reales curados (urbanos 18–35 y escapadas en Talavera, Sierra de San Vicente, La Jara y Campana de Oropesa), horarios óptimos, coste orientativo y etiquetas de vibra.
  - **Ref:** `RF-01`, `RF-03`, `CA-01`, `CA-03`
  - **Depende de:** `T-04`
  - **Verificación prevista:** Test unitario de deserialización completa con `kotlinx.serialization` sin campos nulos inesperados (`.\gradlew.bat :app:testDebugUnitTest`).
- [ ] **T-06:** Implementar `PlanEntities.kt` (`CachedPlanEntity`, `SavedPlanEntity`, `ScheduledReminderEntity`) y `PlanDao.kt` (`Flow` reactivo), actualizar `TalaveraCityDatabase.kt` a `version = 8`, sustituir `.fallbackToDestructiveMigration()` en `DatabaseModule.kt` por `MIGRATION_7_8` conservando `saved_events`, y ampliar `SettingsDataStore.kt` con `selectedInterests`, `preferredZone` y `themeMode`.
  - **Ref:** `RF-03`, `RF-07`, `RF-09`, `CA-03`, `CA-07`
  - **Depende de:** `T-04`
  - **Verificación prevista:** `EntityMappingTest` y test de migración/persistencia Room en `.\gradlew.bat :app:testDebugUnitTest`.
- [ ] **T-07:** Implementar `StaticPlansApiService.kt` (con URL estática parametrizada como constante vacía/desactivada por defecto hasta configurar GitHub Pages, evitando 404), `OpenMeteoApiService.kt`, actualización de `NetworkModule.kt` (`HttpLoggingInterceptor.Level.NONE` en release, `BASIC` en debug), refinamiento de `TalaveraRssParser.kt` (ocio vs prensa general) y repositorios `PlanRepositoryImpl.kt` + `WeatherRepositoryImpl.kt` vinculados en `RepositoryModule.kt`.
  - **Ref:** `RF-01`, `RF-03`, `RF-06`, `CA-03`, `CA-06`
  - **Depende de:** `T-05`, `T-06`
  - **Verificación prevista:** `PlanRepositoryImplTest`, `WeatherRepositoryImplTest` y `TalaveraRssParserTest` en `.\gradlew.bat :app:testDebugUnitTest`.
- [ ] **T-08:** Implementar los casos de uso `GetTodayPlansUseCase.kt` (ordenación por relevancia temporal, preferencias locales y clima) y `PickRandomPlanUseCase.kt` (selección aleatoria sobre filtros activos sin repetir ID consecutivo cuando existan $\ge 2$ opciones).
  - **Ref:** `RF-01`, `RF-02`, `CA-01`, `CA-02`
  - **Depende de:** `T-07`
  - **Verificación prevista:** `GetTodayPlansUseCaseTest` y `PickRandomPlanUseCaseTest` en `.\gradlew.bat :app:testDebugUnitTest`.

---

## Etapa 3 — Navegación 4 Pestañas y Bienvenida Exprés (`RF-01`, `RF-09`)

- [ ] **T-09:** Crear `BrandTopBar.kt` (cabecera `Tuverá` con monograma cerámico, sin avatar ni login, con búsqueda, selector de tema y acceso al Buzón Local) y `CeramicStampComponents.kt`, y rediseñar `FloatingExpressiveNavBar.kt` con barra oscura flotante `1.5.dp` anclada en `Scaffold.bottomBar` para las 4 pestañas definitivas (`Hoy`, `Explorar`, `Actualidad y Servicios`, `Mis Planes`).
  - **Ref:** `RF-09`, `CA-09`
  - **Depende de:** `T-01`, `T-02`, `T-03`
  - **Verificación prevista:** `@Preview` Light/Dark con barra anclada + `.\gradlew.bat :app:compileDebugKotlin`.
- [ ] **T-10:** Actualizar `Routes.kt` y `NavGraph.kt` con las 4 rutas de primer nivel, `Route.PlanDetail(planId)`, `Route.PoiDetail(poiId)`, `Route.EventDetail(eventId)`, `Route.Feedback`, `Route.Welcome` y `Route.Splash`, preservando estado de pestañas y gestos atrás.
  - **Ref:** `RF-01`, `RF-04`, `RF-05`, `RF-06`, `RF-07`, `CA-01`, `CA-11`
  - **Depende de:** `T-09`
  - **Verificación prevista:** `.\gradlew.bat :app:compileDebugKotlin`.
- [ ] **T-11:** Adaptar `StartupViewModel.kt`, `SplashScreen.kt` y `WelcomeScreen.kt` (`< 400` líneas) a la bienvenida exprés de 1 pantalla con selector local de intereses/zona, botón saltar en 1 toque y nuevo branding `Tuverá`.
  - **Ref:** `RF-09`, `CA-01`, `CA-09`
  - **Depende de:** `T-06`, `T-09`, `T-10`
  - **Verificación prevista:** `StartupViewModelTest` (`.\gradlew.bat :app:testDebugUnitTest`) + `@Preview` Light/Dark.

---

## Etapa 4 — Pantalla Estrella `"¿Qué hago hoy?"` y Ficha de Plan (`RF-01`, `RF-02`, `RF-04`)

- [ ] **T-12:** Crear `HoyViewModel.kt` con `@Immutable HoyUiState`, observación de `PlanRepository` + `SettingsDataStore`, filtros combinables (`PlanMomento`, `PlanVibra`, búsqueda con `SavedStateHandle`), resumen climático silencioso (`WeatherRepository`), `"Sorpréndeme"` (`PickRandomPlanUseCase`) y banda compacta de máximo 3 titulares RSS.
  - **Ref:** `RF-01`, `RF-02`, `RF-06`, `CA-01`, `CA-02`, `CA-03`, `CA-11`
  - **Depende de:** `T-08`
  - **Verificación prevista:** `HoyViewModelTest` con Turbine y MockK (`.\gradlew.bat :app:testDebugUnitTest`).
- [ ] **T-13:** Implementar `HoyScreen.kt` y subcomponentes modulares (`< 400` líneas por archivo) en estética `Cobalto Fanzine`: selector temporal, chips de vibra, chip climático, botón `"Sorpréndeme"`, Bento Hero 2x1 con bordes `1.5.dp`, escapadas comarcales, bloque compacto de 3 noticias y estados vacío/offline no bloqueantes.
  - **Ref:** `RF-01`, `RF-02`, `RF-06`, `CA-01`, `CA-02`, `CA-09`
  - **Depende de:** `T-09`, `T-10`, `T-12`
  - **Verificación prevista:** `@Preview` Light/Dark + `.\gradlew.bat :app:compileDebugKotlin`.
- [ ] **T-14:** Implementar `PlanDetailViewModel.kt` y `PlanDetailScreen.kt` (`< 400` líneas) con tags `Space Mono`, acciones de guardar, compartir por sistema, abrir en mapas externos, programar recordatorio local (solicitando `POST_NOTIFICATIONS` solo bajo demanda) y audio-guía TTS discreta con liberación en `onDispose`.
  - **Ref:** `RF-04`, `CA-04`, `CA-11`
  - **Depende de:** `T-07`, `T-10`
  - **Verificación prevista:** `PlanDetailViewModelTest` (`.\gradlew.bat :app:testDebugUnitTest`) + `@Preview` Light/Dark.

---

## Etapa 5 — Explorar, Actualidad y Servicios, Mis Planes, Buzón y Widget (`RF-05`, `RF-06`, `RF-07`, `RF-08`, `RF-10`)

- [ ] **T-15:** Evolucionar `ExplorationViewModel.kt`, `ExplorationScreen.kt` y crear `ExplorationListView.kt` (`< 400` líneas por archivo) con toggle `Mapa / Lista`, filtros por demarcación, duración y tipo de experiencia, estética `Cobalto Fanzine` en pines/sheet y adaptación de `PoiDetailScreen.kt`.
  - **Ref:** `RF-05`, `CA-05`, `CA-11`
  - **Depende de:** `T-04`, `T-09`, `T-10`
  - **Verificación prevista:** `ExplorationViewModelTest` ampliado (`.\gradlew.bat :app:testDebugUnitTest`) + `@Preview` Light/Dark.
- [ ] **T-16:** Implementar `NewsServicesViewModel.kt` y `NewsServicesScreen.kt` (`< 400` líneas) integrando la tarjeta `"Utilidades Talavera"` (farmacias 24h, buses/búho, agenda municipal, Buzón Local) y el feed RSS de los últimos 15 días con lectura limpia in-app (`EventDetailScreen.kt` adaptado a `Cobalto Fanzine`).
  - **Ref:** `RF-06`, `CA-06`, `CA-09`
  - **Depende de:** `T-07`, `T-09`, `T-10`
  - **Verificación prevista:** `NewsServicesViewModelTest` (`.\gradlew.bat :app:testDebugUnitTest`) + `@Preview` Light/Dark.
- [ ] **T-17:** Implementar `SavedPlansViewModel.kt` y `SavedPlansScreen.kt` (`< 400` líneas) con segmentos offline `Para hacer`, `Rutas` y `Lecturas` (preservando `saved_events` migrados), listado de recordatorios activos y Snackbar `"Deshacer"`.
  - **Ref:** `RF-07`, `CA-07`
  - **Depende de:** `T-06`, `T-09`, `T-10`
  - **Verificación prevista:** `SavedPlansViewModelTest` (`.\gradlew.bat :app:testDebugUnitTest`) + `@Preview` Light/Dark.
- [ ] **T-18:** Adaptar `FeedbackScreen.kt` y `FeedbackViewModel.kt` al diseño `Cobalto Fanzine` y voz de `Tuverá` para proponer planes/eventos (manteniendo validación `10..500` y prevención de envíos duplicados), y actualizar `EventWidgetProvider.kt` + su layout XML al plan destacado vigente y marca `Tuverá`.
  - **Ref:** `RF-08`, `RF-10`, `CA-08`, `CA-10`
  - **Depende de:** `T-03`, `T-04`, `T-07`
  - **Verificación prevista:** `FeedbackViewModelTest` + test unitario de formateo del widget (`.\gradlew.bat :app:testDebugUnitTest`).

---

## Etapa 6 — QA, Regresión y Validación Final (`CA-01`..`CA-11`)

- [ ] **T-19:** Auditar cumplimiento de `AGENTS.md` (ningún Composable `> 400` líneas, `UiState` inmutables, cero menciones visibles a `TalaveraCity`/`TalaGo`, contraste Light/Dark y áreas táctiles $\ge 48.\text{dp}$) y ejecutar la puerta completa de Gradle sin errores ni tests omitidos:
  - `.\gradlew.bat :app:compileDebugKotlin`
  - `.\gradlew.bat :app:testDebugUnitTest`
  - `.\gradlew.bat :app:lintDebug`
  - `.\gradlew.bat :app:assembleDebug`
  - **Ref:** `CA-01`..`CA-11`
  - **Depende de:** `T-11`, `T-13`, `T-14`, `T-15`, `T-16`, `T-17`, `T-18`
  - **Verificación prevista:** Registro de salida en verde de los 4 comandos oficiales de Gradle y conteo de líneas de archivos UI.
- [ ] **T-20:** Validar en emulador o dispositivo físico Android los escenarios reales de `CA-01..CA-11`: bienvenida exprés, filtros y `"Sorpréndeme"` en `Hoy`, alternancia Mapa/Lista en `Explorar` (`osmdroid`), `Mis Planes` en modo avión + `"Deshacer"`, denegación de permisos de ubicación/notificaciones, rotación/segundo plano/`fontScale` grande, retorno desde Chrome Custom Tabs/Mapas y actualización del `AppWidget` en escritorio.
  - **Ref:** `CA-01`..`CA-11`
  - **Depende de:** `T-19`
  - **Verificación prevista:** Capturas y checklist verificado en dispositivo/emulador de los 11 criterios de aceptación.
