# TASKS: Guía Interactiva y Mapa de Talavera y su Comarca + Lectura Completa de Noticias

**SPEC:** [`SPEC.md`](SPEC.md) (Aprobada)  
**PLAN:** [`PLAN.md`](PLAN.md) (Aprobado)  
**Estado:** Completada (100% Verificada)

- [x] **TASK-01: Añadir destinos de la Comarca y `ZonaGuia` en `PuntoInteres.kt`**
  - **Requisitos:** RF-01 | **Criterios:** CA-01
  - **Descripción:** Incorporar en `PuntoInteres.kt` los puntos clave de la Comarca (*Embalse de Cazalegas*, *Castillo de Oropesa*, *Sierra de San Vicente - El Piélago*, *Vía Verde de la Jara*, *Lagartera*) junto con su municipio y categoría `ZonaGuia` (*Talavera Ciudad*, *Comarca*, *Naturaleza*).
  - **Comprobación:** Compilación limpia del modelo y cobertura de puntos.

- [x] **TASK-02: Mapa sin bloqueo GPS, filtros Ciudad/Comarca y `TextToSpeech` en `ExplorationScreen`**
  - **Requisitos:** RF-01, RF-02 | **Criterios:** CA-01
  - **Descripción:** Actualizar `ExplorationViewModel.kt` y `ExplorationScreen.kt` (< 400 líneas) para mostrar siempre el mapa sin bloqueo de GPS, filtrar por chips de zona y reproducir la locución con `TextToSpeech` real en español.
  - **Comprobación:** Test unitario `ExplorationViewModelTest` en verde y verificación en emulador.

- [x] **TASK-03: Lectura de artículo original y Compartir en `EventDetailScreen`**
  - **Requisitos:** RF-03 | **Criterios:** CA-02
  - **Descripción:** Actualizar `EventDetailScreen.kt` (< 400 líneas) mostrando la fuente (*La Voz del Tajo*, *LOVE Talavera*, *Cover Talavera*), botón para abrir el enlace original en el navegador y acción de compartir.
  - **Comprobación:** `.\gradlew.bat :app:compileDebugKotlin`, `.\gradlew.bat :app:testDebugUnitTest` y `.\gradlew.bat :app:installDebug` en verde.
