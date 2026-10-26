# TASKS: Estabilización de Compilación, Eliminación del Escáner de Cerámica y Arquitectura Google MAD

**SPEC:** [`SPEC.md`](SPEC.md) (Aprobada)  
**PLAN:** [`PLAN.md`](PLAN.md) (Aprobado)  
**Estado:** Completada ✅

- [x] **TASK-01: Eliminar subsistema de Escaneo y Colección de Cerámica**
  - **Requisitos:** RF-01 | **Criterios:** CA-01
  - **Descripción:** Eliminar `EscaneoScreen.kt`, `EscaneoComponents.kt`, `CollectionScreen.kt`, `CeramicAccessScreen.kt`, `LandscapeCeramicScreen.kt`, `EscaneoViewModel.kt`, `CollectionViewModel.kt`, `CeramicPiece.kt` y `CeramicPieceEntity.kt`. Retirar sus rutas de `Routes.kt` y `NavGraph.kt`, métodos de `CulturalRepository` / `EventDao` y dependencias de CameraX/MLKit en `app/build.gradle.kts`.
  - **Comprobación:** Verificado. No quedan referencias a clases de escaneo ni cerámica.

- [x] **TASK-02: Reparar colores, tipografía duplicada y certificados de fuentes**
  - **Requisitos:** RF-02 | **Criterios:** CA-02
  - **Descripción:** Restaurar `AmarilloCeramica` y `VerdeCobre` en `Color.kt`, eliminar `Type.kt` duplicado y corregir `Typography.kt` sin depender de `R.array.com_google_android_gms_fonts_certs`.
  - **Comprobación:** Verificado. Compilación limpia del paquete `ui.theme`.

- [x] **TASK-03: Reparar inyección Hilt en `EventWidgetProvider`**
  - **Requisitos:** RF-02 | **Criterios:** CA-02
  - **Descripción:** Implementar `@EntryPoint` de Hilt en `EventWidgetProvider.kt` usando `EntryPointAccessors.fromApplication` y `goAsync()`.
  - **Comprobación:** Verificado. `.\gradlew.bat :app:compileDebugKotlin` finalizó con éxito (`BUILD SUCCESSFUL`).

- [x] **TASK-04: Proteger Intents externos (Web y Mapas) y Notificaciones**
  - **Requisitos:** RF-03, RF-04 | **Criterios:** CA-03
  - **Descripción:** Crear funciones seguras en `IntentUtils.kt` para abrir enlaces de noticias y ubicaciones de Google Maps con `runCatching` y verificar `POST_NOTIFICATIONS` en `NotificationHelper.kt`.
  - **Comprobación:** Verificado. Compilación sin errores ni advertencias de seguridad.

- [x] **TASK-05: Migrar y ampliar Suite de Tests Unitarios JUnit 5**
  - **Requisitos:** RF-05 | **Criterios:** CA-04
  - **Descripción:** Mover los tests de `com/example/eboraazule` a `com/talaveracity/app`, actualizar a JUnit 5 con `junit-platform-launcher` y verificar con Gradle.
  - **Comprobación:** Verificado. `.\gradlew.bat :app:testDebugUnitTest` 100% en verde.
