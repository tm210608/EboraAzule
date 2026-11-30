# PLAN: Rebranding integral y experiencia principal "¿Qué hago hoy?"

**SPEC de referencia:** `docs/features/rebranding/SPEC.md`
**Versión de la spec revisada:** Aprobada sin cambios tras Fase 1 (commit base `3b202e0` + actualización de estado a `Aprobada` en Fase 2a)
**Estado:** Aprobado <!-- Borrador | En revisión | Aprobado -->

<!-- PARA LA PERSONA
Copia esta plantilla como PLAN.md junto a la SPEC.md aprobada.
Este documento define la solución técnica. Una vez revisado, el agente puede
derivar TASKS.md con tareas, dependencias y comprobaciones.
-->

<!-- PARA EL AGENTE
- Lee la SPEC.md aprobada, las instrucciones del proyecto y MOBILE_GUIDELINES.md.
  Si falta un documento necesario o la spec no está aprobada, indícalo antes de avanzar.
- Inspecciona el repositorio. Referencia rutas verificadas y distingue las nuevas propuestas.
- Propón una solución proporcional al alcance y coherente con el proyecto.
  Reutiliza lo existente y justifica nuevas dependencias o cambios de arquitectura.
- Distingue hechos, decisiones confirmadas y propuestas. Consulta las decisiones
  no resueltas; haz pocas preguntas por vez y actualiza el plan con las respuestas.
- Referencia los requisitos y criterios por su ID, sin copiar toda la spec.
- Si una decisión cambia el comportamiento o alcance, vuelve a la spec y solicita
  confirmación. No resuelvas una duda de producto mediante una suposición técnica.
- Conserva estos comentarios. No implementes durante la planificación.
- Solicita aprobación antes de marcar el plan como Aprobado. La autorización
  para implementar debe ser explícita; no se deduce del estado de los documentos.
-->

## Contexto técnico verificado

La base actual (`com.talaveracity.app`) opera sobre un módulo único `:app` con Kotlin `2.2.10`, AGP `9.2.1`, `compileSdk = 37`, `minSdk = 24`, Jetpack Compose BOM `2024.09.00`, Navigation 3 Type-Safe (`1.1.1`), Room (`2.7.0` con KSP), Dagger Hilt (`2.55`), Retrofit (`2.12.0`) + `kotlinx.serialization`, Coil (`2.7.0`), `androidx.browser` (`1.8.0`) y `osmdroid-android` (`6.1.20`).

| Componente o archivo existente | Ruta verificada | Responsabilidad y uso previsto |
| --- | --- | --- |
| Punto de entrada y Edge-to-Edge | `app/src/main/java/com/talaveracity/app/MainActivity.kt` | Configura `enableEdgeToEdge()` y monta el grafo de navegación dentro del tema Compose. Se adaptará al nuevo tema `Cobalto Fanzine` y preferencia claro/oscuro. |
| Navegación Type-Safe (Nav 3) | `app/src/main/java/com/talaveracity/app/navigation/Routes.kt` y `NavGraph.kt` | Define `@Serializable sealed interface Route : NavKey` y `rememberNavBackStack`. Se evolucionará hacia las 4 pestañas definitivas (`Hoy`, `Explorar`, `Actualidad y Servicios`, `Mis Planes`) y `PlanDetail`. |
| Barra flotante y cabecera | `app/src/main/java/com/talaveracity/app/ui/components/FloatingExpressiveNavBar.kt`, `TalaGoTopBar.kt`, `TalaGoEmblem.kt` | Definen `NavSection` (hoy `HOY`, `MAPA`, `AGENDA`, `GUARDADOS`) y cabecera de marca `TalaGo`. Se adaptarán a `Cobalto Fanzine` (borde `1.5.dp`, `Tuverá`, sin avatar/login). |
| Sistema visual y tema | `app/src/main/java/com/talaveracity/app/ui/theme/Color.kt`, `Theme.kt`, `Typography.kt`, `Shapes.kt`, `ExpressiveMotion.kt` | Implementan actualmente `TalaveraCityTheme` (`dynamicColor = false`), `Bricolage Grotesque` + `Plus Jakarta Sans` vía Google Fonts (`font_certs.xml`) y `TalaveraCityShapes`. Se sustituirán tokens por Dirección 2 `Cobalto Fanzine`. |
| Arranque y bienvenida | `app/src/main/java/com/talaveracity/app/ui/viewmodel/StartupViewModel.kt`, `SplashScreen.kt`, `WelcomeScreen.kt`, `data/local/SettingsDataStore.kt` | Resuelven `isFirstRun` en DataStore y muestran la bienvenida Bento. Se ampliará `SettingsDataStore` con intereses, zona y tema locales (sin cuenta). |
| Portada y noticias RSS | `app/src/main/java/com/talaveracity/app/ui/viewmodel/EventsViewModel.kt`, `CulturalEventsScreen.kt`, `EventDetailViewModel.kt`, `EventDetailScreen.kt` | Cargan RSS, filtran últimos 15 días, buscan sin tildes y enriquecen artículos cortos. Su lógica de prensa pasará a la pestaña de apoyo `Actualidad y Servicios`, mientras `Hoy` alojará el hub de planes. |
| Parser y repositorio cultural | `app/src/main/java/com/talaveracity/app/data/remote/TalaveraRssParser.kt`, `ArticleContentExtractor.kt`, `CulturalApiService.kt`, `data/repository/CulturalRepositoryImpl.kt` | Descargan concurrentemente los 5 feeds RSS (*La Voz del Tajo*, *LOVE Talavera*, *Cover Talavera*), extraen texto largo y gestionan Room (`CachedEventEntity` / `SavedEventEntity`). Se reutilizan para noticias y extracción de eventos de ocio. |
| Persistencia local Room | `app/src/main/java/com/talaveracity/app/data/local/TalaveraCityDatabase.kt`, `EventDao.kt`, `di/DatabaseModule.kt` | Base `TalaveraCity_database` en `version = 7` con `fallbackToDestructiveMigration()`. Se migrará a `version = 8` con migración explícita para preservar `saved_events`. |
| Exploración comarcal y POIs | `app/src/main/java/com/talaveracity/app/domain/model/PuntoInteres.kt`, `ExplorationViewModel.kt`, `ExplorationScreen.kt`, `PoiDetailScreen.kt`, `OsmComarcaMap.kt`, `ComarcaImageResolver.kt` | Contienen 18 enclaves en 4 zonas (`ZonaGuia`), imágenes locales en `res/drawable-nodpi/`, audio-guía TTS y mapa OSM. Se añade vista Lista y filtros de duración/tipo manteniendo audio-guía discreta. |
| Guardados offline | `app/src/main/java/com/talaveracity/app/ui/viewmodel/SavedViewModel.kt`, `SavedNewsScreen.kt` | Observan `Flow` de Room offline y ofrecen Snackbar con "Deshacer". Evoluciona a `Mis Planes` (`Para hacer`, `Rutas`, `Lecturas` + recordatorios). |
| Buzón ciudadano | `app/src/main/java/com/talaveracity/app/ui/viewmodel/FeedbackViewModel.kt`, `FeedbackScreen.kt`, `GoogleFormsFeedbackApi.kt`, `FeedbackRepositoryImpl.kt` | Envía propuestas a Google Forms con `SavedStateHandle` y validación `10..500` caracteres. Se reutiliza añadiendo categoría/enfoque para proponer planes de finde. |
| Widget y recordatorios | `app/src/main/java/com/talaveracity/app/ui/widget/EventWidgetProvider.kt`, `util/NotificationHelper.kt`, `util/AlarmReceiver.kt`, `util/IntentUtils.kt` | Gestionan widget de escritorio, notificaciones locales (`POST_NOTIFICATIONS` / `AlarmManager`), Chrome Custom Tabs y compartir. Se orientará el widget y los textos al plan vigente y `Tuverá`. |
| Recursos y configuración | `app/src/main/res/values/strings.xml`, `themes.xml`, `colors.xml`, `gradle/libs.versions.toml`, `app/build.gradle.kts` | Centralizan nombre de app, certificados Google Fonts y catálogo de dependencias. `Tuverá` quedará centralizado en `strings.xml` sin alterar `applicationId`. |

