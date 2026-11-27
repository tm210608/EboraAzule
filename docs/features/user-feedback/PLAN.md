# PLAN: Buzón de Sugerencias y Comentarios (TalaGo)

**SPEC de referencia:** `docs/features/user-feedback/SPEC.md`
**Versión de la spec revisada:** Aprobada (2026-11-13)
**Estado:** Aprobado <!-- Borrador | En revisión | Aprobado -->

<!-- PARA LA PERSONA
Copia esta plantilla como PLAN.md junto a la SPEC.md aprobada.
Este documento define la solución técnica. Una vez revisado, el agente puede
derivar TASKS.md con tareas, dependencias y comprobaciones.
-->

<!-- PARA EL AGENTE
- Lee la SPEC.md aprobada, las instrucciones del proyecto y MOBILE_GUIDELINES.md.
  Si falta un documento necesario o la spec no está aprobada, indícalo antes de avanzar.
- Inspecciona el repositorio. Referencia rutas verificadas y distingue las nuevas propuestas.
- Propón una solución proporcional al alcance y coherente con el proyecto.
  Reutiliza lo existente y justifica nuevas dependencias o cambios de arquitectura.
- Distingue hechos, decisiones confirmadas y propuestas. Consulta las decisiones
  no resueltas; haz pocas preguntas por vez y actualiza el plan con las respuestas.
- Referencia los requisitos y criterios por su ID, sin copiar toda la spec.
- Si una decisión cambia el comportamiento o alcance, vuelve a la spec y solicita
  confirmación. No resuelvas una duda de producto mediante una suposición técnica.
- Conserva estos comentarios. No implementes durante la planificación.
- Solicita aprobación antes de marcar el plan como Aprobado. La autorización
  para implementar debe ser explícita; no se deduce del estado de los documentos.
-->

## Contexto técnico verificado

| Componente o archivo existente | Ruta verificada | Responsabilidad y uso previsto |
| --- | --- | --- |
| Rutas Navigation 3 | `app/src/main/java/com/talaveracity/app/navigation/Routes.kt` | Define las rutas `@Serializable` `NavKey`. Se añadirá `Route.Feedback`. |
| Grafo Navigation 3 | `app/src/main/java/com/talaveracity/app/navigation/NavGraph.kt` | Registra los `entry<Route.*>` en `NavDisplay`. Se registrará `Route.Feedback` y el callback de navegación. |
| Cabecera unificada | `app/src/main/java/com/talaveracity/app/ui/components/TalaGoTopBar.kt` | Cabecera de `Hoy`, `Comarcas` y `Guardados`. Se añadirá botón opcional `onFeedbackClick` para abrir `Route.Feedback` (RF-01). |
| Módulo de red Hilt | `app/src/main/java/com/talaveracity/app/di/NetworkModule.kt` | Provee `OkHttpClient` y `Retrofit`. Se reutilizará `OkHttpClient` para crear el servicio `GoogleFormsFeedbackApi`. |
| Módulo de repositorios Hilt | `app/src/main/java/com/talaveracity/app/di/RepositoryModule.kt` | Enlaza interfaces de dominio con implementaciones de `data`. Se vinculará `FeedbackRepository`. |

**Convenciones y patrón de referencia:** Clean Architecture (`presentation -> domain <- data`), `@HiltViewModel` + `SavedStateHandle`, `StateFlow<FeedbackUiState>` inmutable (`val` únicamente) observado con `collectAsStateWithLifecycle()`, `< 400` líneas por archivo UI, Navigation 3 Type-Safe y `@Preview` Claro/Oscuro.

## Solución propuesta

1. **Capa `domain/` (Kotlin puro):**
   - Enum `FeedbackCategory` (`SUGERIR_RUTA`, `PROPONER_EVENTO`, `DATO_DESACTUALIZADO`, `ERROR_MEJORA`), `FeedbackComarca` (`GENERAL`, `TALAVERA`, `SIERRA_SAN_VICENTE`, `LA_JARA`, `CAMPANA_OROPESA`) y modelo `FeedbackSubmission`.
   - Interfaz `FeedbackRepository` con `suspend fun submitFeedback(submission: FeedbackSubmission): Result<Unit>`.
