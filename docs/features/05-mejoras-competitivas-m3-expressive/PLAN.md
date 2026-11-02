# PLAN: Mejoras Competitivas Material 3 Expressive — Modo Lectura, Mapa Sincronizado, Pulso Diario y Guardados Avanzados

**SPEC de referencia:** [`docs/features/05-mejoras-competitivas-m3-expressive/SPEC.md`](SPEC.md)  
**Versión de la spec revisada:** 2026-11-02  
**Estado:** Aprobado

## Contexto técnico verificado

| Componente o archivo existente | Ruta verificada | Responsabilidad y uso previsto |
| --- | --- | --- |
| `TalaveraRssParser.kt` | `app/src/main/java/com/talaveracity/app/data/remote/TalaveraRssParser.kt` | Priorizar `<content:encoded>` cuando sea más extenso que `<description>`, preservar saltos de párrafo (`\n\n`) y detectar el municipio exacto de la comarca. |
| `CulturalRepositoryImpl.kt` | `app/src/main/java/com/talaveracity/app/data/repository/CulturalRepositoryImpl.kt` | Añadir el 5º feed en paralelo (`ultimasNoticias` de *La Voz del Tajo*) manteniendo deduplicación y fallback offline. |
| `CulturalEvent.kt` | `app/src/main/java/com/talaveracity/app/domain/model/CulturalEvent.kt` | Añadir propiedad calculada `readingTimeMinutes: Int` basada en el recuento de palabras. |
| `EventsViewModel.kt` | `app/src/main/java/com/talaveracity/app/ui/viewmodel/EventsViewModel.kt` | Exponer `isRefreshing: StateFlow<Boolean>` para soportar `PullToRefreshBox` sin ocultar las noticias ya visibles durante la recarga. |
| `CulturalEventsScreen.kt` y `CulturalEventsComponents.kt` | `app/src/main/java/com/talaveracity/app/ui/screens/` | Integrar `PullToRefreshBox`, `ExpressiveBentoShimmer`, `Modifier.animateItem()` y la fila de **Pulso Diario de Talavera** (*Farmacias de Guardia*, *Paseo del Tajo*, *Agenda*). |
| `EventDetailScreen.kt` | `app/src/main/java/com/talaveracity/app/ui/screens/EventDetailScreen.kt` | Añadir controles de Modo Lectura (`A- / A+`), tiempo de lectura, locución TTS de la noticia en español y botón de recordatorio. |
| `PuntoInteres.kt`, `ExplorationViewModel.kt` y `ExplorationScreen.kt` | `domain/model/`, `ui/viewmodel/` y `ui/screens/` | Añadir 3 POIs clave, desacoplar el cierre de la ficha de la reproducción TTS (`minimizarFichaPoi`), animar la cámara del mapa y añadir el carrusel inferior de tarjetas + Mini-Player en `ExplorationComponents.kt`. |
| `SavedViewModel.kt` y `SavedNewsScreen.kt` | `ui/viewmodel/` y `ui/screens/` | Añadir `restaurarNoticia(evento)` para soportar `SwipeToDismissBox` + `Snackbar` ("Deshacer") y enriquecer las tarjetas de guardados. |
| `EventWidgetProvider.kt` | `app/src/main/java/com/talaveracity/app/ui/widget/EventWidgetProvider.kt` | Consultar el titular más reciente desde `CulturalDao` en `Dispatchers.IO` para mostrar noticias reales en el widget. |

**Convenciones y patrón de referencia:** Clean Architecture + MVVM + UDF inmutable (`val`), Dagger Hilt (`@HiltViewModel`), Navigation 3 Type-Safe (`@Serializable`), `collectAsStateWithLifecycle()`, Room Offline-First y diseño **Material 3 Expressive** (< 400 líneas por archivo Composable).

## Solución propuesta

1. **Parser RSS con Modo Lectura y Geolocalización Semántica Comarcal (`RF-01`):**
   - En `TalaveraRssParser.cleanHtmlText()`, convertir `</p>`, `<br>`, `<br/>`, `<br />` y `</li>` en saltos de párrafo antes de eliminar etiquetas HTML, normalizando múltiples saltos a `\n\n`.
   - Elegir entre `rawContent` y `rawDescription` el texto limpio de mayor longitud útil para ofrecer el artículo completo in-app en *LOVE Talavera* y *Cover Talavera*.
   - Añadir diccionario de municipios de las Tierras de Talavera (`MUNICIPIOS_COMARCA`) para asignar en `location` el nombre exacto del pueblo (p. ej. `"Cazalegas"`, `"Oropesa"`, `"Pepino"`, `"Cebolla"`, `"Mejorada"`, `"Velada"`, `"Calera y Chozas"`).
