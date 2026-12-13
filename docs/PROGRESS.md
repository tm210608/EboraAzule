# Progreso Tuverá (actualizado 2026-12-13)

## Hito actual — Rebranding integral a `Tuverá` y sistema visual `Cobalto Fanzine` (Etapas A–D completadas)
- **Estrategia, marca y especificación (Etapa A):**
  - Marca oficial cerrada: **`Tuverá`** (*"Planes en Talavera y comarca que no fallan."*).
  - Documentación SDMD aprobada: `docs/features/rebranding/SPEC.md`, `PLAN.md`, `TASKS.md` (`T-01`..`T-20`), `docs/rebranding/BRAND.md` y `docs/rebranding/VISUAL.md`.
  - Skills activas: `.agent/skills/cobalto-fanzine-design/SKILL.md` y `.agent/skills/tuvera-brand-voice/SKILL.md`.
- **Tema, dominio y capa de datos sin servidor (Etapa B):**
  - Tema `Cobalto Fanzine` (`Color.kt`, `Theme.kt`, `Typography.kt` con `Space Grotesk` / `DM Sans` / `Space Mono`, `Shapes.kt`, `ExpressiveMotion.kt`, `BrandTopBar.kt`, `CeramicStampComponents.kt`, icono adaptativo y strings `Tuverá`).
  - Catálogo embebido `app/src/main/assets/evergreen_plans.json`, Room `version = 8` con `MIGRATION_7_8` explícita (preservando `saved_events`), `PlanRepositoryImpl` offline-first, `WeatherRepositoryImpl` (Open-Meteo con degradación silenciosa), `GetTodayPlansUseCase`, `PickRandomPlanUseCase` y `SettingsDataStore` ampliado (intereses, zona, tema).
- **UI Compose, Navigation 3 y tests unitarios (Etapa C + Puerta Gradle D):**
  - Puerta de Calidad (`T-19`) en verde tras los últimos ajustes: `compileDebugKotlin`, `testDebugUnitTest` (**44 suites, 227 tests, 0 fallos**), `lintDebug` (0 errores) y `assembleDebug`.
- **Ajustes tras pruebas reales en móvil físico (`2026-12-07`, rama `rebranding`):**
  - `e28db5f`: Portada `Hoy` minimalista (saludo corto, 1 sola fila de 4 filtros + `"Sorpréndeme"`, bordes suaves `1.dp` `outlineVariant`, acotación de `OsmComarcaMap` con `clipToBounds()`/`zIndex`, 1 fila de filtros en `Explorar`).
  - `7ef91d9`: Corrección de altura en `PoiMapCarousel` sobre el mapa (sin `.fillMaxHeight()` deformando tarjetas).
  - `8b72048`: Priorización de noticia/actualidad relevante de Talavera ciudad como Hero principal en `Hoy` (`featuredHeadline`) en lugar de `"Este Finde"`.
  - `134f0df`: URLs reales `200 OK` en `Utilidades Talavera` (`https://farmaciasdeguardia.cofcam.es/`, `https://www.monbus.es/es`, `https://www.talavera.es/agenda`).

## Cierre (`T-20` y paso a `main`)
1. **Validación final en móvil físico (`T-20`) completada:** verificado en `2412DPC0AG` (`rodin_eea`, Android 17) con capturas reales de `Hoy`, `Explorar`, `Actualidad y Servicios` y `Mis Planes`, sin errores en `logcat`.
2. **Paso a `main` y release:** rama `rebranding` fusionada en `main` y `app-release.apk` compilado e instalado en el dispositivo.
