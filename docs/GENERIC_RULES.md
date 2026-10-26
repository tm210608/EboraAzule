# Reglas Generales para Agentes de Desarrollo (SDMD)

Reglas de trabajo reutilizables para planificar, revisar, implementar y validar cambios de software en **TalaveraCity**. Aplica estas reglas junto con [`AGENTS.md`](../AGENTS.md) y [`docs/MOBILE_GUIDELINES.md`](MOBILE_GUIDELINES.md). Las instrucciones explícitas de la persona tienen máxima prioridad.

## 1. Comprender antes de cambiar

- Lee el código relevante, las instrucciones del proyecto y los documentos de funcionalidad (`SPEC.md`, `PLAN.md`, `TASKS.md`) antes de proponer o implementar un cambio. Rastrea llamadores y dependencias cuando sea necesario.
- Distingue entre hechos verificados en el código, decisiones propuestas y dudas pendientes.
- Nunca inventes requisitos, archivos del repositorio, APIs, versiones de dependencias, resultados de ejecución ni capacidades que no hayas verificado.
- Usa el código y la documentación existentes para resolver detalles técnicos rutinarios. Haz preguntas concretas cuando falte información que afecte materialmente al comportamiento, los criterios de aceptación, el alcance o una decisión irreversible.
- Si falta una referencia requerida, infórmalo. No fabriques su contenido ni afirmes haberla leído.

## 2. Mantener el alcance claro

- Implementa el comportamiento solicitado y los cambios necesarios para soportarlo.
- Respeta el alcance acordado y los criterios de aceptación (`CA-XX`). No añadas funcionalidades especulativas, refactorizaciones no relacionadas ni actualizaciones de dependencias no justificadas.
- Cuando surja un nuevo requisito o contradicción, aclara la parte afectada y actualiza los documentos relevantes (`SPEC.md` / `PLAN.md`) antes de implementar ese comportamiento.
- Respeta la etapa solicitada por la persona: solo estudio/revisión, solo especificación/planificación o implementación.

## 3. Escribir código mantenible y moderno

- Sigue la arquitectura del repositorio (**Clean Architecture + MVVM + UDF + Material 3 Expressive**), las convenciones de nombres en español/inglés según la capa y los patrones establecidos.
- Prefiere la solución más sencilla y expresiva que cumpla los requisitos. Evita abstracciones especulativas y configuraciones innecesarias.
- Mantén responsabilidades claras y funciones enfocadas (ningún archivo Compose > 400 líneas).
- No ocultes errores con bloques `catch` vacíos, resultados de éxito fabricados ni fallbacks silenciosos que violen el comportamiento especificado.
- Comenta la intención, las restricciones y las decisiones no obvias; evita repetir lo que el código ya expresa por sí mismo.