**Convenciones y patrón de referencia:**
- Reglas del proyecto (`AGENTS.md`, `docs/ARCHITECTURE.md`, `docs/HILT_DI_GUIDE.md`, `docs/MOBILE_GUIDELINES.md`): Clean Architecture + MVVM + UDF inmutable (`val` únicamente en `UiState`, `collectAsStateWithLifecycle()`), `@HiltViewModel`, archivos UI `< 400` líneas con separación `*Screen` / `*Content` + `@Preview` Light/Dark, Navigation 3 Type-Safe (`NavKey`) y pruebas unitarias con JUnit 5 + MockK + Turbine (`useJUnitPlatform()`).
- Sistema de diseño oficial del rebranding: `.agent/skills/cobalto-fanzine-design/SKILL.md` y `docs/rebranding/VISUAL.md` (Dirección 2 `Cobalto Fanzine`, bordes manganeso `1.5.dp`, `Space Grotesk` + `DM Sans` + `Space Mono`, `logo_dir2_cobalto_fanzine.jpg`), sustituyendo a `material3-expressive-talavera`.
- Decisiones de producto confirmadas por el cliente sobre `PRODUCT.md` (`D1–D7`, equivalentes a `PENDIENTE-01..06` en `SPEC.md`):
  - **D1:** Barra inferior flotante de 4 pestañas (`Hoy`, `Explorar`, `Actualidad y Servicios`, `Mis Planes`).
  - **D2:** Bloque compacto de apoyo con máximo 3 titulares RSS al final del scroll de `Hoy`.
  - **D3:** Bienvenida exprés en 1 pantalla interactiva (intereses + zona local, saltable en 1 toque).
  - **D4:** Fuentes de planes sin servidor en esquema híbrido (catálogo evergreen embebido + reclasificación RSS + JSON estático ligero en GitHub Pages/CDN gratuito con caché Room).
  - **D5:** Chip ligero meteorológico vía Open-Meteo (sin API key) con degradación silenciosa sin red.
  - **D6:** Audio-guías TTS mantenidas como acción secundaria discreta en fichas de rutas/monumentos y lecturas largas.
  - **D7:** Tarjeta compacta `"Utilidades Talavera"` (farmacias de guardia, buses/búho, agenda municipal y Buzón Local) dentro de `Actualidad y Servicios`.

## Solución propuesta

La solución reorienta la capa de dominio, datos y presentación hacia el concepto central **`Plan`** sin levantar servidor propio ni requerir cuentas de usuario, manteniendo `CulturalEvent` y `PuntoInteres` como piezas compatibles dentro del ecosistema offline-first:

```text
Fuentes sin servidor (D4 / D5)                 Dominio & Casos de Uso                UI Cobalto Fanzine (Nav 3 - 4 tabs)
──────────────────────────────                 ──────────────────────                ───────────────────────────────────
1. Catálogo Evergreen (assets JSON/Kotlin) ──┐
2. Cartelera semanal (JSON estático remoto) ─┼─▶ PlanRepositoryImpl (Room SSOT) ──▶ HoyViewModel ("¿Qué hago hoy?")
3. RSS locales reclasificados (ocio/cultura) ┘     + RandomPlan / Filtros            ├─ PlanDetailScreen (RF-04)
4. Open-Meteo (clima actual sin API key) ───────▶ WeatherRepository (caché breve) ───┘
5. 5 Feeds RSS locales (15 días) ───────────────▶ CulturalRepositoryImpl ───────────▶ NewsServicesViewModel (RF-06)
6. 18+ POIs comarcales + OSM ───────────────────▶ PuntoInteres + Filter ────────────▶ ExplorationViewModel (RF-05)
7. Room (saved_plans / saved_events) ───────────▶ SavedRepository / Flow ───────────▶ SavedPlansViewModel (RF-07)
8. Google Forms existente ──────────────────────▶ FeedbackRepositoryImpl ───────────▶ FeedbackViewModel (RF-08)
```

