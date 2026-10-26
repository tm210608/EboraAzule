# PLAN: Estabilización de Compilación, Eliminación del Escáner de Cerámica y Arquitectura Google MAD

**SPEC de referencia:** [`docs/features/01-estabilizacion-y-arquitectura-mad/SPEC.md`](SPEC.md)  
**Versión de la spec revisada:** 2026-10-16 (v2 — Sin Escáner de Cerámica)  
**Estado:** Aprobado

## Contexto técnico verificado

| Componente o archivo existente | Ruta verificada | Responsabilidad y uso previsto |
| --- | --- | --- |
| `EscaneoScreen.kt`, `EscaneoComponents.kt`, `CollectionScreen.kt`, `CeramicAccessScreen.kt`, `LandscapeCeramicScreen.kt` | `app/src/main/java/com/talaveracity/app/ui/screens/` | Pantallas del escáner/cerámica que se eliminarán del proyecto. |
| `EscaneoViewModel.kt`, `CollectionViewModel.kt` | `app/src/main/java/com/talaveracity/app/ui/viewmodel/` | ViewModels del escáner y colección que se eliminarán. |
| `CeramicPiece.kt` y `CeramicPieceEntity.kt` | `domain/model/` y `data/local/` | Modelos de cerámica que se eliminarán de dominio y de `TalaveraCityDatabase`. |
| `Color.kt`, `Type.kt`, `Typography.kt` | `app/src/main/java/com/talaveracity/app/ui/theme/` | Contienen los 3 primeros errores de compilación actuales. |
| `EventWidgetProvider.kt` | `app/src/main/java/com/talaveracity/app/ui/widget/EventWidgetProvider.kt` | Contiene el 4º error de compilación (`.container.repository`). |

**Convenciones y patrón de referencia:** Clean Architecture + MVVM + UDF inmutable (`val`), Dagger Hilt, Navigation 3, `collectAsStateWithLifecycle()` y JUnit 5.

## Solución propuesta

1. **Eliminación limpia del subsistema de Escaneo y Cerámica:**
   - Eliminar los archivos `EscaneoScreen.kt`, `EscaneoComponents.kt`, `CollectionScreen.kt`, `CeramicAccessScreen.kt`, `LandscapeCeramicScreen.kt`, `EscaneoViewModel.kt`, `CollectionViewModel.kt`, `CeramicPiece.kt` y `CeramicPieceEntity.kt`.
   - Limpiar `Routes.kt` y `NavGraph.kt` dejando solo las rutas de la app informativa y guía (`Splash`, `Welcome`, `CulturalEvents`, `EventDetail`, `Exploration`).
   - Limpiar `EventDao.kt`, `TalaveraCityDatabase.kt`, `CulturalRepository.kt` y `CulturalRepositoryImpl.kt` eliminando los métodos de piezas cerámicas y Gemini Nano.
   - Retirar de `app/build.gradle.kts` las dependencias de `camera-*`, `google-mlkit-objectdetection` y `google-mlkit-genai-prompt`.
2. **Resolución de los 4 Build Blockers:**
   - Restaurar y actualizar los colores en `Color.kt` (`AmarilloCeramica`, `VerdeCobre` y paleta Material 3 Expressive).
   - Eliminar `Type.kt` duplicado y definir `Typography.kt` sin depender del recurso inexistente `R.array.com_google_android_gms_fonts_certs`.
   - En `EventWidgetProvider.kt`, inyectar `CulturalRepository` mediante una interfaz `@EntryPoint` de Hilt (`EntryPointAccessors.fromApplication`) y proteger el ciclo de vida del `BroadcastReceiver` con `goAsync()`.
3. **Protección de Intents y Tests Unitarios JUnit 5:**
   - Crear utilidades seguras para abrir enlaces web de noticias y coordenadas en Google Maps con `runCatching`.
   - Mover los tests de `src/test/java/com/example/eboraazule` a `src/test/java/com/talaveracity/app` bajo JUnit 5.

## Módulos y componentes afectados

| Componente o ruta (`com.talaveracity.app.*`) | Acción | Cambio y responsabilidad | Requisito relacionado |
| --- | --- | --- | --- |
| Archivos de Escáner y Colección Cerámica | Eliminar | Borrar pantallas, ViewModels, entidad Room y modelo de dominio de cerámica. | RF-01 |
| `app/build.gradle.kts` | Modificar | Quitar dependencias de CameraX, ML Kit Object Detection y GenAI Prompt. | RF-01 |
| `domain/repository/CulturalRepository.kt` y `data/repository/CulturalRepositoryImpl.kt` | Modificar | Retirar métodos de cerámica/IA y centrar el repositorio en noticias diarias, agenda y guardados. | RF-01 |
| `data/local/EventDao.kt` y `TalaveraCityDatabase.kt` | Modificar | Retirar `CeramicPieceEntity` y dejar `CachedEventEntity` y `SavedEventEntity`. | RF-01 |
| `ui/theme/Color.kt`, `Type.kt`, `Typography.kt` | Modificar / Eliminar | Resolver colisión de `Typography` y colores faltantes. | RF-02 |
| `ui/widget/EventWidgetProvider.kt` | Modificar | Implementar `@EntryPoint` de Hilt + `goAsync()`. | RF-02 |
| `navigation/Routes.kt` y `NavGraph.kt` | Modificar | Simplificar rutas y proteger `backStack.removeAt`. | RF-01, RF-04 |
| `src/test/java/com/talaveracity/app/*` | Mover / Crear | Suite de tests unitarios en JUnit 5. | RF-05 |

## Estrategia de validación

| Criterio | Método y test existente o propuesto | Entorno y datos necesarios | Evidencia prevista |
| --- | --- | --- | --- |
| **CA-01** | Inspección de archivos y `build.gradle.kts` | Repositorio local | Cero referencias a CameraX, ML Kit o `CeramicPiece` |
| **CA-02** | `.\gradlew.bat :app:compileDebugKotlin` | Compilador Kotlin + KSP | `BUILD SUCCESSFUL` |
| **CA-03** | Revisión y test de apertura de URLs/Mapas | `IntentUtils` | Manejo seguro con `runCatching` |
| **CA-04** | `.\gradlew.bat :app:testDebugUnitTest` | Plataforma JUnit 5 | 100% de tests en verde |

## Orden de implementación

1. **Etapa 1:** Eliminar los archivos y referencias del escáner/colección de cerámica y limpiar `app/build.gradle.kts`, `Routes.kt`, `NavGraph.kt`, `EventDao.kt`, `TalaveraCityDatabase.kt` y `CulturalRepository`.
2. **Etapa 2:** Corregir `Color.kt`, eliminar `Type.kt`, reparar `Typography.kt` y actualizar `EventWidgetProvider.kt` con Hilt `@EntryPoint`.
3. **Etapa 3:** Migrar los tests unitarios a `src/test/java/com/talaveracity/app/` en JUnit 5 y verificar con `:app:compileDebugKotlin` y `:app:testDebugUnitTest`.

## Riesgos y decisiones pendientes

- **Riesgos y medidas acordadas:** Al eliminar `CeramicPieceEntity` de `TalaveraCityDatabase`, incrementar la versión de la base de datos a `6` para que Room reconstruya limpiamente el esquema.
- **Decisiones pendientes:** Ninguna.
