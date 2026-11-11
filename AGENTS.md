# AGENTS.md — Guía para Agentes de IA en TalaveraCity

Este archivo proporciona la guía autoritativa para los agentes de programación con IA que trabajan en el repositorio **TalaveraCity**. Todas las rutas en este documento son relativas a la raíz del repositorio.

## Lectura Obligatoria

Antes de planificar, revisar o modificar este proyecto, lee íntegramente:
- [`docs/GENERIC_RULES.md`](docs/GENERIC_RULES.md)
- [`docs/MOBILE_GUIDELINES.md`](docs/MOBILE_GUIDELINES.md)
- [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md)
- [`docs/DEVELOPMENT_WORKFLOW.md`](docs/DEVELOPMENT_WORKFLOW.md)
- [`docs/HILT_DI_GUIDE.md`](docs/HILT_DI_GUIDE.md)

`GENERIC_RULES.md` contiene las reglas de trabajo reutilizables. Este archivo añade las convenciones específicas de Android, el lenguaje visual **Material 3 Expressive** juvenil y el flujo de trabajo **Spec-Driven Mobile Development (SDMD)**. Ningún archivo invalida las instrucciones explícitas del usuario. Si los documentos entran en conflicto de forma que afecte al comportamiento o al alcance, aclara el conflicto antes de implementar la parte afectada.

---

## Descripción General del Proyecto

Aplicación nativa de Android moderna, juvenil e intuitiva de **uso personal informativo y turístico sobre Talavera de la Reina y su Comarca** (*Tierras de Talavera: Sierra de San Vicente, La Jara, Campana de Oropesa*), con **actualización diaria de noticias locales y comarcales**, agenda cultural y guía interactiva.

- **Módulo único:** `app`
- **Namespace / Application ID:** `com.talaveracity.app`
- **Arquitectura:** Clean Architecture + MVVM + Unidirectional Data Flow (UDF) + Offline-First
- **Diseño UI/UX:** **Material 3 Expressive** ("Neo-Cerámica Juvenil": formas orgánicas y asimétricas, físicas `spring`, tipografía expresiva, paleta vibrante Cobalto Eléctrico / Amarillo Alfarero / Terracota Coral / Verde Tajo, barra flotante de navegación y Bento Grids)
- **Fuentes de Actualidad Diaria (RSS/Atom):** *La Voz del Tajo* (Talavera y Comarcas), *LOVE Talavera* y *Cover Talavera*.
- **Exclusión Explícita de Alcance:** El escaneo de cerámica por cámara (CameraX / ML Kit / Gemini Nano) y el coleccionador de azulejos han sido **eliminados del alcance** por decisión del usuario para mantener la app ligera, rápida y 100% enfocada en información diaria, agenda y guía de la ciudad y su comarca.
- **Stack Técnico:** Kotlin 2.2.10, AGP 9.2.1, `compileSdk = 37`, `minSdk = 24`, Jetpack Compose, Navigation 3 Type-Safe (`1.1.1`), Material 3 Adaptive (`1.2.0`), Room (`2.7.0`), Dagger Hilt (`2.55`), Retrofit (`2.12.0`), OkHttp (`4.10.0`), Coil (`2.7.0`), OpenStreetMap vía osmdroid (`6.1.20`, sin API key).

---

## Comandos Oficiales

Ejecuta los comandos desde la raíz del repositorio utilizando el wrapper de Gradle (`gradlew.bat` en Windows / `./gradlew` en Unix):

```powershell
.\gradlew.bat :app:compileDebugKotlin   # Compilación rápida de Kotlin + KSP (Hilt/Room)
.\gradlew.bat :app:testDebugUnitTest    # Ejecución de tests unitarios locales (JUnit 5 Platform)
.\gradlew.bat :app:lintDebug            # Análisis estático Android Lint
.\gradlew.bat :app:assembleDebug        # Generación del APK debug
```

Al reportar la salida de Gradle, mantenla concisa (resumen de éxitos o fallos). Evita saturar el registro del chat.

---

