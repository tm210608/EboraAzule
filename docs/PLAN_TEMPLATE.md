# PLAN: [Nombre de la funcionalidad]

**SPEC de referencia:** [ruta a SPEC.md]  
**Versión de la spec revisada:** [fecha o versión]  
**Estado:** Borrador <!-- Borrador | En revisión | Aprobado -->

<!-- PARA LA PERSONA
Copia esta plantilla como PLAN.md junto a la SPEC.md aprobada.
Este documento define la solución técnica. Una vez revisado, el agente puede
derivar TASKS.md con tareas, dependencias y comprobaciones.
-->

<!-- PARA EL AGENTE
- Lee la SPEC.md, AGENTS.md, docs/GENERIC_RULES.md y docs/MOBILE_GUIDELINES.md.
- Inspecciona el repositorio. Referencia rutas verificadas en com.talaveracity.app y distingue las nuevas propuestas.
- Propón una solución proporcional al alcance, coherente con Clean Architecture + Google MAD + Material 3 Expressive.
- Referencia los requisitos y criterios por su ID (RF-XX, CA-XX).
- Solicita aprobación antes de marcar el plan como Aprobado.
-->

## Contexto técnico verificado

<!-- Qué existe hoy en el repositorio y cómo participa en la funcionalidad. -->

| Componente o archivo existente | Ruta verificada | Responsabilidad y uso previsto |
| --- | --- | --- |
| [PENDIENTE] | [PENDIENTE] | [PENDIENTE] |

**Convenciones y patrón de referencia:** Clean Architecture + MVVM + UDF inmutable (`val`), Dagger Hilt (`@HiltViewModel`), Navigation 3 Type-Safe (`@Serializable`), `collectAsStateWithLifecycle()`, Room Offline-First y diseño **Material 3 Expressive**.

## Solución propuesta

<!-- Explica el enfoque arquitectónico y de UI/UX Material 3 Expressive. Describe las responsabilidades y el recorrido de datos y eventos hasta la interfaz. -->

[PENDIENTE]

## Módulos y componentes afectados

| Componente o ruta (`com.talaveracity.app.*`) | Acción | Cambio y responsabilidad | Requisito relacionado |
| --- | --- | --- | --- |
| [PENDIENTE] | [Reutilizar / Modificar / Crear] | [PENDIENTE] | [RF-XX] |

## Datos y contratos

- **Modelos y contratos de entrada y salida (`UiState`, `UiAction`, Domain Models):** [PENDIENTE]
- **Identificadores, relaciones y restricciones:** [PENDIENTE]
- **Origen de los datos mostrados y transformaciones:** [PENDIENTE]
- **Persistencia, consultas y actualizaciones (Room / DataStore):** [PENDIENTE]
- **Convivencia entre datos locales y remotos (Offline-First):** [PENDIENTE]
- **Compatibilidad y migraciones de datos existentes:** [PENDIENTE]

## Estado, operaciones y errores

- **Gestión del estado de interfaz y navegación (UDF + Navigation 3):** [PENDIENTE]
- **Conservación y restauración del estado (`SavedStateHandle` / `rememberSaveable`):** [PENDIENTE]
- **Ejecución, concurrencia y cancelación de operaciones (`viewModelScope` / `Dispatchers.IO`):** [PENDIENTE]
- **Errores, reintentos y prevención de duplicados:** [PENDIENTE]
- **Consideraciones Material 3 Expressive y Mobile (`WindowInsets`, físicas `spring`, permisos):** [PENDIENTE]

## Dependencias y configuración

- [PENDIENTE]

## Estrategia de validación

| Criterio | Método y test existente o propuesto | Entorno y datos necesarios | Evidencia prevista |
| --- | --- | --- | --- |
| CA-01 | [PENDIENTE] | [PENDIENTE] | [PENDIENTE] |
| CA-02 | [PENDIENTE] | [PENDIENTE] | [PENDIENTE] |

**Comprobaciones de regresión:** [PENDIENTE]

**Comandos verificados para compilar y ejecutar tests:**
```powershell
.\gradlew.bat :app:compileDebugKotlin
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:lintDebug
```

## Orden de implementación

1. [Etapa, dependencia y comprobación]
2. [Etapa, dependencia y comprobación]
3. [Etapa, dependencia y comprobación]

## Riesgos y decisiones pendientes

- **Riesgos y medidas acordadas:** [PENDIENTE]
- **Decisiones pendientes:** [PENDIENTE]
