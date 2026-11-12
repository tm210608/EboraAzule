# TASKS: Homogeneización del Diseño Editorial y Translúcido en Pantallas Secundarias (Fase 09)

**SPEC de referencia:** [`SPEC.md`](SPEC.md)  
**PLAN de referencia:** [`PLAN.md`](PLAN.md)

---

## Lista de Tareas Atómicas y Verificables

- [x] **T-01 (RF-01 / RF-02 / CA-01 / CA-02):** Homogeneizar `ExplorationScreen.kt` y `ExplorationComponents.kt`:
  - Integrado `TalaGoAtmosphericBackground` con `Scaffold(containerColor = Color.Transparent)`.
  - Rediseñada la cabecera monumental `Comarcas.` en serifa marfil cálido (`#F7E7CE`) con punto dorado alfarero (`#D4A338`), subtítulo `TIERRAS DEL TAJO • 18 RUTAS ACTIVAS` y botón circular de filtros.
  - Implementados chips de comarca translúcidos con borde y fondo ámbar alfarero para la comarca activa.
  - Rediseñada la ficha emergente inferior de destino/POI (`PoiInfoSheet.kt`) en cristal esmerilado translúcido con fotografía panorámica, sellos de viaje y reproductor de audio TTS.
  - Verificado que todos los archivos resultantes cumplen el límite estricto (`< 400` líneas).

- [x] **T-02 (RF-01 / RF-03 / CA-01 / CA-03):** Homogeneizar `SavedNewsScreen.kt`:
  - Integrado `TalaGoAtmosphericBackground` con `Scaffold(containerColor = Color.Transparent)`.
  - Rediseñada la cabecera serifa monumental `Guardados.` con contador dinámico y subtítulo `BIBLIOTECA OFFLINE`.
  - Adaptadas las tarjetas de noticias guardadas a cristal esmerilado translúcido con miniatura, sello ámbar y botón de descarte con confirmación en `Snackbar`.
  - Rediseñado el estado vacío con icono cerámico translúcido y botón en dorado alfarero `Explorar Crónicas de Hoy`.
  - Verificado límite de líneas: 354 líneas (`< 400`).

- [x] **T-03 (RF-01 / RF-04 / CA-01 / CA-04):** Homogeneizar `EventDetailScreen.kt`:
  - Integrado `TalaGoAtmosphericBackground` con `Scaffold(containerColor = Color.Transparent)`.
  - Cabecera flotante translúcida con botones circulares en cristal esmerilado (volver, compartir y guardar).
  - Caja de lectura editorial en cristal ahumado translúcido de alto contraste (ratio > 10:1) con tipografía serifa y texto marfil cálido.
  - Barra flotante de acciones rápidas (`ReaderModeToolbar` en `DailyPulseAndShimmer.kt`) con audio-lectura TTS funcional y ajuste dinámico de tamaño de texto.
  - Verificado límite de líneas: 391 líneas (`< 400`).

- [x] **T-04 (CA-05):** Verificación empírica completa:
  - Verificado límite de líneas en la totalidad de archivos de pantalla (`ComarcasCarouselBanner.kt`: 304, `CulturalEventsComponents.kt`: 311, `CulturalEventsFeedFilters.kt`: 225, `CulturalEventsScreen.kt`: 354, `DailyPulseAndShimmer.kt`: 351, `EventDetailScreen.kt`: 391, `ExplorationComponents.kt`: 364, `ExplorationScreen.kt`: 239, `PoiInfoSheet.kt`: 257, `SavedNewsScreen.kt`: 354, `SplashScreen.kt`: 192, `WelcomeComponents.kt`: 221, `WelcomeScreen.kt`: 279).
  - Compilación Kotlin y KSP: `BUILD SUCCESSFUL` con `.\gradlew.bat :app:compileDebugKotlin`.
  - Batería completa de tests unitarios: `BUILD SUCCESSFUL` con `.\gradlew.bat :app:testDebugUnitTest` (30 tests en verde, 0 fallos).
  - Instalación y validación empírica en el dispositivo físico Xiaomi (`2412DPC0AG`) mediante capturas en vivo de todas las pantallas.
