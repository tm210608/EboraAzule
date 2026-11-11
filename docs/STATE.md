# Estado del Proyecto: TalaGo

**Aplicación:** **TalaGo** (`com.talaveracity.app`, evolución desde *TalaveraCity*)  
**Última actualización:** 2026-11-11  
**Estado general:** Fases `01` a `07` completadas — app informativa y guía turística diaria de Talavera de la Reina y su Comarca con mapa **OpenStreetMap** en producción sin clave comercial.

---

## Arquitectura y Stack Activo

- **Arquitectura:** Clean Architecture + MVVM + UDF inmutable (`StateFlow`) + Room Offline-First + Dagger Hilt (`2.55`) + Navigation 3 Type-Safe (`1.1.1`).
- **Identidad y Arranque (Fase 06):** Marca **TalaGo**, emblema neo-cerámico (`TalaGoEmblem`), pantalla `SplashScreen` (`450 ms`), onboarding visual Bento (`WelcomeScreen`) con persistencia en DataStore y cabecera `"Hoy"` unificada.
- **Actualidad Diaria RSS (Fases 03 & 05):** Lectura diaria de noticias locales y comarcales (*La Voz del Tajo — Talavera y Comarcas*, *LOVE Talavera*, *Cover Talavera*), búsqueda instantánea, modo lectura/detalle (`EventDetailScreen`), guardados offline (`SavedNewsScreen`) y widget en pantalla de inicio (`EventWidgetProvider`).
- **Mapa Interactivo y Audio-Guía (Fases 04, 05 & 07):** Visor cartográfico OpenStreetMap sin API Key mediante `org.osmdroid:osmdroid-android:6.1.20` (`OsmComarcaMap.kt` y modelo de dominio desacoplado `CoordenadaGeo`), `13` lugares de interés (`PuntoInteres`) con filtros por `ZonaGuia`, marcadores neo-cerámicos, ficha `InfoPanel`, `"Cómo llegar"` y Audio-Guía TTS con `FloatingAudioMiniPlayer`.
- **Exclusiones Explícitas de Alcance:** El escaneo cerámico por cámara (`CameraX` / `ML Kit` / `Gemini Nano`) y el coleccionador de azulejos permanecen fuera de alcance por decisión del usuario.

---

## Historial de Fases SDMD (`docs/features/`)

| Fase | Carpeta / Especificación | Commit Base | Estado |
| :--- | :--- | :--- | :--- |
| **Fase 01** | [`01-estabilizacion-y-arquitectura-mad`](features/01-estabilizacion-y-arquitectura-mad/SPEC.md) | `c5e5646` | Completada |
| **Fase 02** | [`02-sistema-diseno-m3-expressive`](features/02-sistema-diseno-m3-expressive/SPEC.md) | `9a71d6a` | Completada |
| **Fase 03** | [`03-hub-descubrimiento-juvenil`](features/03-hub-descubrimiento-juvenil/SPEC.md) | `2ef8f8b` | Completada |
| **Fase 04** | [`04-rutas-escaner-y-pasaporte-ceramico`](features/04-rutas-escaner-y-pasaporte-ceramico/SPEC.md) | `8299b93` | Completada |
| **Fase 05** | [`05-mejoras-competitivas-m3-expressive`](features/05-mejoras-competitivas-m3-expressive/SPEC.md) | `c865984` | Completada |
| **Fase 06** | [`06-rediseno-inicio-y-rebranding`](features/06-rediseno-inicio-y-rebranding/SPEC.md) | `0920b7e` | Completada |
| **Fase 07** | [`07-mapa-openstreetmap-y-cierre`](features/07-mapa-openstreetmap-y-cierre/SPEC.md) | Cierre Fase 07 | Completada |

---

## Verificación Empírica Reciente (Fase 07)

- **Regla de monolitos (`< 400` líneas por archivo Compose):** Cumplida en toda la capa `ui/` (`OsmComarcaMap.kt`: `266` líneas; `ExplorationScreen.kt`: `271`; máximo en `ui/`: `CulturalEventsComponents.kt` con `385`).
- **Compilación, Tests, Lint y APK (`.\gradlew.bat :app:compileDebugKotlin :app:testDebugUnitTest :app:lintDebug :app:assembleDebug`):** `BUILD SUCCESSFUL` ejecutado tras el último cambio en el código.
- **Tests Unitarios (`JUnit 5`):** `28` tests ejecutados en `8` suites (`EntityMappingTest`: `2`, `TalaveraRssParserTest`: `4`, `GetEventsUseCaseTest`: `2`, `GreetingSlotTest`: `3`, `EventsViewModelTest`: `3`, `ExplorationViewModelTest`: `6`, `SavedViewModelTest`: `2`, `StartupViewModelTest`: `6`) con `0` fallos, `0` errores y `0` omitidos.
- **Android Lint (`lint-results-debug.html`):** `0` errores (`90` advertencias generales de proyecto/dependencias).
- **Validación en dispositivo físico (`2412DPC0AG`, Android 16, serial `MVVSE6A6S4IVQ8MJ`):** Instalación incremental (`-r`) verificada visualmente con descarga real de teselas OpenStreetMap sobre Talavera de la Reina y el Río Tajo, `13` lugares de interés, chips de filtro, carrusel inferior, barra flotante y etiqueta `© OpenStreetMap colaboradores`.

---

## Siguientes Pasos Opcionales

- Revisar visualmente los cambios de la Fase 07 y confirmar `git commit` cuando lo desees.
- Futuras mejoras opcionales fuera del alcance actual: ampliar el catálogo de rutas comarcales en `PuntoInteres` o ajustar estilos visuales tras uso diario en tu móvil.
