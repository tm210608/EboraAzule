# TASKS: Mejoras Competitivas Material 3 Expressive — Modo Lectura, Mapa Sincronizado, Pulso Diario y Guardados Avanzados

**SPEC:** [`SPEC.md`](SPEC.md) (Aprobada)  
**PLAN:** [`PLAN.md`](PLAN.md) (Aprobado)  
**Estado:** Completada (100% Verificada)

- [x] **TASK-01: Modo Lectura Multipárrafo, Detección de Municipio Comarcal y 5º Feed RSS**
  - **Requisitos:** RF-01 | **Criterios:** CA-01
  - **Descripción:** Añadir `readingTimeMinutes` en `CulturalEvent.kt`, actualizar `TalaveraRssParser.kt` para preservar párrafos (`\n\n`), priorizar el texto completo de `<content:encoded>` y detectar el municipio exacto de las Tierras de Talavera, e incorporar el 5º feed RSS en `CulturalRepositoryImpl.kt`.
  - **Comprobación:** Nuevos tests unitarios en `TalaveraRssParserTest.kt` en verde.

- [x] **TASK-02: Portada M3 Expressive con Pull-to-Refresh, Esqueletos Shimmer y Pulso Diario**
  - **Requisitos:** RF-02 | **Criterios:** CA-02
  - **Descripción:** Exponer `isRefreshing` en `EventsViewModel.kt`, añadir píldora de tiempo de lectura en `NewsEditorialCard.kt`, e integrar `PullToRefreshBox`, `ExpressiveBentoShimmer`, `DailyPulseRow` (*Farmacias de Guardia*, *Paseo del Tajo*, *Agenda*) y `Modifier.animateItem()` en `CulturalEventsScreen.kt` y `CulturalEventsComponents.kt` (< 400 líneas).
  - **Comprobación:** Test unitario en `EventsViewModelTest.kt` en verde y compilación Kotlin limpia.

- [x] **TASK-03: Modo Lectura In-App con Control Tipográfico (`A-/A+`), TTS de Noticias y Recordatorio en `EventDetailScreen`**
  - **Requisitos:** RF-01 | **Criterios:** CA-01
  - **Descripción:** Actualizar `EventDetailScreen.kt` (< 400 líneas) con barra de Modo Lectura (tiempo estimado, ajuste de fuente `A-/A+`, locución `TextToSpeech` en español del artículo completo y botón de recordatorio) y renderizado limpio de párrafos.
  - **Comprobación:** Compilación limpia y verificación de límites de líneas (< 400 líneas).

- [x] **TASK-04: Guía Comarcal 2.0 con Cámara Sincronizada, Carrusel Inferior, Mini-Player y Nuevos POIs**
  - **Requisitos:** RF-03 | **Criterios:** CA-03
  - **Descripción:** Añadir 3 POIs clave en `PuntoInteres.kt` (*Murales Cerámicos*, *Puente Reina Sofía / Isla Grande*, *Teatros Palenque y Victoria*), actualizar `ExplorationViewModel.kt` con `puntoAudioActivo` y `minimizarFichaPoi()`, crear `ExplorationComponents.kt` y actualizar `ExplorationScreen.kt` (< 400 líneas) con animación de cámara del mapa, carrusel horizontal sincronizado y Mini-Player flotante.
  - **Comprobación:** Nuevos tests en `ExplorationViewModelTest.kt` en verde.

- [x] **TASK-05: Guardados con `SwipeToDismissBox` + Deshacer, Widget Real y Validación en Emulador**
  - **Requisitos:** RF-04 | **Criterios:** CA-04
  - **Descripción:** Añadir `restaurarNoticia` en `SavedViewModel.kt`, gesto `SwipeToDismissBox` con `Snackbar` ("Deshacer") en `SavedNewsScreen.kt` (< 400 líneas), conectar `EventWidgetProvider.kt` a la caché local de Room y verificar toda la app en dispositivo/emulador.
  - **Comprobación:** `SavedViewModelTest.kt`, `compileDebugKotlin`, `testDebugUnitTest` e `installDebug` en verde.
