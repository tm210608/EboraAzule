---
name: sdmd-workflow
description: >-
  Guía oficial del flujo Spec-Driven Mobile Development (SDMD) en 4 etapas (SPEC, PLAN, TASKS,
  Implementación/Validación) para TalaveraCity. Úsala siempre al planificar, especificar, diseñar
  o implementar cualquier funcionalidad o refactorización en la app.
---

# Spec-Driven Mobile Development (SDMD) — TalaveraCity

Toda nueva funcionalidad, pantalla o refactorización en **TalaveraCity** debe seguir el flujo **SDMD** de 4 etapas con puertas de aprobación (heredado de la metodología de referencia del proyecto *Fuerza*):

```text
docs/features/<nombre-feature>/
├── SPEC.md           # Basado en docs/SPEC_TEMPLATE.md (QUÉ: producto, UX y reglas de negocio)
├── PLAN.md           # Basado en docs/PLAN_TEMPLATE.md (CÓMO: diseño técnico y arquitectura)
└── TASKS.md          # Lista de tareas atómicas y verificables derivadas del PLAN aprobado
```

## Reglas de Lectura Obligatoria

Antes de iniciar cualquier etapa, lee y aplica:
1. [`AGENTS.md`](../../../AGENTS.md)
2. [`docs/GENERIC_RULES.md`](../../../docs/GENERIC_RULES.md)
3. [`docs/MOBILE_GUIDELINES.md`](../../../docs/MOBILE_GUIDELINES.md)

## Secuencia de las 4 Etapas

### Etapa 1 — Especificación (`SPEC.md`)
1. Copia la estructura de [`docs/SPEC_TEMPLATE.md`](../../../docs/SPEC_TEMPLATE.md).
2. Define **qué** construir y **para quién** en lenguaje de producto (turista joven, ciudadano de Talavera, visitante cultural).
3. Documenta requisitos funcionales con IDs estables (`RF-01`, `RF-02`...) y criterios de aceptación observables (`CA-01`, `CA-02`...) en formato **Dado / Cuando / Entonces**.
4. Completa la tabla de comportamiento mobile aplicando [`docs/MOBILE_GUIDELINES.md`](../../../docs/MOBILE_GUIDELINES.md) (conectividad offline/RSS, permisos de cámara/GPS, ciclo de vida, recreación de pantalla, accesibilidad).
5. **Restricción estricta:** No incluyas código, rutas de archivos, nombres de clases ni esquemas de tablas en `SPEC.md`.
6. Estado: `Borrador` -> `En revisión` -> `Aprobada` (requiere aprobación explícita del usuario antes de pasar a implementación).

### Etapa 2 — Plan Técnico (`PLAN.md`)
1. Copia la estructura de [`docs/PLAN_TEMPLATE.md`](../../../docs/PLAN_TEMPLATE.md).
2. Verifica las rutas reales del repositorio (`com.talaveracity.app.*`) y documenta el contexto técnico verificado.
3. Diseña la solución cumpliendo **Google MAD** (paquetes por feature o capa limpia, estado UDF inmutable con `val`, `collectAsStateWithLifecycle()`, Hilt `@HiltViewModel`, Navigation 3 `@Serializable`) y **Material 3 Expressive**.
4. Define la estrategia de validación empírica para cada `CA-XX` (tests unitarios JUnit 5 + MockK + Turbine, previews de Compose, compilación Gradle).
5. Estado: `Borrador` -> `En revisión` -> `Aprobado`.

### Etapa 3 — Desglose de Tareas (`TASKS.md`)
1. Deriva tareas pequeñas, ordenadas y verificables (`TASK-01`, `TASK-02`...) a partir del `PLAN.md`.
2. Vincula cada tarea con sus `RF-XX` y `CA-XX` correspondientes e indica el comando o evidencia de comprobación.

### Etapa 4 — Implementación y Validación
1. Implementa únicamente el alcance acordado.
2. Verifica cada tarea ejecutando los comandos reales (`./gradlew :app:compileDebugKotlin`, `./gradlew :app:testDebugUnitTest`, `./gradlew :app:lintDebug`) antes de marcar `[x]` en `TASKS.md`.
