# TASKS: Fase 07 — Mapa Real OpenStreetMap (Sin API Key) y Documentación de Estado y Cierre

**Estado:** Completada  
**Basado en PLAN:** [`PLAN.md`](PLAN.md) (`Aprobado`)  
**Basado en SPEC:** [`SPEC.md`](SPEC.md) (`Aprobada`)

---

## Checklist de Tareas Atómicas

- [x] **T-01 (RF-01, CA-01) — Dependencias OpenStreetMap, permisos y limpieza Google Maps:**
  - Sustituir `maps-compose` y `play-services-maps` por `org.osmdroid:osmdroid-android:6.1.20` en `gradle/libs.versions.toml` y `app/build.gradle.kts`, retirando `manifestPlaceholders["MAPS_API_KEY"]`.
  - Añadir `<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />` y retirar `<meta-data android:name="com.google.android.geo.API_KEY" .../>` en `AndroidManifest.xml`.
  - Eliminar `google_maps_key` y `res/raw/map_style.json`, añadiendo cadena de atribución `osm_attribution` en `values/strings.xml` y `values-en/strings.xml`.
- [x] **T-02 (RF-02, CA-02) — Desacoplar coordenadas en dominio y limpiar imports:**
  - Crear `@Immutable data class CoordenadaGeo(val latitude: Double, val longitude: Double)` en `domain/model/PuntoInteres.kt`, migrando `ZonaGuia.centerCoords` y `PuntoInteres.coords` con zooms `Double`.
  - Sustituir `LatLng` por `CoordenadaGeo` en `ui/viewmodel/EventsViewModel.kt`.
- [x] **T-03 (RF-01, RF-02, CA-01, CA-02) — Componente `OsmComarcaMap.kt` e integración en `ExplorationScreen.kt`:**
  - Crear `ui/components/OsmComarcaMap.kt` (`266` líneas, `< 400`) configurando `osmdroid` (`load`, `userAgentValue`, caché en `context.cacheDir`), `setDestroyMode(false)` + `onRelease` en `AndroidView` para preservar el motor de teselas con Navigation 3, `LifecycleEventObserver`, marcadores neo-cerámicos (normal vs seleccionado), filtro nocturno suave en modo oscuro y `animateTo` al cambiar de zona o POI.
  - Conectar `OsmComarcaMap` en `ExplorationScreen.kt` (`271` líneas, `< 400`) con atribución `© OpenStreetMap` y preservando filtros zonales, carrusel inferior, `InfoPanel` y `FloatingAudioMiniPlayer`.
- [x] **T-04 (CA-02) — Ampliar `ExplorationViewModelTest.kt`:**
  - Verificar en `ExplorationViewModelTest.kt` selección/minimización de POI con audio activo, cambio de zona y validez geográfica de las coordenadas de los 13 POIs.
- [x] **T-05 (RF-03, CA-03) — Actualizar `docs/STATE.md`:**
  - Actualizar `docs/STATE.md` con **TalaGo**, tabla de Fases `01` a `07`, exclusiones vigentes y evidencias reales de verificación.
- [x] **T-06 (Verificación Empírica CA-01..CA-03) — Gradle, conteo de líneas y captura en vivo:**
  - Comprobado que ningún archivo UI supera las `400` líneas.
  - Ejecutado `.\gradlew.bat :app:compileDebugKotlin :app:testDebugUnitTest :app:lintDebug :app:assembleDebug` después de la última edición (`28/28` tests OK, `0` errores Lint).
  - Instalado APK actualizado en el teléfono `2412DPC0AG` (`MVVSE6A6S4IVQ8MJ`) y verificado en vivo en la pestaña *Mapa* con calles reales de Talavera de la Reina, Río Tajo, marcadores neo-cerámicos y atribución OpenStreetMap.