2. **Portada M3 Expressive con Pull-to-Refresh, Shimmer y Pulso Diario (`RF-02`):**
   - Añadir `isRefreshing: StateFlow<Boolean>` en `EventsViewModel`: cuando ya hay elementos en pantalla y el usuario refresca, se mantiene `EventosUiState.Exito` mientras `isRefreshing` es `true`.
   - Crear `ExpressiveBentoShimmer` y `DailyPulseRow` (*🏥 Farmacias de Guardia*, *🌊 Ribera del Tajo*, *🎭 Agenda Cultural*) en `CulturalEventsComponents.kt`.
3. **Modo Lectura con Control Tipográfico y TTS en `EventDetailScreen` (`RF-01`):**
   - Añadir barra de herramientas de lectura con tiempo estimado (`⏱️ X min`), botones `A-` / `A+` (escalando el cuerpo entre `0.9f` y `1.35f`), botón **"🔊 Escuchar"** con `TextToSpeech` en español y botón **"🔔 Recordar"** conectado a `EventDetailViewModel.programarRecordatorio()`.
4. **Guía Comarcal 2.0 con Mapa Sincronizado, Carrusel y Mini-Player (`RF-03`):**
   - Ampliar `PuntoInteres.PUNTOS_TALAVERA` a 13 enclaves incluyendo *Ruta de los Murales Cerámicos*, *Puente Reina Sofía (Puente de Hierro) e Isla Grande* y *Teatros Palenque y Victoria*.
   - En `ExplorationViewModel`, añadir `puntoAudioActivo: PuntoInteres?` en `ExploracionUiState`, función `minimizarFichaPoi()` (cierra el panel de detalle sin detener el TTS) y ticker progresivo en `viewModelScope` para que `progresoAudio` avance de forma fluida.
   - Extraer `ExplorationComponents.kt` con el carrusel horizontal `PoiMapCarousel` y el `FloatingAudioMiniPlayer`, manteniendo `ExplorationScreen.kt` y `ExplorationComponents.kt` muy por debajo de 400 líneas.
5. **Guardados con `SwipeToDismissBox` + Deshacer y Widget Conectado (`RF-04`):**
   - Añadir `restaurarNoticia(event: CulturalEvent)` en `SavedViewModel` y `SwipeToDismissBox` + `SnackbarHost` en `SavedNewsScreen.kt`.
   - En `EventWidgetProvider.kt`, consultar `repository.obtenerEventosCacheados()` (primera emisión) para pintar el titular, categoría y fuente reales.

## Módulos y componentes afectados

| Componente o ruta (`com.talaveracity.app.*`) | Acción | Cambio y responsabilidad | Requisito relacionado |
| --- | --- | --- | --- |
| `domain/model/CulturalEvent.kt` | Modificar | Añadir propiedad calculada `readingTimeMinutes`. | RF-01 |
| `data/remote/TalaveraRssParser.kt` | Modificar | Preservar párrafos `\n\n`, priorizar contenido completo y detectar municipio comarcal exacto. | RF-01 |
| `data/repository/CulturalRepositoryImpl.kt` | Modificar | Añadir 5º canal RSS (`ultimasNoticias`). | RF-01 |
| `ui/viewmodel/EventsViewModel.kt` | Modificar | Añadir `isRefreshing: StateFlow<Boolean>` para `PullToRefreshBox`. | RF-02 |
| `ui/screens/CulturalEventsScreen.kt` | Modificar | Integrar `PullToRefreshBox`, `ExpressiveBentoShimmer`, `DailyPulseRow` y `animateItem()`. | RF-02 |
| `ui/screens/CulturalEventsComponents.kt` | Modificar | Añadir `DailyPulseRow` y `ExpressiveBentoShimmer`. | RF-02 |
| `ui/components/NewsEditorialCard.kt` | Modificar | Mostrar píldora de tiempo de lectura (`⏱️ X min`) y áreas táctiles de `48.dp`. | RF-01, RF-02 |
| `ui/screens/EventDetailScreen.kt` | Modificar | Añadir barra de Modo Lectura (`A-/A+`, TTS en español, botón Recordar) y renderizado por párrafos. | RF-01 |
| `domain/model/PuntoInteres.kt` | Modificar | Añadir *Murales Cerámicos*, *Puente de Hierro / Isla Grande* y *Teatros Palenque y Victoria* + coordenadas centrales por `ZonaGuia`. | RF-03 |
| `ui/viewmodel/ExplorationViewModel.kt` | Modificar | Soportar `puntoAudioActivo`, `minimizarFichaPoi()` y progreso fluido de audio. | RF-03 |
| `ui/screens/ExplorationScreen.kt` | Modificar | Animar cámara del mapa al cambiar de zona o POI e integrar carrusel y mini-player. | RF-03 |
| `ui/screens/ExplorationComponents.kt` | Crear | Contener `PoiMapCarousel`, `FloatingAudioMiniPlayer` e `InfoPanel` (< 400 líneas). | RF-03 |
| `ui/viewmodel/SavedViewModel.kt` y `ui/screens/SavedNewsScreen.kt` | Modificar | Añadir `restaurarNoticia`, `SwipeToDismissBox` con `Snackbar` de deshacer y badges de fuente/ámbito. | RF-04 |
| `ui/widget/EventWidgetProvider.kt` | Modificar | Mostrar el titular más reciente almacenado en caché local. | RF-04 |