1. **Unificación de fuentes de ocio en `PlanRepository` (RF-01, RF-03):** Se define el modelo `Plan` y un repositorio dedicado (`PlanRepositoryImpl`) que fusiona en local tres fuentes sin servidor: (a) catálogo evergreen + estacional de Talavera y comarcas embebido en la app (derivado de los 18 enclaves de `PuntoInteres` y planes urbanos 18–35); (b) archivo JSON estático remoto ligero (`StaticPlansApiService`) persistido en Room (`cached_plans`); y (c) ítems de ocio/agenda/gastro clasificados desde `TalaveraRssParser` (excluyendo noticias puramente políticas o de sucesos). Si falla la red o el JSON remoto, Room o el catálogo embebido garantizan 0 pantallas en blanco.
2. **Motor de portada `"¿Qué hago hoy?"` y `"Sorpréndeme"` (RF-01, RF-02):** `HoyViewModel` combina el catálogo de planes, las preferencias iniciales de `SettingsDataStore`, los filtros activos (franja temporal, vibra/coste, búsqueda normalizada) y un chip climático opcional de Open-Meteo (`D5`). La acción `"Sorpréndeme"` selecciona un plan aleatorio dentro del subconjunto filtrado evitando repetir consecutivamente el último mostrado. Al final del scroll de `Hoy` se incluye el bloque compacto de máximo 3 titulares RSS (`D2`) y acceso a `Actualidad y Servicios`.
3. **Navegación 3 en 4 pestañas y fichas desacopladas (RF-04, RF-05, RF-06, RF-07, RF-09):** `FloatingExpressiveNavBar` pasa a 4 secciones (`HOY`, `EXPLORAR`, `ACTUALIDAD`, `MIS_PLANES`). `ExplorationScreen` incorpora alternancia `Mapa / Lista` y filtros por zona, duración y tipo. `NewsServicesScreen` reúne la tarjeta `"Utilidades Talavera"` (`D7`) y las noticias de los últimos 15 días. `SavedPlansScreen` organiza favoritos offline en `Para hacer`, `Rutas` y `Lecturas` con deshacer inmediato y listado de recordatorios activos.
4. **Identidad `Cobalto Fanzine` y marca `Tuverá` (RF-09, RF-10):** Todo el sistema de diseño en `ui/theme/` adopta los tokens HEX claro/oscuro, bordes `1.5.dp`, radios (`16.dp`/`8.dp`/`9999.dp`) y tipografías `Space Grotesk`, `DM Sans` y `Space Mono`. El nombre comercial definitivo (**`Tuverá`**) queda centralizado en `res/values/strings.xml`, con icono adaptativo en Android Vector Drawables fiel a `logo_dir2_cobalto_fanzine.jpg`.

## Módulos y componentes afectados

**Módulos:** No aplica modularización adicional (el proyecto utiliza un único módulo `:app` según `AGENTS.md`).

