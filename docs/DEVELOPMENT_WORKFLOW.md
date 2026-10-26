# Guía de Flujo de Trabajo y Estándares de Calidad (SDMD)

Este documento define las políticas de desarrollo guiado por especificaciones (**SDMD**), control de versiones, estándares de **Jetpack Compose + Material 3 Expressive**, base de datos **Room** y estrategia de pruebas en **TalaveraCity**.

---

## 1. Flujo SDMD de 4 Etapas

Ninguna característica nueva o refactorización mayor se implementa sin completar secuencialmente:
1. **`SPEC.md`**: Definición funcional de producto (`RF-XX`), tabla de comportamiento mobile y criterios de aceptación (`CA-XX`).
2. **`PLAN.md`**: Diseño técnico verificado sobre `com.talaveracity.app`, contratos de estado y matriz de validación.
3. **`TASKS.md`**: Lista de tareas atómicas y ordenadas (`TASK-XX`).
4. **Implementación y Validación Empírica**: Compilación y ejecución de tests reales antes de marcar `[x]`.

---

## 2. Estándares de Calidad en Jetpack Compose & Material 3 Expressive

- **State Hoisting**: Separa siempre el Composable de ruta (que inyecta `hiltViewModel()` y recolecta estado con `collectAsStateWithLifecycle()`) del Composable de presentación sin estado (que recibe `uiState` y lambdas `onAction`).
- **Límite de Tamaño**: Ningún archivo `.kt` de UI debe superar las **400 líneas**. Extrae tarjetas, cabeceras y diálogos en componentes dedicados.
- **Material 3 Expressive**:
  - Usa físicas de resortes (`spring(...)`) en lugar de animaciones lineales para interacciones táctiles.
  - Aplica formas expresivas (`28.dp` / `32.dp`, píldoras y recortes asimétricos inspirados en azulejos).
  - Soporta Edge-to-Edge (`WindowInsets`) y temas claro/oscuro.
- **Previews (`@Preview`)**: Todo componente visual extraído debe incluir al menos una función `@Preview` con datos representativos de Talavera de la Reina.

---

## 3. Estándares de Persistencia (Room & DataStore)

- **Consultas Reactivas**: `EventDao` devuelve `Flow<List<T>>` para mantener la UI actualizada automáticamente ante cualquier cambio local.
- **Operaciones Asíncronas (`suspend`)**: Inserciones, borrados y actualizaciones se declaran `suspend` y se ejecutan fuera del hilo principal (`Dispatchers.IO`).
- **Offline-First Real**: Al abrir la app sin conexión, el usuario debe poder ver los eventos en caché (`CachedEventEntity`), sus eventos guardados (`SavedEventEntity`), los puntos de interés de Talavera y su colección de cerámica (`CeramicPieceEntity`).

---

## 4. Estrategia de Pruebas (Testing)

1. **Pruebas Unitarias de Dominio y Casos de Uso (`src/test/java/com/talaveracity/app/domain/`)**:
   - JUnit 5 + MockK + `kotlinx-coroutines-test`.
2. **Pruebas Unitarias de ViewModels (`src/test/java/com/talaveracity/app/ui/viewmodel/`)**:
   - Uso de **Turbine** (`app.cash.turbine.test`) para validar las transiciones de `StateFlow<UiState>` según cada criterio `CA-XX`.
3. **Pruebas de Repositorio y Parser RSS (`src/test/java/com/talaveracity/app/data/`)**:
   - Validación de fallback offline y parseo seguro de feeds XML/RSS.
