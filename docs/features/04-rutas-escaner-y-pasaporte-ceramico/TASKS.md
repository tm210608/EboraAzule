# TASKS: Guía Interactiva y Mapa de Talavera y su Comarca + Lectura Completa de Noticias

**SPEC:** [`SPEC.md`](SPEC.md) (En revisión)  
**PLAN:** [`PLAN.md`](PLAN.md) (En revisión)  
**Estado:** Pendiente de aprobación

- [ ] **TASK-01: Añadir destinos de la Comarca y `ZonaGuia` en `PuntoInteres.kt`**
  - **Requisitos:** RF-01 | **Criterios:** CA-01
  - **Descripción:** Incorporar en `PuntoInteres.kt` los puntos clave de la Comarca (*Embalse de Cazalegas*, *Castillo de Oropesa*, *Sierra de San Vicente - El Piélago*, *Vía Verde de la Jara*) junto con su municipio y categoría `ZonaGuia`.
  - **Comprobación:** Compilación limpia del modelo.

- [ ] **TASK-02: Mapa sin bloqueo GPS, filtros Ciudad/Comarca y `TextToSpeech` en `ExplorationScreen`**
  - **Requisitos:** RF-01, RF-02 | **Criterios:** CA-01
  - **Descripción:** Actualizar `ExplorationViewModel.kt` y `ExplorationScreen.kt` (< 400 líneas) para mostrar siempre la guía incluso sin GPS, permitir filtrar entre *Talavera Ciudad* y *Comarca*, y reproducir la guía con `TextToSpeech` real.
  - **Comprobación:** Test unitario `ExplorationViewModelTest` en verde.

- [ ] **TASK-03: Lectura de artículo original y Compartir en `EventDetailScreen`**
  - **Requisitos:** RF-03 | **Criterios:** CA-02
  - **Descripción:** Actualizar `EventDetailScreen.kt` mostrando la fuente (`La Voz del Tajo`, `LOVE Talavera`, `Cover Talavera`), botón para abrir el enlace completo de la noticia en el navegador y botón para compartirla.
  - **Comprobación:** `.\gradlew.bat :app:compileDebugKotlin` y `.\gradlew.bat :app:testDebugUnitTest` en verde.