| Componente o ruta | Acción | Cambio y responsabilidad | Requisito relacionado |
| --- | --- | --- | --- |
| `app/src/main/java/com/talaveracity/app/domain/model/PlanModels.kt` | Crear | Define `Plan`, `PlanMomento`, `PlanVibra`, `PlanCoste`, `PlanOrigen`, `WeatherSummary` y `LocalUtilityItem`. | RF-01, RF-02, RF-03, RF-04 |
| `app/src/main/java/com/talaveracity/app/domain/model/PuntoInteres.kt` | Modificar | Añadir metadatos de plan (`PlanExperienceType`, `DurationBucket`, `optimalMoment`, `costTag`) para filtrar en `Explorar` y nutrir escapadas de `Hoy`. | RF-03, RF-05 |
| `app/src/main/java/com/talaveracity/app/domain/model/CulturalEvent.kt` | Modificar | Alinear `NewsCategoryFilter` con pestaña de apoyo (`TODO`, `TALAVERA`, `COMARCA`, `DEPORTES`, `CULTURA`, `OCIO_GASTRO`) y helper `isActionableLeisurePlan()`. | RF-03, RF-06 |
| `app/src/main/java/com/talaveracity/app/domain/model/FeedbackModels.kt` | Modificar | Reordenar/ampliar `FeedbackCategory` poniendo primero `PROPONER_PLAN("Proponer plan o evento")` sin romper compatibilidad con Google Forms. | RF-08 |
| `app/src/main/java/com/talaveracity/app/domain/repository/PlanRepository.kt` y `WeatherRepository.kt` | Crear | Contratos de dominio para obtener/refrescar planes, detalle por id, guardados (`Flow<List<Plan>>`) y resumen meteorológico ligero. | RF-01, RF-03, RF-04, RF-07 |
| `app/src/main/java/com/talaveracity/app/domain/usecase/GetTodayPlansUseCase.kt` y `PickRandomPlanUseCase.kt` | Crear | Ordenación por relevancia temporal/clima, filtrado por momento/vibra/búsqueda y selección aleatoria sin repetición consecutiva. | RF-01, RF-02 |
| `app/src/main/java/com/talaveracity/app/data/local/PlanEntities.kt` y `PlanDao.kt` | Crear | Entidades Room `CachedPlanEntity` (`cached_plans`) y `SavedPlanEntity` (`saved_plans`) + DAO reactivo con `Flow`. | RF-03, RF-07 |
| `app/src/main/java/com/talaveracity/app/data/local/TalaveraCityDatabase.kt` y `di/DatabaseModule.kt` | Modificar | Incrementar `version = 8`, registrar `PlanDao` y definir `MIGRATION_7_8` segura (conservando `saved_events` y `cached_events` previos). | RF-03, RF-07 |
| `app/src/main/java/com/talaveracity/app/data/local/SettingsDataStore.kt` | Modificar | Añadir persistencia local de `selectedInterests: Set<String>`, `preferredZone: String` y `themeMode: ThemeModePreference` (`SYSTEM`/`LIGHT`/`DARK`). | RF-09 |
| `app/src/main/java/com/talaveracity/app/data/remote/StaticPlansApiService.kt`, `OpenMeteoApiService.kt`, `PlanDto.kt` | Crear | Endpoints Retrofit sin servidor propio para JSON estático ligero y previsión actual Open-Meteo (con timeouts cortos). | RF-01, RF-03 |
| `app/src/main/assets/evergreen_plans.json` | Crear | Catálogo inicial embebido de planes urbanos y comarcales curados para Talavera y sus 3 comarcas (respaldo 100% offline). | RF-01, RF-03 |
| `app/src/main/java/com/talaveracity/app/data/remote/TalaveraRssParser.kt` y `data/repository/CulturalRepositoryImpl.kt` | Modificar | Refinar clasificación `AGENDA` / `OCIO_GASTRO` / `CULTURA` vs prensa general (`CIUDAD`) y exponer helper hacia `PlanRepositoryImpl`. | RF-03, RF-06 |
| `app/src/main/java/com/talaveracity/app/data/repository/PlanRepositoryImpl.kt`, `WeatherRepositoryImpl.kt` y `di/RepositoryModule.kt` | Crear / Modificar | Orquestador offline-first de planes (remoto estático + RSS ocio + evergreen embebido + Room) y caché de Open-Meteo en memoria/DataStore. | RF-01, RF-03, RF-07 |
| `app/src/main/java/com/talaveracity/app/di/NetworkModule.kt` | Modificar | Proveer `StaticPlansApiService` y `OpenMeteoApiService` con timeouts prudentes y `HttpLoggingInterceptor.Level.NONE` en release (`BASIC` en debug). | RF-03 |
| `app/src/main/java/com/talaveracity/app/ui/theme/Color.kt`, `Theme.kt`, `Typography.kt`, `Shapes.kt`, `ExpressiveMotion.kt` | Modificar | Aplicar paleta `Cobalto Fanzine` Light/Dark, `Space Grotesk` / `DM Sans` / `Space Mono`, radios `16.dp`/`8.dp`/`9999.dp` y tokens de borde `1.5.dp`. | RF-09 |
| `app/src/main/java/com/talaveracity/app/navigation/Routes.kt` y `NavGraph.kt` | Modificar | Actualizar `NavGraph` a 4 pestañas principales, añadir `Route.PlanDetail(planId)`, `Route.NewsServices` y mantener `PoiDetail`, `EventDetail`, `Feedback`, `Welcome`, `Splash`. | RF-01, RF-04, RF-05, RF-06, RF-07 |
| `app/src/main/java/com/talaveracity/app/ui/components/FloatingExpressiveNavBar.kt`, `BrandTopBar.kt`, `CeramicStampComponents.kt` | Modificar / Crear | Rediseño `Cobalto Fanzine` de barra inferior oscura anclada (`Hoy`, `Explorar`, `Actualidad y Servicios`, `Mis Planes`) y TopBar con `Tuverá` + icono elegido sin avatar/login. | RF-09 |
| `app/src/main/java/com/talaveracity/app/ui/viewmodel/HoyViewModel.kt` y `ui/screens/HoyScreen.kt` (+ subcomponentes `<400` líneas) | Crear | Nueva pantalla estrella `"¿Qué hago hoy?"`: selector temporal, chips de vibra, chip climático, botón `"Sorpréndeme"`, Bento Hero, escapadas comarca y bloque compacto de 3 noticias. | RF-01, RF-02, RF-06 |
| `app/src/main/java/com/talaveracity/app/ui/viewmodel/PlanDetailViewModel.kt` y `ui/screens/PlanDetailScreen.kt` | Crear | Ficha completa de plan con badges (`Space Mono`), guardar, compartir, mapas externos, recordatorio local y audio-guía discreta opcional. | RF-04 |
| `app/src/main/java/com/talaveracity/app/ui/viewmodel/ExplorationViewModel.kt`, `ExplorationScreen.kt` y `ExplorationListView.kt` | Modificar / Crear | Añadir toggle `Mapa / Lista`, filtros de duración y tipo de experiencia, y estética `Cobalto Fanzine` en pines y bottom sheet. | RF-05 |
| `app/src/main/java/com/talaveracity/app/ui/viewmodel/NewsServicesViewModel.kt` y `ui/screens/NewsServicesScreen.kt` | Crear / Refactorizar | Reemplaza el foco principal de `CulturalEventsScreen`: bloque `"Utilidades Talavera"` (farmacias, buses/búho, agenda municipal, Buzón) + feed RSS 15 días con filtros. | RF-06, RF-08 |
| `app/src/main/java/com/talaveracity/app/ui/viewmodel/SavedPlansViewModel.kt` y `ui/screens/SavedPlansScreen.kt` | Crear / Refactorizar | Sustituye `SavedNewsScreen`: segmentos `Para hacer`, `Rutas`, `Lecturas`, recordatorios activos, acceso offline y Snackbar `"Deshacer"`. | RF-07 |
| `app/src/main/java/com/talaveracity/app/ui/viewmodel/StartupViewModel.kt`, `WelcomeScreen.kt` y `SplashScreen.kt` | Modificar | Bienvenida exprés de 1 pantalla con selector local de intereses y zona + salto en 1 toque; nueva identidad visual y logo. | RF-09 |
| `app/src/main/java/com/talaveracity/app/ui/screens/FeedbackScreen.kt` y `FeedbackViewModel.kt` | Modificar | Adaptar estética `Cobalto Fanzine`, microcopy juvenil para proponer planes/eventos y conservar validación `10..500` y `SavedStateHandle`. | RF-08, RF-09 |
| `app/src/main/java/com/talaveracity/app/ui/widget/EventWidgetProvider.kt`, `util/NotificationHelper.kt`, `util/IntentUtils.kt`, `res/values/strings.xml`, `res/mipmap-*` | Modificar | Actualizar widget para mostrar el plan destacado vigente, centralizar `Tuverá` en `strings.xml`, actualizar textos de compartir/notificaciones e icono launcher Vector Drawable. | RF-09, RF-10 |

