# TASKS: Buzón de Sugerencias y Comentarios (TalaGo)

**SPEC:** `docs/features/user-feedback/SPEC.md` (Aprobada)
**PLAN:** `docs/features/user-feedback/PLAN.md` (Aprobado)
**Estado:** Completado (`T-01`..`T-06` verificadas)

---

## Tareas

- [x] **T-01:** Crear `FeedbackModels.kt` y `FeedbackRepository.kt` en `domain/` (`RF-02`, `RF-03`).
- [x] **T-02:** Crear `GoogleFormsFeedbackApi.kt` (con `GoogleFormsConfig`), `FeedbackRepositoryImpl.kt` en `data/` y enlazarlos en `NetworkModule.kt` y `RepositoryModule.kt` (`RF-03`).
- [x] **T-03:** Crear `FeedbackViewModel.kt` con estado inmutable y validación `10..500` caracteres + `FeedbackViewModelTest.kt` (`CA-02`, `CA-03`, `CA-04`).
- [x] **T-04:** Crear `FeedbackScreen.kt` (`< 400` líneas) con diseño *Chronicle Travel Journal* Claro/Oscuro, `FlowRow` de chips, contador, `imePadding()` y `@Preview` Light/Dark (`RF-02`, `RF-04`).
- [x] **T-05:** Añadir botón discreto `onFeedbackClick` en `TalaGoTopBar.kt`, registrar `Route.Feedback` en `Routes.kt` y `NavGraph.kt`, y conectarlo en `CulturalEventsScreen.kt` y `ExplorationScreen.kt` (`RF-01`, `CA-01`).
- [x] **T-06:** Ejecutar puerta de calidad Gradle (`compileDebugKotlin`, `testDebugUnitTest`, `lintDebug`, `assembleDebug`) y verificar visualmente en dispositivo/emulador.
