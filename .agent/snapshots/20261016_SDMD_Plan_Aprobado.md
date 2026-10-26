# SNAPSHOT: 2026-10-16 — Estudio SDMD y Especificaciones Aprobadas

- **Objetivo Acordado con el Usuario:**
  - Transformar **TalaveraCity** en una aplicación informativa y de guía de uso personal diario sobre **Talavera de la Reina y su Comarca** (*Sierra de San Vicente, La Jara, Campana de Oropesa*), con diseño **Material 3 Expressive** juvenil e intuitivo.
  - **Exclusión aprobada:** Eliminar por completo el escáner y la colección de cerámica (`CameraX`, `ML Kit`, `Gemini Nano` y sus pantallas).
  - **Motor de noticias diarias:** Agregación RSS en vivo de *La Voz del Tajo (Talavera y Comarcas)*, *LOVE Talavera* y *Cover Talavera*.

- **Estado del Flujo SDMD:**
  - **Etapa 1 (`SPEC.md`):** ✅ Aprobada en las 4 fases (`docs/features/01..04/SPEC.md`).
  - **Etapa 2 (`PLAN.md`):** ✅ Aprobado en las 4 fases (`docs/features/01..04/PLAN.md`).
  - **Etapa 3 (`TASKS.md`):** ✅ Lista y trazada en las 4 fases (`docs/features/01..04/TASKS.md`).
  - **Etapa 4 (Implementación y Validación):** ⏳ Lista para iniciar mañana desde `01-estabilizacion-y-arquitectura-mad/TASKS.md`.

- **Siguiente Paso Inmediato al Retomar:**
  1. Ejecutar `docs/features/01-estabilizacion-y-arquitectura-mad/TASKS.md` (eliminar archivos de escáner/cerámica y resolver los 4 errores de compilación actuales).
  2. Ejecutar `docs/features/02-sistema-diseno-m3-expressive/TASKS.md` (tema Material 3 Expressive y barra flotante de 3 pestañas: *Hoy*, *Mapa y Comarca*, *Guardados*).
  3. Ejecutar `docs/features/03-hub-descubrimiento-juvenil/TASKS.md` (parser y agregador multi-fuente RSS de Talavera y Comarca + Bento Diario + filtros y buscador).
  4. Ejecutar `docs/features/04-rutas-escaner-y-pasaporte-ceramico/TASKS.md` (mapa de Talavera y Comarca con Audio-Guía TTS + lectura de noticia original y compartir).