## Datos y contratos

- **Modelos y contratos de entrada y salida:**
  - `Plan`: `id: String`, `title: String`, `summary: String`, `description: String`, `momento: PlanMomento` (`HOY`, `ESTA_NOCHE`, `ESTE_FINDE`, `CUALQUIER_DIA`), `vibras: Set<PlanVibra>` (`GRATIS`, `CON_COLEGAS`, `AIRE_LIBRE`, `TAPEO_GASTRO`, `CULTURA_MUSICA`, `ESCAPADA_COMARCA`), `coste: PlanCoste` (`GRATIS`, `LOW_COST`, `DE_PAGO`, `priceLabel: String`), `location: String`, `zona: ZonaGuia`, `durationLabel: String`, `scheduleLabel: String`, `imageUrl: String?`, `localImageRes: Int?`, `coordinates: CoordenadaGeo?`, `sourceName: String`, `sourceUrl: String?`, `origen: PlanOrigen` (`CURADO_REMOTO`, `EVERGREEN`, `RSS_OCIO`, `POI_COMARCA`), `linkedPoiId: String?`, `isFeatured: Boolean`, `publishedOrEventTimestamp: Long`.
  - `WeatherSummary`: `temperatureCelsius: Int`, `conditionLabel: String`, `isOutdoorFriendly: Boolean`, `recommendationHint: String`, `fetchedAtMillis: Long`.
  - `LocalUtilityItem`: `id: String`, `title: String`, `subtitle: String`, `actionType: UtilityActionType` (`EXTERNAL_URL`, `INTERNAL_FEEDBACK`), `target: String`.
  - Contratos de repositorio principales:
    - `PlanRepository`: `fun observePlans(): Flow<List<Plan>>`, `suspend fun refreshPlans(): Result<Unit>`, `suspend fun getPlanById(id: String): Plan?`, `fun observeSavedPlans(): Flow<List<Plan>>`, `suspend fun toggleSavePlan(plan: Plan)`, `suspend fun isPlanSaved(id: String): Boolean`.
    - `WeatherRepository`: `suspend fun getTalaveraWeather(): WeatherSummary?` (nunca lanza excepción a UI; devuelve `null` si falla o no hay red).
- **Identificadores, relaciones y restricciones:**
  - `Plan.id` determinista: prefijo por origen (`remote_<slug>`, `evergreen_<id>`, `poi_<poi.id>`, `rss_<hash/link>`) para evitar colisiones entre fuentes.
  - Deduplicación al fusionar `JSON remoto` + `RSS ocio` + `Evergreen`: si un evento remoto o RSS coincide por URL o título normalizado (sin tildes ni puntuación), prevalece el registro curado remoto sobre el RSS automático.
  - Todo municipio detectado de *Sierra de San Vicente*, *La Jara* o *Campana de Oropesa* hereda su `ZonaGuia` exacta reutilizando el diccionario de localidades de `TalaveraRssParser`.
- **Origen de los datos mostrados y transformaciones:**
  - *Planes:* `evergreen_plans.json` (embebido en `assets/`) + catálogo derivado de los 18 `PuntoInteres` + JSON estático remoto (parametrizado como constante URL vacía/desactivada por defecto hasta configurar GitHub Pages, evitando peticiones fallidas 404 y operando con `evergreen_plans.json` + RSS reclasificado + caché Room) + ítems de `CulturalRepository.getOfficialNews()` cuya categoría clasificada corresponda a `AGENDA`, `CULTURA` u `OCIO_GASTRO` con señales de plan accionable (y nunca política/sucesos).
  - *Noticias de apoyo:* `CulturalRepository.getOfficialNews()` manteniendo filtro estricto de los últimos 15 días (`MAX_NEWS_AGE_DAYS = 15L`) y `ArticleContentExtractor` para lectura in-app.
  - *Clima ligero:* petición `GET` a Open-Meteo (`latitude=39.9635&longitude=-4.8308&current=temperature_2m,weather_code`) con caché en memoria/DataStore de `60 minutos` para no saturar red ni batería.
- **Persistencia, consultas y actualizaciones:**
  - Room `TalaveraCityDatabase` (`version = 8`) mantiene `saved_events` y `cached_events` para noticias/lecturas y añade `cached_plans` (`CachedPlanEntity`) y `saved_plans` (`SavedPlanEntity`), más una tabla ligera `scheduled_reminders` (`ScheduledReminderEntity`) o columna de recordatorio para mostrar los recordatorios activos en `Mis Planes` (`RF-07`).
  - DataStore (`SettingsDataStore`) guarda únicamente `is_first_run`, `preferred_interests`, `preferred_zone` y `theme_mode` (`SYSTEM`, `LIGHT`, `DARK`).
- **Convivencia entre datos locales y remotos:**
  - Estrategia **Offline-First SSOT**: `HoyScreen` observa Room (`Flow`) + el catálogo embebido en `assets/` mientras `refreshPlans()` actualiza `cached_plans` en segundo plano. Si no hay conexión o el JSON remoto devuelve 404/timeout, no se borran ni la caché válida previa ni los planes embebidos.
- **Compatibilidad y migraciones de datos existentes:**
  - **Cambio obligatorio respecto a la situación actual:** `DatabaseModule.kt` usa hoy `.fallbackToDestructiveMigration()`, lo que borraría las noticias guardadas por usuarios que actualicen desde la versión previa de TalaveraCity. En `version = 8` se sustituye por una `Migration(7, 8)` explícita con `CREATE TABLE IF NOT EXISTS` para las nuevas tablas, conservando íntegra `saved_events` (que pasará a nutrir el segmento `Lecturas` de `Mis Planes`).
  - Se conserva el `applicationId = "com.talaveracity.app"` en `app/build.gradle.kts` para garantizar actualización limpia en Google Play sin perder datos locales ni cambiar identidad de paquete.