2. **Capa `data/` (Retrofit + Google Forms):**
   - `GoogleFormsFeedbackApi`: endpoint `@FormUrlEncoded` `@POST` hacia `https://docs.google.com/forms/d/e/{formId}/formResponse`.
   - `GoogleFormsConfig`: constantes centralizadas (`FORM_ID` y `ENTRY_*`) fáciles de rellenar con el formulario del usuario (y validación segura si aún está sin configurar, devolviendo un error claro o modo demo configurable).
   - `FeedbackRepositoryImpl`: implementa `FeedbackRepository`, maneja `CancellationException` y errores HTTP/red devolviendo `Result.failure(...)`.
3. **Capa `ui/` (ViewModel + Pantalla Stitch):**
   - `FeedbackViewModel`: mantiene `FeedbackUiState` inmutable en `SavedStateHandle` / `MutableStateFlow` (categoría, comarca, mensaje, alias, `isSubmitting`, `submitSuccess`, `errorMessage`), valida longitud (`10..500` caracteres) y expone `onSubmit()`.
   - `FeedbackScreen` + `FeedbackContent` (`< 400` líneas): diseño *Chronicle Travel Journal* con barra superior con botón Atrás, `FlowRow` de chips para categoría y comarca, `OutlinedTextField` con contador `0/500`, campo opcional de alias, `imePadding()`, botón píldora `Enviar sugerencia`, confirmación y `@Preview` Light/Dark.
4. **Navegación e integración (`RF-01`):**
   - Añadir `onFeedbackClick: (() -> Unit)? = null` en `TalaGoTopBar.kt` (icono discreto de comentario/buzón) y conectarlo desde `CulturalEventsScreen` y `ExplorationScreen` hacia `Route.Feedback`.

## Módulos y componentes afectados

**Tabla de módulos:** No aplica (proyecto de módulo único `:app`).

| Componente o ruta | Acción | Cambio y responsabilidad | Requisito relacionado |
| --- | --- | --- | --- |
| `app/src/main/java/com/talaveracity/app/domain/model/FeedbackModels.kt` | Crear (propuesto) | Enums `FeedbackCategory`, `FeedbackComarca` y `FeedbackSubmission` | RF-02, RF-03 |
| `app/src/main/java/com/talaveracity/app/domain/repository/FeedbackRepository.kt` | Crear (propuesto) | Contrato de envío de sugerencias | RF-03 |
| `app/src/main/java/com/talaveracity/app/data/remote/GoogleFormsFeedbackApi.kt` | Crear (propuesto) | API Retrofit `@FormUrlEncoded` para Google Forms + `GoogleFormsConfig` | RF-03 |
| `app/src/main/java/com/talaveracity/app/data/repository/FeedbackRepositoryImpl.kt` | Crear (propuesto) | Implementación de envío con manejo de errores y `CancellationException` | RF-03 |
| `app/src/main/java/com/talaveracity/app/di/NetworkModule.kt` y `RepositoryModule.kt` | Modificar | Proveer `GoogleFormsFeedbackApi` y enlazar `FeedbackRepository` | RF-03 |
| `app/src/main/java/com/talaveracity/app/ui/viewmodel/FeedbackViewModel.kt` | Crear (propuesto) | Estado UDF inmutable, validaciones (`10..500`) y envío | RF-02, RF-03 |
| `app/src/main/java/com/talaveracity/app/ui/screens/FeedbackScreen.kt` | Crear (propuesto) | Pantalla Stitch Light/Dark con chips, formulario y `imePadding()` | RF-02, RF-04 |
| `app/src/main/java/com/talaveracity/app/ui/components/TalaGoTopBar.kt` | Modificar | Añadir botón discreto opcional `onFeedbackClick` | RF-01 |
| `app/src/main/java/com/talaveracity/app/navigation/Routes.kt` y `NavGraph.kt` | Modificar | Añadir `Route.Feedback` y registrar entrada en `NavDisplay` | RF-01 |
| `app/src/test/java/com/talaveracity/app/ui/viewmodel/FeedbackViewModelTest.kt` | Crear (propuesto) | Tests unitarios JUnit 5 + MockK + CoroutinesTest | CA-02, CA-03, CA-04 |

