# PLAN: Mapa Real OpenStreetMap (Sin API Key) y Documentación de Estado y Cierre

**Estado:** Aprobado  
**Basado en SPEC:** [`docs/features/07-mapa-openstreetmap-y-cierre/SPEC.md`](SPEC.md) (`Aprobada`)

---

## Contexto técnico verificado

Tras auditar el repositorio actual:

- **Causa raíz del mapa en blanco:** [`app/build.gradle.kts`](../../../app/build.gradle.kts#L20) resuelve `manifestPlaceholders["MAPS_API_KEY"]` a cadena vacía al no haber clave comercial configurada. Como resultado, [`ExplorationScreen.kt`](../../../app/src/main/java/com/talaveracity/app/ui/screens/ExplorationScreen.kt) renderiza el contenedor de `GoogleMap` en blanco sin calles ni relieve sobre el dispositivo físico.
- **Acoplamiento en dominio:** [`PuntoInteres.kt`](../../../app/src/main/java/com/talaveracity/app/domain/model/PuntoInteres.kt) (`ZonaGuia` y `PuntoInteres`) importa `com.google.android.gms.maps.model.LatLng`, aunque los UI/utilitarios solo consumen `latitude` y `longitude` ([`ExplorationComponents.kt`](../../../app/src/main/java/com/talaveracity/app/ui/screens/ExplorationComponents.kt#L294-L301)). Además, [`EventsViewModel.kt`](../../../app/src/main/java/com/talaveracity/app/ui/viewmodel/EventsViewModel.kt#L9) conserva un import huérfano de `LatLng`.
- **Configuración de mapas actual:** [`gradle/libs.versions.toml`](../../../gradle/libs.versions.toml), `AndroidManifest.xml` (`MAPS_API_KEY`), [`strings.xml`](../../../app/src/main/res/values/strings.xml#L48) (`google_maps_key`) y `res/raw/map_style.json` pertenecen únicamente a Google Maps.
- **Documentación desactualizada:** [`docs/STATE.md`](../../../docs/STATE.md) refleja todavía la antigua marca provisional y solo documenta hasta la Fase 04 (`2026-11-02`).

---

## Solución propuesta

1. **Motor cartográfico abierto (`osmdroid-android`):** Sustituir `maps-compose` / `play-services-maps` por `org.osmdroid:osmdroid-android:6.1.20` (Maven Central, Apache-2.0, sin API Key) utilizando teselas estándar `TileSourceFactory.MAPNIK` de OpenStreetMap con caché interna en `context.cacheDir`.
2. **Desacoplamiento del modelo geográfico (`CoordenadaGeo`):** Reemplazar `LatLng` en `PuntoInteres.kt` por una clase inmutable pura Kotlin (`@Immutable data class CoordenadaGeo(val latitude: Double, val longitude: Double)`), eliminando la dependencia de Play Services Maps en la capa de dominio.
3. **Componente visual dedicado (`OsmComarcaMap.kt`):** Encapsular `MapView` (`AndroidView`) en un Composable reutilizable con gestión estricta de ciclo de vida (`ON_RESUME`, `ON_PAUSE`, `onDetach()`), marcadores neo-cerámicos dibujados por Canvas (`#0052CC` Cobalto estándar y destacado en `#C78500`/`#D84315` al estar seleccionado), adaptación tonal en modo oscuro, atribución discreta `© OpenStreetMap` y animación de cámara únicamente cuando cambia la zona o el POI seleccionado.
4. **Limpieza y actualización de `docs/STATE.md`:** Retirar placeholders y recursos muertos de Google Maps y actualizar `docs/STATE.md` con el historial real consolidado (**Fases 01 a 07**, rebranding **TalaGo** y evidencias empíricas).

---

## Módulos y componentes afectados

| Archivo / Componente | Cambio previsto | Justificación / RF |
| --- | --- | --- |
| `gradle/libs.versions.toml` & `app/build.gradle.kts` | Sustituir `maps-compose` / `play-services-maps` por `osmdroid-android = "6.1.20"`; eliminar `manifestPlaceholders["MAPS_API_KEY"]`. | RF-01 (cero dependencia de API Key). |
| `app/src/main/AndroidManifest.xml` | Añadir `<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />` requerido por `osmdroid` para comprobar red; retirar `<meta-data android:name="com.google.android.geo.API_KEY" .../>`. | RF-01 (operación fiable de teselas en red/caché). |
| `res/values/strings.xml` & `res/raw/map_style.json` *(eliminar)* | Eliminar `google_maps_key` y `map_style.json` obsoletos; añadir etiqueta de atribución OSM (`osm_attribution`). | Limpieza sin código muerto (CA-01). |
| `domain/model/PuntoInteres.kt` | Definir `CoordenadaGeo(latitude, longitude)` y migrar `ZonaGuia.centerCoords` / `PuntoInteres.coords` sin alterar coordenadas. | Limpieza Clean Architecture en dominio. |
| `ui/viewmodel/EventsViewModel.kt` | Eliminar import sin uso de `com.google.android.gms.maps.model.LatLng`. | Higiene de compilación. |
| `ui/components/OsmComarcaMap.kt` *(nuevo)* | Composable `< 230` líneas que encapsula `osmdroid` `MapView`, configuración User-Agent/caché interna, ciclo de vida, marcadores personalizados, modo oscuro, animación de cámara y badge de atribución. | RF-01, RF-02; mantiene `ExplorationScreen` muy por debajo de 400 líneas. |
| `ui/screens/ExplorationScreen.kt` | Sustituir `GoogleMap` por `OsmComarcaMap` manteniendo filtros zonales, `PoiMapCarousel`, `InfoPanel` y `FloatingAudioMiniPlayer` + `@Preview` de overlays. | RF-01, RF-02 (CA-01, CA-02). |
| `test/.../ui/viewmodel/ExplorationViewModelTest.kt` | Ampliar tests unitarios verificando selección/cambio de punto con audio activo, `minimizarFichaPoi()`, cambio de zona y coordenadas válidas de los 13 POIs. | Validación CA-02. |
| `docs/STATE.md` | Actualizar al estado maestro completo de **TalaGo** (Fases `01` a `07`, arquitectura final, exclusiones y resultados verificados). | RF-03 (CA-03). |

---

## Datos y contratos

No se modifican esquemas de Room ni preferencias de DataStore.

- **Nuevo tipo de dominio puro Kotlin (`domain/model/PuntoInteres.kt`):**
  ```kotlin
  @Immutable
  data class CoordenadaGeo(
      val latitude: Double,
      val longitude: Double
  )
  ```
- Todas las coordenadas exactas de `ZonaGuia` (con zoom `Double`: `11.3`, `14.5`, `10.5`, `10.8`) y de los 13 `PuntoInteres` se mantienen idénticas.
- `ExploracionUiState` y `ExplorationViewModel` conservan su contrato público UDF inmutable (`val`).

---

## Estado, operaciones y errores

1. **Configuración segura en Android 10–16 (`osmdroid`):**
   - Antes de crear el `MapView`, se configura `Configuration.getInstance()` una única vez con:
     - `userAgentValue = "TalaGo/${context.packageName}"` (obligatorio según política de uso de OpenStreetMap para evitar bloqueos `403`/`429`).
     - `osmdroidBasePath = File(context.cacheDir, "osmdroid")` y `osmdroidTileCache = File(context.cacheDir, "osmdroid/tiles")` dentro de caché privada de la app (sin pedir permisos de almacenamiento externo).
2. **Ciclo de vida y memoria (`AndroidView` + `LifecycleEventObserver`):**
   - `MapView` se asocia al `LifecycleOwner` actual mediante `DisposableEffect`: `ON_RESUME -> mapView.onResume()`, `ON_PAUSE -> mapView.onPause()`, y `onDispose -> mapView.onDetach()`, evitando fugas de memoria o hilos de teselas activos al volver atrás o cambiar de pestaña.
3. **Sincronización de cámara sin interferir con gestos del usuario:**
   - Se recuerda el último par `(zona, poiId)` animado dentro de la vista del mapa; solo se invoca `mapView.controller.animateTo(GeoPoint(...), zoom, 650L)` cuando cambia `selectedZona` o cuando `puntoSeleccionado` pasa a un POI distinto no nulo (si el usuario minimiza la ficha o si el reproductor TTS actualiza `progresoAudio`, el encuadre manual del usuario se respeta).
4. **Resiliencia offline y errores de red:**
   - Si no hay red o falla una descarga de tesela, `osmdroid` sirve las zonas cacheadas y permite seguir pulsando marcadores, carrusel, Audio-Guía TTS y *"Cómo llegar"*.

---

## Dependencias y configuración

- **Añadir en `gradle/libs.versions.toml` y `app/build.gradle.kts`:**
  - `osmdroid = "6.1.20"` -> `osmdroid-android = { group = "org.osmdroid", name = "osmdroid-android", version.ref = "osmdroid" }` (Maven Central ya presente en `settings.gradle.kts`).
- **Eliminar de `gradle/libs.versions.toml` y `app/build.gradle.kts`:**
  - `maps-compose` y `play-services-maps`, junto con `manifestPlaceholders["MAPS_API_KEY"]`.
- **En `AndroidManifest.xml`:**
  - Añadir `<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />` (permiso normal no peligroso, sin diálogo en runtime) y eliminar `<meta-data android:name="com.google.android.geo.API_KEY" .../>`.

---

## Estrategia de validación

| Criterio | Verificación técnica planificada | Evidencia esperada |
| --- | --- | --- |
| **CA-01 (Mapa real OSM sin API Key)** | Compilación limpia sin dependencias ni claves de Google Maps (`:app:compileDebugKotlin`, `:app:lintDebug`, `:app:assembleDebug`) + despliegue en dispositivo físico `MVVSE6A6S4IVQ8MJ` + captura en vivo de la pestaña *Mapa*. | APK compilado sin API key; captura visual en dispositivo mostrando calles de Talavera, río Tajo y los 13 marcadores visibles sobre el mapa real. |
| **CA-02 (Interacción y Audio-Guía íntegros)** | Ampliación y ejecución de `ExplorationViewModelTest` con JUnit 5 / MockK + verificación de límite `< 400` líneas por archivo Compose (`OsmComarcaMap.kt`, `ExplorationScreen.kt`, `ExplorationComponents.kt`) + prueba interactiva en dispositivo de chips de zona, toque de marcador y ficha. | `:app:testDebugUnitTest` 100 % verde y comportamiento de zoom/encuadre y audio verificado en vivo. |
| **CA-03 (`docs/STATE.md` y cierre)** | Auditoría cruzada entre `docs/STATE.md`, `git log` y salida real de los comandos ejecutados. | `docs/STATE.md` exacto y sin discrepancias con el código ni marca antigua. |

---

## Orden de implementación

1. Crear `docs/features/07-mapa-openstreetmap-y-cierre/TASKS.md` tras aprobar este plan.
2. Actualizar `gradle/libs.versions.toml`, `app/build.gradle.kts`, `AndroidManifest.xml`, `strings.xml` y eliminar `res/raw/map_style.json`.
3. Migrar `PuntoInteres.kt` a `CoordenadaGeo` y limpiar import en `EventsViewModel.kt`.
4. Implementar `ui/components/OsmComarcaMap.kt` y conectarlo en `ui/screens/ExplorationScreen.kt`.
5. Ampliar `ExplorationViewModelTest.kt` y validar `< 400` líneas por archivo UI.
6. Ejecutar `:app:compileDebugKotlin`, `:app:testDebugUnitTest`, `:app:lintDebug`, `:app:assembleDebug` y verificar visualmente en vivo en el dispositivo conectado (`MVVSE6A6S4IVQ8MJ`).
7. Actualizar `docs/STATE.md` con los resultados empíricos finales y cerrar `TASKS.md`.

---

## Riesgos y decisiones pendientes

- **Riesgo — Bloqueo de descarga de teselas OSM si falta User-Agent o permiso de red:** *Mitigación:* declarar `ACCESS_NETWORK_STATE`, fijar `userAgentValue = "TalaGo/${context.packageName}"` y caché dentro de `context.cacheDir` antes de instanciar `MapView`.
- **Riesgo — Modo oscuro con teselas claras de OSM:** *Mitigación:* aplicar `ColorMatrixColorFilter` de inversión tonal suave en `mapView.overlayManager.tilesOverlay` cuando `isSystemInDarkTheme()` esté activo, manteniendo contraste legible con los marcadores cobalto y ámbar.
- **Decisiones pendientes:** Ninguna.