## Estado, operaciones y errores

- **Gestión del estado de interfaz y navegación:**
  - Todas las clases `UiState` se anotan con `@Immutable` y usan únicamente `val` y colecciones estándar inmutables (`HoyUiState`, `PlanDetailUiState`, `ExploracionUiState`, `NewsServicesUiState`, `SavedPlansUiState`, `StartupUiState`, `FeedbackUiState`).
  - `NavDisplay` en `NavGraph.kt` gestiona una pila limpia por cada una de las 4 pestañas de nivel superior (`Hoy`, `Explorar`, `Actualidad y Servicios`, `Mis Planes`), preservando estado de filtros/scroll de cada sección y abriendo detalles (`PlanDetail`, `PoiDetail`, `EventDetail`, `Feedback`) encima de la pestaña activa.
- **Conservación y restauración del estado:**
  - Buscadores (`searchQuery`), filtros temporales/vibra/comarca, toggle `Mapa / Lista` y borradores de `FeedbackViewModel` se preservan ante rotación, cambio de tema o recreación de pantalla mediante `SavedStateHandle` y `rememberSaveable`.
  - Tras muerte del proceso (`StartupViewModel`), `isFirstRun == false` salta `Splash`/`Welcome` directo a `Hoy` (`RF-09`), restaurando inmediatamente caché Room y preferencias de `SettingsDataStore`.
- **Ejecución, concurrencia y cancelación de operaciones:**
  - Todas las operaciones de red/Room se ejecutan en `viewModelScope` / `Dispatchers.IO` propagando `CancellationException`.
  - En `HoyViewModel.refresh()`, la descarga de JSON estático, RSS de ocio y Open-Meteo se lanza en paralelo con `supervisorScope` + `async`, de modo que un fallo o lentitud de Open-Meteo o del JSON remoto nunca bloquee la carga del resto.
  - En pantallas con audio-guía TTS (`PlanDetailScreen`, `PoiDetailScreen`, `EventDetailScreen`, `ExplorationViewModel`), `DisposableEffect` / `onCleared()` detienen y liberan `TextToSpeech` al salir.
- **Errores, reintentos y prevención de duplicados:**
  - En `FeedbackViewModel`, el botón de envío permanece bloqueado cuando `isSubmitting == true` o `message.trim().length !in 10..500`, evitando envíos dobles (`CA-08`).
  - En `"Sorpréndeme"` (`PickRandomPlanUseCase`), se guarda el `lastRandomPlanId` en estado para impedir repetir el mismo plan en dos pulsaciones seguidas cuando haya $\ge 2$ planes coincidentes (`CA-02`).
  - Si el dispositivo está offline o hay timeout (`> 8 s`), `HoyScreen` y `NewsServicesScreen` muestran el contenido local/cacheado junto a un aviso discreto no bloqueante (`"Sin red ahora mismo; ves lo guardado en tu móvil"`) con botón `Reintentar`.
- **Otras consideraciones mobile aplicables y su solución:**
  - *Permisos:* `ACCESS_FINE_LOCATION`/`COARSE` solo se solicitan al pulsar centrar en mapa dentro de `Explorar`; `POST_NOTIFICATIONS` (Android 13+) solo al pulsar `"Recordármelo"` en una ficha; si el usuario rechaza o revoca ambos, la app sigue 100% navegable con mensaje informativo (`CA-11`).
  - *Accesibilidad y Edge-to-Edge:* áreas táctiles $\ge 48.\text{dp}$, `Scaffold` `innerPadding` + `consumeWindowInsets`, `imePadding()` en `FeedbackScreen`, textos dinámicos sin `maxLines` rígidos en botones para soportar `fontScale` aumentado y `semantics(contentDescription)` en botones de solo icono y pines de mapa.

## Dependencias y configuración

Se verifica en `gradle/libs.versions.toml` y `app/build.gradle.kts` que **el stack requerido ya está incluido** en el proyecto:
- `androidx-compose-ui-text-google-fonts`, `androidx-compose-material3`, `androidx-navigation3-runtime`/`ui`, `hilt-android`, `androidx-room-*` (KSP), `androidx-datastore-preferences`, `retrofit` + `converter-kotlinx-serialization` + `kotlinx-serialization-json`, `coil-compose`, `androidx-browser`, `osmdroid-android`, `mockk`, `turbine`, `junit-jupiter-*`.

Cambios de configuración necesarios (sin añadir librerías de terceros nuevas):
1. **Tipografías `Cobalto Fanzine` con respaldo offline:** `Space Grotesk`, `DM Sans` y `Space Mono` se configuran mediante `androidx.compose.ui.text.googlefonts` y `res/values/font_certs.xml` (ya existentes en el proyecto) con fallback limpio offline a `FontFamily.SansSerif` / `FontFamily.Monospace` en caso de arranque sin red (sin exigir archivos `.ttf` adicionales, salvo si se añaden aparte).
2. **Recursos de marca centralizados:** `app/src/main/res/values/strings.xml` centraliza `app_name` y `brand_name` con el nombre definitivo **`Tuverá`**, además de actualizar el icono adaptativo `ic_launcher` / `ic_launcher_round` empleando Android Vector Drawables fieles a `docs/rebranding/assets/logo_dir2_cobalto_fanzine.jpg`.
3. **Configuración de red (`NetworkModule` / `AndroidManifest.xml`):** Parametrizar la URL del JSON estático remoto como constante vacía/desactivada por defecto hasta configurar GitHub Pages (operando limpiamente con `evergreen_plans.json` embebido + RSS reclasificado + caché Room sin errores 404), y configurar `HttpLoggingInterceptor.Level.NONE` en release (`BASIC` en debug) para no exponer datos en logs.
4. *(Opcional recomendado para limpieza técnica en fase posterior)*: retirar dependencias heredadas de CameraX/ML Kit del catálogo `libs.versions.toml` si no se referencian en ningún archivo, manteniéndolo fuera de la ruta crítica del rebranding.