## Datos y contratos

- **`CulturalEvent.readingTimeMinutes`:** `val readingTimeMinutes: Int get() = maxOf(1, description.split(Regex("\\s+")).count { it.isNotBlank() } / 180)`.
- **`ExploracionUiState`:** Inmutable (`val`), añade `val puntoAudioActivo: PuntoInteres? = null` para mantener el Mini-Player visible cuando `puntoSeleccionado == null` y `reproduciendoAudio == true`.
- **`EventsViewModel.isRefreshing`:** `StateFlow<Boolean>` independiente de `EventosUiState.Cargando` cuando ya existen noticias en memoria.
- **Persistencia (Room):** No requiere migración de esquema adicional (el texto con saltos de párrafo `\n\n` y el nombre del municipio en `location` se almacenan en las columnas `TEXT` existentes de `CachedEventEntity` y `SavedEventEntity`).

## Estado, operaciones y errores

- **Gestión del estado UDF:** Todos los `UiState` conservan propiedades estrictamente `val` y se actualizan mediante `_uiState.update { it.copy(...) }`.
- **Concurrencia y ciclo de vida:** El motor `TextToSpeech` en `EventDetailScreen` y `ExplorationScreen` se libera siempre en `DisposableEffect(Unit) { onDispose { tts?.stop(); tts?.shutdown() } }`.
- **Material 3 Expressive:** Uso de `ExpressiveMotion.BouncySpring` y `SnappyOffsetSpring` en listas, carrusel y mini-player, respetando el límite estricto de 400 líneas por archivo.

## Dependencias y configuración

- Sin nuevas dependencias externas (se utilizan las APIs oficiales de `androidx.compose.material3` ya incluidas en el proyecto).

## Estrategia de validación

| Criterio | Método y test existente o propuesto | Entorno y datos necesarios | Evidencia prevista |
| --- | --- | --- | --- |
| **CA-01** | `TalaveraRssParserTest` | XML con `<content:encoded>` multipárrafo y titular de Cazalegas/Oropesa | Conserva `\n\n` y asigna `location = "Cazalegas"` |
| **CA-02** | `EventsViewModelTest` | Recarga forzada sobre lista cargada | `isRefreshing` pasa por `true -> false` manteniendo `EventosUiState.Exito` |
| **CA-03** | `ExplorationViewModelTest` | Selección de POI, inicio de audio y llamada a `minimizarFichaPoi()` | `puntoSeleccionado` pasa a `null` pero `reproduciendoAudio` sigue `true` y `puntoAudioActivo` se mantiene |
| **CA-04** | `SavedViewModelTest` | Llamada a `eliminarDeGuardados` seguida de `restaurarNoticia` | Invoca `repository.guardarEvento` restaurando el ítem |

**Comprobaciones de regresión:**
```powershell
.\gradlew.bat :app:compileDebugKotlin
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:lintDebug
.\gradlew.bat :app:installDebug
```

## Orden de implementación

1. **Etapa 1 (Datos y Dominio — `RF-01`):** Actualizar `CulturalEvent.kt`, `TalaveraRssParser.kt`, `CulturalRepositoryImpl.kt` y ampliar `TalaveraRssParserTest.kt`.
2. **Etapa 2 (Portada, Pull-to-Refresh, Shimmer y Modo Lectura — `RF-01`, `RF-02`):** Actualizar `EventsViewModel.kt`, `NewsEditorialCard.kt`, `CulturalEventsComponents.kt`, `CulturalEventsScreen.kt` y `EventDetailScreen.kt` + `EventsViewModelTest.kt`.
3. **Etapa 3 (Mapa Sincronizado, Carrusel y Mini-Player — `RF-03`):** Actualizar `PuntoInteres.kt`, `ExplorationViewModel.kt`, crear `ExplorationComponents.kt`, actualizar `ExplorationScreen.kt` y ampliar `ExplorationViewModelTest.kt`.
4. **Etapa 4 (Guardados con Deshacer, Widget y QA en Emulador — `RF-04`):** Actualizar `SavedViewModel.kt`, `SavedNewsScreen.kt`, `EventWidgetProvider.kt`, ampliar `SavedViewModelTest.kt`, ejecutar suite Gradle y verificar en vivo en `emulator-5554`.

## Riesgos y decisiones pendientes

- **Riesgos y medidas acordadas:** Para evitar que `ExplorationScreen.kt`, `CulturalEventsComponents.kt` o `EventDetailScreen.kt` superen las 400 líneas, se extraerán subcomponentes cohesivos (`ExplorationComponents.kt`).
- **Decisiones pendientes:** Ninguna.
