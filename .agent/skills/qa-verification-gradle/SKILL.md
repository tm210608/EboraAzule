---
name: qa-verification-gradle
description: >-
  Procedimientos de verificación empírica, ejecución de Gradle, pruebas unitarias con JUnit 5,
  MockK y Turbine, y validación de criterios de aceptación CA-XX en TalaveraCity.
  Úsala en la Etapa 4 del flujo SDMD antes de dar por completada cualquier tarea.
---

# Verificación QA y Validación Empírica — TalaveraCity

Ninguna tarea en `TASKS.md` puede marcarse como completada (`[x]`) sin evidencia empírica verificada.

## 1. Comandos Oficiales de Verificación (Windows / PowerShell)

Ejecuta siempre desde la raíz del repositorio (`c:\Users\Papa\AndroidStudioProjects\TalaveraCity`):

```powershell
# 1. Compilación rápida de Kotlin (verifica tipos, imports, KSP de Hilt y Room)
.\gradlew.bat :app:compileDebugKotlin

# 2. Ejecución de pruebas unitarias locales (JUnit 5 Platform)
.\gradlew.bat :app:testDebugUnitTest

# 3. Análisis estático y Lint
.\gradlew.bat :app:lintDebug
```

## 2. Estándares para Pruebas Unitarias (`app/src/test/java/com/talaveracity/app/`)

- **Paquete obligatorio:** `com.talaveracity.app.*` (nunca usar el paquete legado `com.example.eboraazule`).
- **Motor de pruebas:** `build.gradle.kts` configura `useJUnitPlatform()`, por lo que los tests deben usar anotaciones de **JUnit 5** (`org.junit.jupiter.api.Test`, `Assertions.assertEquals`, `BeforeEach`, `AfterEach`) o asegurar compatibilidad.
- **Coroutines & Flows:**
  - Usar `StandardTestDispatcher` o `UnconfinedTestDispatcher` con `Dispatchers.setMain(...)` y `Dispatchers.resetMain()`.
  - Usar **Turbine** (`app.cash.turbine.test`) para verificar emisiones de `StateFlow` en ViewModels.
  - Usar **MockK** (`io.mockk.mockk`, `coEvery`, `coVerify`) para simular repositorios y casos de uso.

## 3. Trazabilidad SDMD

Al reportar la validación de una funcionalidad:
1. Indica qué comando se ejecutó y su código de salida.
2. Relaciona cada test con el Criterio de Aceptación (`CA-XX`) de la `SPEC.md` correspondiente.