## Flujo de Trabajo Spec-Driven Mobile Development (SDMD)

Cada funcionalidad nueva o refactorización sigue un proceso estricto de **4 etapas con puertas de validación**:

```text
docs/features/<feature-name>/
├── SPEC.md           # Copiado de docs/SPEC_TEMPLATE.md (QUÉ: producto, UX y reglas de negocio)
├── PLAN.md           # Copiado de docs/PLAN_TEMPLATE.md (CÓMO: diseño técnico y arquitectura)
└── TASKS.md          # Lista de tareas atómicas y verificables derivadas del PLAN aprobado
```

### Secuencia de Etapas y Aprobaciones

1. **Etapa 1 — Especificación (`SPEC.md`):**
   - Define *qué* construir y *para quién*: necesidades del usuario, alcance, requisitos `RF-XX`, criterios de aceptación observables `CA-XX` (Dado/Cuando/Entonces) y tabla de comportamiento mobile de [`docs/MOBILE_GUIDELINES.md`](docs/MOBILE_GUIDELINES.md).
   - **Prohibido incluir código, rutas de archivos o diseño de clases/tablas.**
   - Estado: `Borrador` -> `En revisión` -> `Aprobada` (la aprobación debe provenir explícitamente del usuario).
2. **Etapa 2 — Plan Técnico (`PLAN.md`):**
   - Define *cómo* construirlo: contexto técnico existente verificado, componentes afectados en `com.talaveracity.app`, modelos de datos/contratos, manejo de estado UDF y errores, cambios de dependencias y estrategia de validación por cada `CA-XX`.
   - Estado: `Borrador` -> `En revisión` -> `Aprobado` (requiere aprobación explícita del usuario).
3. **Etapa 3 — Desglose de Tareas (`TASKS.md`):**
   - Deriva tareas pequeñas, ordenadas y verificables directamente del plan aprobado, vinculadas a `RF-XX` / `CA-XX`.
4. **Etapa 4 — Implementación y Validación:**
   - Implementa únicamente lo que está dentro del alcance aprobado.
   - Verifica cada tarea con evidencia real (tests unitarios, compilación Kotlin, comprobaciones de UI/Previews) antes de marcar `[x]`. Nunca asumas que el código funciona sin ejecutar la verificación.

---

## Reglas Arquitectónicas Nucleares (Google MAD & Material 3 Expressive)

- **Cero Monolitos de UI:** Ningún archivo Composable debe superar las **400 líneas**. Divide pantallas complejas en contenedor con estado (`*Screen`) + presentación sin estado (`*Content`) + subcomponentes reutilizables con *State Hoisting*.
- **ViewModels Acotados con Hilt:** Evita *God ViewModels*. Cada pantalla o subflujo tiene su propio `@HiltViewModel` con estado acotado a su ciclo de vida.
- **Estado UDF Inmutable:** Las clases de estado de UI (`UiState`) deben tener estrictamente propiedades `val`. Nunca uses `var` ni colecciones mutables dentro de modelos de estado. Las actualizaciones de estado deben emitirse mediante copias inmutables (`_uiState.update { it.copy(...) }`).
- **Navegación Type-Safe (Navigation 3):** Usa objetos y `data class` `@Serializable` que implementen `NavKey` en [`Routes.kt`](app/src/main/java/com/talaveracity/app/navigation/Routes.kt). Evita rutas basadas en strings hardcodeados.
- **Consciencia del Ciclo de Vida:** Usa siempre `collectAsStateWithLifecycle()` en los Composables al observar `StateFlow`.
- **SavedStateHandle:** Usa `SavedStateHandle` en los ViewModels para argumentos de navegación y restauración de estado ante muerte del proceso.
- **Diseño Material 3 Expressive Juvenil:** Emplea formas expresivas (`28.dp`–`32.dp`, píldoras, geometrías asimétricas), tipografía de alto contraste, animaciones con física de resortes (`spring(...)`), Edge-to-Edge (`WindowInsets`) y `@Preview` en todos los componentes visuales.
