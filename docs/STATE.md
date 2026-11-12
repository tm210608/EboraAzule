# Estado del Proyecto: TalaGo

**Aplicación:** **TalaGo** (`com.talaveracity.app`, evolución desde *TalaveraCity*)  
**Última actualización:** 2026-11-12  
**Estado general:** Fases `01` a `09` completadas — rediseño editorial profesional inspirado en Google Stitch (*Contemporary Exploration*) homogeneizado en todas las pantallas (Hoy, Comarcas/Mapa, Guardados y Detalle de Crónica) con fondo atmosférico Atardecer Cerámico, tarjetas en cristal esmerilado translúcido, acentos dorados alfareros y catálogo ampliado a `18` rutas de Talavera y sus 3 comarcas (**Sierra de San Vicente**, **La Jara** y **Campana de Oropesa**).

---

## Arquitectura y Stack Activo

- **Arquitectura:** Clean Architecture + MVVM + UDF inmutable (`StateFlow`) + Room Offline-First + Dagger Hilt (`2.55`) + Navigation 3 Type-Safe (`1.1.1`).
- **Sistema Visual Fusión Stitch (Fase 08 — Atardecer Cerámico Translúcido):** Fondo atmosférico multicapa con fotografía del Puente Viejo difuminada al atardecer sobre el río Tajo, baño en Azul Cobalto (`#0A2B5E`), destellos en Ámbar Dorado Alfarero (`#D4A338`), cenefa de azulejería renacentista, cabecera monumental `TalaGo.` en Serif con punto dorado y botones translúcidos, tarjeta Hero de bitácora, carrusel horizontal de comarcas con sellos de viaje (`SELLO #01`, `SELLO #02`, etc.), feed de crónicas locales y barra flotante en cristal esmerilado de 4 pestañas (**Hoy**, **Comarcas**, **Agenda**, **Guardados**).
- **Actualidad Diaria RSS (Fases 03, 05 & 08):** Lectura diaria de noticias locales y comarcales (*La Voz del Tajo — Talavera y Comarcas*, *LOVE Talavera*, *Cover Talavera*), buscador desplegable, modo lectura/detalle (`EventDetailScreen`), guardados offline (`SavedNewsScreen`) y widget en pantalla de inicio (`EventWidgetProvider`).
- **Mapa Interactivo y Comarcas (Fases 04, 05, 07 & 08):** Visor cartográfico OpenStreetMap sin API Key mediante `org.osmdroid:osmdroid-android:6.1.20` (`OsmComarcaMap.kt`), `18` rutas y destinos en `PuntoInteres` organizados por `ZonaGuia` (**Sierra de San Vicente**, **La Jara**, **Campana de Oropesa** y **Talavera Ciudad**) con fotografía panorámica, duración, dificultad y Audio-Guía TTS.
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
| **Fase 07** | [`07-mapa-openstreetmap-y-cierre`](features/07-mapa-openstreetmap-y-cierre/SPEC.md) | `007f1c6` | Completada |
| **Fase 08** | [`08-rediseno-editorial-y-rutas-comarca`](features/08-rediseno-editorial-y-rutas-comarca/SPEC.md) | `133878d` | Completada |
| **Fase 09** | [`09-homogeneizacion-diseno-editorial-pantallas`](features/09-homogeneizacion-diseno-editorial-pantallas/SPEC.md) | Fase 09 | Completada |

---

## Verificación Empírica Reciente (Fase 09)

- **Regla de monolitos (`< 400` líneas por archivo Compose):** 100% cumplida en todos los archivos de pantalla (incluyendo la descomposición de componentes auxiliares en `ComarcasCarouselBanner.kt`, `CulturalEventsFeedFilters.kt`, `PoiInfoSheet.kt` y `ExplorationComponents.kt`).
- **Compilación, Tests Unitarios e Instalación (`.\gradlew.bat :app:compileDebugKotlin :app:testDebugUnitTest :app:installDebug`):** `BUILD SUCCESSFUL` con `30` tests unitarios en verde (`0` fallos).
- **Validación en dispositivo físico Xiaomi (`2412DPC0AG`):** APK instalada y ejecutada en vivo, verificando con capturas de pantalla la atmósfera Atardecer Cerámico, cabeceras monumentales serif con punto dorado y tarjetas translúcidas en Hoy, Comarcas, Guardados y Detalle de Crónica.
