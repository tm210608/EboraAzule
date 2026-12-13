# Progreso Tuverah (actualizado 2026-12-13)

## Hito actual — Rebranding integral a `Tuverah` y sistema visual `Cobalto Fanzine` (Etapas A–D completadas)
- **Estrategia, marca y especificación (Etapa A):**
  - Marca oficial cerrada: **`Tuverah`** (actualizada desde `Tuverá` sin tilde y con `h` final; *"Planes en Talavera y comarca que no fallan."*).
  - Documentación SDMD aprobada: `docs/features/rebranding/SPEC.md`, `PLAN.md`, `TASKS.md` (`T-01`..`T-20`), `docs/rebranding/BRAND.md` y `docs/rebranding/VISUAL.md`.
  - Skills activas: `.agent/skills/cobalto-fanzine-design/SKILL.md` y `.agent/skills/tuvera-brand-voice/SKILL.md`.
- **Tema, dominio y capa de datos sin servidor (Etapa B):**
  - Tema `Cobalto Fanzine` (`Color.kt`, `Theme.kt`, `Typography.kt` con `Space Grotesk` / `DM Sans` / `Space Mono`, `Shapes.kt`, `ExpressiveMotion.kt`, `BrandTopBar.kt`, `CeramicStampComponents.kt`, icono adaptativo y strings `Tuverah`).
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
2. **Paso a `main` y limpieza técnica:** rama `rebranding` fusionada en `main`, tokens deprecados sustituidos y warning en `HoyScreen` resuelto (`50b85c9`).

## Preparación de Release y Catálogo Remoto (`2026-12-13`, rama `main`)
1. **Actualización de marca a `Tuverah`:** retirada la tilde y añadida `h` final en todos los textos visibles, `evergreen_plans.json`, widget, plantillas de compartir, notificaciones, tests y guías activas.
2. **Catálogo dinámico remoto sin servidor:** creado `catalog/plans.json` en `main` con 4 planes curados de ciudad y comarcas, conectado en `StaticPlansApiService.STATIC_PLANS_URL` vía GitHub Raw (`200 OK`) y validado por `EvergreenPlansDeserializationTest`.
3. **Listo para Google Play (R8 + keystore local):** activados `isMinifyEnabled = true` e `isShrinkResources = true` en `release`, eliminadas dependencias Moshi sin uso, configuradas reglas ProGuard/R8 en `app/proguard-rules.pro` y generado keystore PKCS12 local (`tuverah-release.jks` + `keystore.properties`, excluidos en `.gitignore`, con plantilla `keystore.properties.example`). Compilados y firmados `app-release.apk` y `app-release.aab` con `lintDebug` en verde.
4. **Ampliación de fuentes RSS locales y comarcales (11 canales en 6 medios):** añadidos *La Voz del Tajo* (`Talavera 100`, `Cultura y Ocio 101`, `Deportes 14`), *ToledoDiario* (`Talavera de la Reina`), *CLM24* (`Toledo`, filtrado automáticamente a Talavera/comarca) y *El Digital CLM / El Español* (filtrado automáticamente a Talavera/comarca) mediante `TalaveraRssParser.isTalaveraOrComarcaRelevant(...)`.
