# TASKS: Motor de Noticias Diarias y Hub Informativo de Talavera de la Reina y su Comarca

**SPEC:** [`SPEC.md`](SPEC.md) (En revisión)  
**PLAN:** [`PLAN.md`](PLAN.md) (En revisión)  
**Estado:** Pendiente de aprobación

- [ ] **TASK-01: Ampliar modelos `CulturalEvent` y entidades Room con metadatos de noticia y comarca**
  - **Requisitos:** RF-01, RF-03, RF-05 | **Criterios:** CA-02, CA-03
  - **Descripción:** Añadir `sourceName`, `sourceUrl`, `categoryTag`, `publishedTimestamp` y el enum `NewsCategoryFilter` (*Todo*, *Talavera*, *Comarca*, *Agenda y Cultura*, *Gastro y Ocio*, *Guardados*) en `CulturalEvent.kt`, `CachedEventEntity.kt` y `SavedEventEntity.kt`.
  - **Comprobación:** Compilación limpia de modelos y base de datos Room.

- [ ] **TASK-02: Mejorar `TalaveraRssParser` y agregador multi-fuente en `CulturalRepositoryImpl`**
  - **Requisitos:** RF-01, RF-02, RF-03, RF-05 | **Criterios:** CA-01, CA-02
  - **Descripción:** Integrar los feeds reales de *La Voz del Tajo (Talavera y Comarcas)*, *LOVE Talavera* y *Cover Talavera*, extrayendo imágenes de `<media:content>` e `<img>`, limpiando entidades HTML, clasificando noticias de Ciudad vs. Comarca y formateando fechas en español.
  - **Comprobación:** Test unitario `TalaveraRssParserTest` en verde.

- [ ] **TASK-03: Filtrado por Ciudad/Comarca y buscador en `EventsViewModel`**
  - **Requisitos:** RF-03, RF-04 | **Criterios:** CA-02, CA-03
  - **Descripción:** Actualizar `EventsViewModel.kt` para soportar filtrado por `NewsCategoryFilter`, búsqueda instantánea sin tildes y observación reactiva continua de `saved_events`.
  - **Comprobación:** Test unitario `EventsViewModelTest` en verde.

- [ ] **TASK-04: Dividir `CulturalEventsScreen` (< 400 líneas) y crear `CulturalEventsComponents`**
  - **Requisitos:** RF-04 | **Criterios:** CA-04
  - **Descripción:** Crear `CulturalEventsComponents.kt` con el Bento Resumen del Día, tarjetas de noticias con etiqueta de medio/comarca y botón `"Leer noticia"` funcional, y refactorizar `CulturalEventsScreen.kt` integrando el buscador y los chips M3 Expressive.
  - **Comprobación:** `.\gradlew.bat :app:compileDebugKotlin` y `.\gradlew.bat :app:testDebugUnitTest` en verde.