## Estrategia de validación

| Criterio | Método y test existente o propuesto | Entorno y datos necesarios | Evidencia prevista |
| --- | --- | --- | --- |
| CA-01 | Test unitario `StartupViewModelTest` (existente, adaptar) + `HoyViewModelTest` (nuevo, Turbine) + prueba manual en emulador. | DataStore mockeado (`isFirstRun = false`), catálogo embebido + caché Room en memoria. | `HoyUiState` emite selector temporal, planazo destacado y planes antes que el bloque compacto de noticias. |
| CA-02 | Test unitario `GetTodayPlansUseCaseTest` y `PickRandomPlanUseCaseTest` (nuevos, JUnit 5) + `HoyViewModelTest`. | Lista de planes con distintos momentos, costes, zonas y vibras. | El filtrado combinado devuelve solo coincidencias y `"Sorpréndeme"` no repite ID consecutivo si hay $\ge 2$ resultados. |
| CA-03 | Test unitario `PlanRepositoryImplTest` (nuevo, MockK) + `TalaveraRssParserTest` (existente, ampliar clasificación ocio vs prensa). | Fixtures XML RSS locales, JSON estático simulado (200 OK y error 500/IOException), `evergreen_plans.json`. | Sin duplicados en éxito; ante fallo remoto sirve caché Room o catálogo embebido sin estado de error vacío. |
| CA-04 | Test unitario `PlanDetailViewModelTest` (nuevo, Turbine + MockK) + `IntentUtilsTest` (existente) + verificación manual. | Plan de ejemplo con coordenadas y `sourceUrl`; `NotificationHelper` mockeado. | Toggle de guardado actualiza `isSaved`; compartir, mapas y recordatorio invocan los helpers esperados. |
| CA-05 | Test unitario `ExplorationViewModelTest` (existente, ampliar filtros duración/tipo y modo Mapa/Lista) + prueba UI/manual. | `PuntoInteres` (18 enclaves) y `ZonaGuia`. | Vista Mapa y Vista Lista reflejan exactamente el mismo subconjunto filtrado por comarca/duración/tipo. |
| CA-06 | Test unitario `CulturalRepositoryImplTest` (existente) + `NewsServicesViewModelTest` (nuevo, Turbine). | Feeds RSS con fechas `<15` y `>15` días y lista `LocalUtilityItem`. | Solo noticias de últimos 15 días en `Actualidad y Servicios`, utilidades presentes y sin desplazar la portada `Hoy`. |
| CA-07 | Test unitario `SavedPlansViewModelTest` (adaptar `SavedViewModelTest`) + prueba instrumentada/manual en modo avión. | Room `inMemoryDatabaseBuilder` / dispositivo en modo avión con planes y rutas guardadas. | Segmentos `Para hacer`, `Rutas` y `Lecturas` disponibles offline; `"Deshacer"` restaura el ítem borrado. |
| CA-08 | Test unitario `FeedbackViewModelTest` (existente, ampliar con nueva categoría `Proponer plan`) + prueba manual. | Mensajes de `<10`, `10..500` caracteres y doble clic rápido en `submit()`. | `canSubmit == false` con `<10` chars; doble llamada concurrente solo dispara 1 envío a `FeedbackRepository`. |
| CA-09 | Compose Previews Light/Dark + `fontScale = 1.3f` + inspección visual en emulador/dispositivo y `lintDebug`. | Recursos `strings.xml` con `Tuverá`, paleta `Cobalto Fanzine` y `GreetingSlotTest` (existente). | Cero menciones visibles a `TalaveraCity`/`TalaGo`, contraste correcto en claro/oscuro y sin textos cortados. |
| CA-10 | Test unitario de formateo de widget + comprobación manual en launcher de emulador/dispositivo físico. | AppWidget instalado en escritorio y caché/catálogo de planes vigente. | El widget muestra plan destacado vigente (título, zona, momento) y abre `MainActivity` al tocarlo. |
| CA-11 | Test unitario de preservación en `SavedStateHandle` (`FeedbackViewModelTest`, `HoyViewModelTest`) + prueba manual en emulador. | Denegar permisos de ubicación y notificaciones; rotación + cambio a segundo plano/Chrome Custom Tabs. | Cero crashes/bloqueos; filtros, búsqueda y borrador intactos tras rotación y retorno. |

**Comprobaciones de regresión:**
- Mantener en verde los tests unitarios existentes adaptados al nuevo flujo (`ArticleContentExtractorTest`, `TalaveraRssParserTest`, `CulturalRepositoryImplTest`, `EntityMappingTest`, `ComarcaImageResolverTest`, `IntentUtilsTest`, `FeedbackViewModelTest`, `ExplorationViewModelTest`, `StartupViewModelTest`, `EventDetailViewModelTest`, `GreetingSlotTest` y suites `Tier1`–`Tier4`).
- Verificar que todos los archivos Compose se mantengan estrictamente por debajo de `400` líneas (`AGENTS.md`).

**Comandos verificados para compilar y ejecutar tests:**
```powershell
.\gradlew.bat :app:compileDebugKotlin
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:lintDebug
.\gradlew.bat :app:assembleDebug
```

**Pruebas en dispositivo, emulador o simulador:**
- Validación visual y táctil de `Cobalto Fanzine` (bordes `1.5.dp`, barra flotante anclada en `Scaffold`, tipografías `Space Grotesk`/`DM Sans`/`Space Mono`, scroll y `fontScale` grande) en emulador Android y/o dispositivo físico.
- Pruebas reales de conectividad (modo avión en `Mis Planes` y `Explorar`, retorno desde Chrome Custom Tabs y Google Maps externo, denegación de permisos en Android 13+ y actualización del `AppWidget` en escritorio).

