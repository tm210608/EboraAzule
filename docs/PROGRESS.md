# Progreso Tuverá (actualizado 2026-11-30)

## Hito actual — Rebranding integral a `Tuverá` y sistema visual `Cobalto Fanzine` (Etapas A–C)
- **Estrategia, marca y especificación (Etapa A):**
  - Marca oficial cerrada: **`Tuverá`** (*"Planes en Talavera y comarca que no fallan."*).
  - Documentación SDMD aprobada: `docs/features/rebranding/SPEC.md`, `PLAN.md`, `TASKS.md` (`T-01`..`T-20`), `docs/rebranding/BRAND.md` y `docs/rebranding/VISUAL.md`.
  - Skills activas: `.agent/skills/cobalto-fanzine-design/SKILL.md` y `.agent/skills/tuvera-brand-voice/SKILL.md`.
- **Tema, dominio y capa de datos sin servidor (Etapa B):**
  - Tema `Cobalto Fanzine` (`Color.kt`, `Theme.kt`, `Typography.kt` con `Space Grotesk` / `DM Sans` / `Space Mono`, `Shapes.kt`, `ExpressiveMotion.kt`, `BrandTopBar.kt`, `CeramicStampComponents.kt`, icono adaptativo y strings `Tuverá`).
  - Catálogo embebido `app/src/main/assets/evergreen_plans.json`, Room `version = 8` con `MIGRATION_7_8` explícita (preservando `saved_events`), `PlanRepositoryImpl` offline-first, `WeatherRepositoryImpl` (Open-Meteo con degradación silenciosa), `GetTodayPlansUseCase`, `PickRandomPlanUseCase` y `SettingsDataStore` ampliado (intereses, zona, tema).
- **UI Compose, Navigation 3 y tests unitarios (Etapa C1 + C2):**
  - Bienvenida exprés de 1 pantalla (`SplashScreen`, `WelcomeScreen`, `StartupViewModel`).
  - Pantalla estrella `"¿Qué hago hoy?"` (`HoyViewModel`, `HoyScreen`, `HoyFiltersAndSurprise`, `HoyComponents`, `HoySupportBlocks`) con filtros temporales/vibra, clima ligero, `"Sorpréndeme"`, Bento Hero `1.5.dp`, escapadas comarcales y bloque compacto de máx. 3 titulares RSS.
  - Ficha de plan (`PlanDetailViewModel`, `PlanDetailScreen`, `PlanDetailComponents`) con guardado offline, compartir `Tuverá`, mapas externos, recordatorio local (`POST_NOTIFICATIONS` bajo demanda) y audio-guía TTS discreta.
  - Secciones evolucionadas: `Explorar` (`Mapa`/`Lista` + filtros comarca/duración/experiencia + `PoiDetailScreen`), `Actualidad y Servicios` (`Utilidades Talavera` + prensa 15 días + `EventDetailScreen`), `Mis Planes` (`Para hacer`, `Rutas`, `Lecturas` + recordatorios + `"Deshacer"`), `Buzón Local` (`FeedbackScreen`) y widget (`EventWidgetProvider`).
  - Cableado final en `MainActivity.kt`, `Routes.kt`, `NavGraph.kt` (`TuveraNavGraph` con 4 pestañas y preservación de estado) y `FloatingExpressiveNavBar.kt`, retirando pantallas legadas de `TalaGo`.

## Pendiente (Etapa D — QA y validación en dispositivo)
1. **Puerta de Calidad Gradle y Auditoría (`T-19`):** `compileDebugKotlin`, `testDebugUnitTest`, `lintDebug`, `assembleDebug` y revisión final de criterios `CA-01..CA-11`.
2. **Validación en emulador / dispositivo físico (`T-20`):** flujo completo `CA-01..CA-11`, modo avión, permisos, rotación, `fontScale` grande y widget de escritorio.
3. **Commit limpio:** pendiente tras cerrar Etapa D y revisión final.