## Datos y contratos

- **Modelos y contratos:** `FeedbackSubmission(category, comarca, message, alias, appVersion)`.
- **Identificadores y restricciones:** `message` entre `10` y `500` caracteres (`trim().length >= 10`); `alias` máximo `40` caracteres (si vacío, `"Anónimo"`).
- **Origen de los datos:** Entrada del usuario en pantalla; envío `POST` `application/x-www-form-urlencoded` a Google Forms (que devuelve HTTP 200 al registrar la fila en Google Sheets).
- **Persistencia:** No requiere tabla Room ni migración de base de datos en esta versión sencilla.

## Estado, operaciones y errores

- **Gestión del estado:** `FeedbackUiState` inmutable con propiedades `val` y propiedad computada `canSubmit: Boolean = message.trim().length >= 10 && !isSubmitting`.
- **Conservación del estado:** `SavedStateHandle` / `ViewModel` conserva los campos ante rotación o cambio de tema Claro/Oscuro.
- **Concurrencia y errores:** `viewModelScope.launch` con `FeedbackRepository.submitFeedback(...)`. Si falla la red, se mantiene intacto el texto del usuario y se muestra mensaje claro con botón de reintento (`CA-04`). Nunca se silencia `CancellationException`.

## Dependencias y configuración

- No requiere nuevas librerías en `gradle/libs.versions.toml` (reutiliza Retrofit, OkHttp, Hilt, Compose M3 y JUnit 5/MockK existentes).

## Estrategia de validación

| Criterio | Método y test existente o propuesto | Entorno y datos necesarios | Evidencia prevista |
| --- | --- | --- | --- |
| CA-01 | Navegación en dispositivo/emulador | `Hoy` o `Comarcas` con icono en `TalaGoTopBar` | Captura entrando a `Sugerencias` y volviendo atrás |
| CA-02 | Test unitario en `FeedbackViewModelTest` | Mensajes de `< 10` y `>= 10` caracteres | `testDebugUnitTest` en verde |
| CA-03 | Test unitario en `FeedbackViewModelTest` (mock `Result.success`) | Envío válido | Estado `submitSuccess = true` y mensaje limpiado |
| CA-04 | Test unitario en `FeedbackViewModelTest` (mock `Result.failure`) | Error de red simulado | `errorMessage != null` y texto conservado |

**Comandos verificados:** `.\gradlew.bat :app:compileDebugKotlin`, `:app:testDebugUnitTest`, `:app:lintDebug`, `:app:assembleDebug`.

## Orden de implementación

1. Modelos y contrato en `domain/` (`FeedbackModels.kt`, `FeedbackRepository.kt`).
2. Cliente Retrofit Google Forms y repositorio en `data/` + DI en `NetworkModule.kt` / `RepositoryModule.kt`.
3. `FeedbackViewModel.kt` + tests unitarios en `FeedbackViewModelTest.kt`.
4. `FeedbackScreen.kt` (Light/Dark `@Preview`, `< 400` líneas).
5. Integración en `TalaGoTopBar.kt`, `Routes.kt`, `NavGraph.kt`, `CulturalEventsScreen.kt` y `ExplorationScreen.kt`.
6. Verificación completa con Gradle y prueba visual en dispositivo/emulador.

## Riesgos y decisiones pendientes

- **Google Form IDs:** Dejar `GoogleFormsConfig` claramente documentado para que el usuario pegue el `FORM_ID` y los `entry.*` de su Google Form en 2 minutos (o probarlo en vivo en cuanto los cree).