**Limitaciones del entorno:**
- No existe backend propio ni Firebase en esta fase; las pruebas contra el JSON estático remoto y Google Forms dependerán de mocks en tests unitarios y de la disponibilidad de red real durante la prueba manual en dispositivo.
- La renderización visual real del mapa OpenStreetMap (`osmdroid`) y del widget en el launcher requiere ejecución en emulador o dispositivo físico (no verificable solo con tests JVM).

## Orden de implementación

1. **Etapa 1 — Tema `Cobalto Fanzine` y recursos de marca (`RF-09`):**
   - Actualizar `Color.kt`, `Theme.kt`, `Typography.kt` (vía `ui-text-google-fonts` + `font_certs.xml` con fallback offline `SansSerif`/`Monospace`), `Shapes.kt`, `strings.xml` (`Tuverá`) e icono adaptativo (Android Vector Drawables fieles a `logo_dir2_cobalto_fanzine.jpg`).
   - *Comprobación:* `compileDebugKotlin` + `@Preview` Light/Dark del sistema de diseño.
2. **Etapa 2 — Dominio, catálogo embebido y capa de datos sin servidor (`RF-01`, `RF-03`, `RF-06`, `RF-07`):**
   - Crear `PlanModels.kt`, `evergreen_plans.json`, `PlanDao` + `MIGRATION_7_8`, `StaticPlansApiService`, `OpenMeteoApiService`, `PlanRepositoryImpl`, `WeatherRepositoryImpl`, casos de uso y ampliar `SettingsDataStore` y `TalaveraRssParser`.
   - *Comprobación:* `testDebugUnitTest` con tests unitarios de parser, repositorio offline-first, migración/mapeo y casos de uso.
3. **Etapa 3 — Navegación 4 pestañas, barra flotante y bienvenida exprés (`RF-01`, `RF-09`):**
   - Actualizar `Routes.kt`, `NavGraph.kt`, `FloatingExpressiveNavBar.kt`, `BrandTopBar.kt`, `StartupViewModel` y `WelcomeScreen` (selector de intereses y zona en 1 pantalla).
   - *Comprobación:* `compileDebugKotlin` + `StartupViewModelTest` + verificación visual en `@Preview`.
4. **Etapa 4 — Pantalla estrella `"¿Qué hago hoy?"` y Ficha de Plan (`RF-01`, `RF-02`, `RF-04`):**
   - Implementar `HoyViewModel` + `HoyScreen` (filtros momento/vibra, `"Sorpréndeme"`, clima ligero, Bento Hero, escapadas y bloque compacto de 3 noticias) y `PlanDetailViewModel` + `PlanDetailScreen`.
   - *Comprobación:* `HoyViewModelTest`, `PickRandomPlanUseCaseTest`, `PlanDetailViewModelTest` y `testDebugUnitTest`.
5. **Etapa 5 — Explorar (Mapa/Lista), Actualidad y Servicios, Mis Planes, Buzón y Widget (`RF-05`, `RF-06`, `RF-07`, `RF-08`, `RF-10`):**
   - Evolucionar `ExplorationScreen` (vista Lista + filtros), crear `NewsServicesScreen` (`Utilidades Talavera` + RSS 15 días), evolucionar `SavedPlansScreen`, adaptar `FeedbackScreen` y actualizar `EventWidgetProvider`.
   - *Comprobación:* `compileDebugKotlin`, `testDebugUnitTest`, `lintDebug`, `assembleDebug` y checklist completo `CA-01..CA-11` en dispositivo/emulador.

## Riesgos y decisiones pendientes

- **Riesgos y medidas acordadas:**
  - *Pérdida de favoritos previos al actualizar Room:* `DatabaseModule` actual usa `fallbackToDestructiveMigration()`. Se mitiga sustituyéndolo por `Migration(7, 8)` explícita y test de mapeo/preservación de `saved_events`.
  - *Disponibilidad de fuentes descargables en primer arranque offline:* Se mitiga manteniendo fallback explícito en `Typography.kt` a `FontFamily.SansSerif` (`Space Grotesk`/`DM Sans`) y `FontFamily.Monospace` (`Space Mono`) sobre `ui-text-google-fonts` (sin requerir `.ttf` locales adicionales salvo si se añaden aparte).
  - *Indisponibilidad de GitHub Pages / Open-Meteo / enlaces externos:* Con la URL remota estática desactivada por defecto (`""`), la app opera sin errores 404 usando `evergreen_plans.json` embebido + RSS reclasificado + caché Room; Open-Meteo degrada silenciosamente (`null`) y las URLs de utilidades se verifican antes de publicar en Google Play.
  - *Riesgo de exceder 400 líneas por archivo Compose:* Se diseñan `HoyScreen`, `ExplorationScreen`, `NewsServicesScreen` y `PlanDetailScreen` divididos desde el inicio en contenedor + contenido + subcomponentes dedicados.

- **Decisiones pendientes:**
  - *Confirmadas (D1–D7 de `PRODUCT.md` / `PENDIENTE-01..06` de `SPEC.md` aprobadas en su opción `(Recomendada)`):* 4 pestañas (`Hoy`, `Explorar`, `Actualidad y Servicios`, `Mis Planes`), bloque compacto de 3 titulares RSS en `Hoy`, bienvenida exprés en 1 pantalla, estrategia híbrida sin servidor, chip ligero Open-Meteo, audio-guías TTS discretas en detalle y tarjeta `"Utilidades Talavera"`.
  - *Cerrada (`PENDIENTE-07` — Marca definitiva):* **`Tuverá`** elegida definitivamente por el cliente (tagline `"Planes en Talavera y comarca que no fallan."`, subtítulo Google Play `"Tuverá — Planes en Talavera y comarca"`).
  - *Cerrada (`PENDIENTE-TÉCNICA` — URL del JSON estático remoto):* Parametrizada como constante vacía/desactivada por defecto hasta configurar GitHub Pages, operando limpiamente con `evergreen_plans.json` embebido + RSS reclasificado + caché Room sin errores 404.
  - **Ninguna** decisión pendiente.
