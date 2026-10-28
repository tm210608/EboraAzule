# TASKS: Sistema de Diseño Material 3 Expressive y Barra Flotante de Navegación (3 Secciones)

**SPEC:** [`SPEC.md`](SPEC.md) (Aprobada)  
**PLAN:** [`PLAN.md`](PLAN.md) (Aprobado)  
**Estado:** Completada (100% Verificada)

- [x] **TASK-01: Paleta "Cobalto & Tajo" y `Theme.kt` expresivo**
  - **Requisitos:** RF-01 | **Criterios:** CA-01
  - **Descripción:** Actualizar `Color.kt` con tonos vibrantes y contenedores tonales (`CobaltoElectrico`, `AmarilloAlfarero`, `TerracotaCoral`, `VerdeTajoMenta`, `surfaceContainer*`), y fijar `dynamicColor = false` por defecto en `Theme.kt`.
  - **Comprobación:** `.\gradlew.bat :app:compileDebugKotlin` ➔ BUILD SUCCESSFUL.

- [x] **TASK-02: Sistema de Formas (`Shapes.kt`), Tipografía Editorial y Física (`ExpressiveMotion.kt`)**
  - **Requisitos:** RF-02, RF-03 | **Criterios:** CA-02
  - **Descripción:** Crear `Shapes.kt`, `ExpressiveMotion.kt` y completar los 15 estilos en `Typography.kt`.
  - **Comprobación:** Compilación limpia y vinculación en `TalaveraCityTheme` ➔ BUILD SUCCESSFUL.

- [x] **TASK-03: Barra Flotante `FloatingExpressiveNavBar` (Hoy, Mapa, Guardados)**
  - **Requisitos:** RF-04 | **Criterios:** CA-03
  - **Descripción:** Crear `ui/components/FloatingExpressiveNavBar.kt` con las 3 secciones informativas, eliminar accesos obsoletos de escaneo/colección, crear `SavedNewsScreen.kt` y `SavedViewModel.kt`, y conectar el shell en `NavGraph.kt`.
  - **Comprobación:** `.\gradlew.bat :app:testDebugUnitTest` y `.\gradlew.bat :app:assembleDebug` ➔ BUILD SUCCESSFUL.
