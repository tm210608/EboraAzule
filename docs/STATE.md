# Estado del Proyecto: TalaveraCity (SDMD)

**Última actualización:** 2026-10-28  
**Fase actual:** Fase 4 — Rutas, Comarca y Audio-Guía Narrada  
**Estado global:** Fases 1, 2 y 3 Completadas con éxito (Compilación Kotlin, Tests Unitarios y APK Debug 100% en verde)

---

## 1. Visión y Alcance Consensuado

- **Nombre de la Aplicación:** TalaveraCity
- **Application ID / Package:** `com.talaveracity.app`
- **Propósito:** Aplicación nativa de Android moderna, juvenil e intuitiva de uso personal informativo y turístico sobre **Talavera de la Reina y su Comarca** (*Tierras de Talavera: Sierra de San Vicente, La Jara, Campana de Oropesa*), con actualización diaria de noticias locales y comarcales, agenda cultural y guía interactiva.
- **Fuentes de Información Diaria:** Agregación RSS/Atom multi-fuente (*La Voz del Tajo*, *LOVE Talavera*, *Cover Talavera*).
- **Diseño Visual:** Material 3 Expressive ("Neo-Cerámica Juvenil": bordes redondeados orgánicos `28.dp`–`32.dp`, físicas `spring`, tipografía expresiva, paleta Cobalto Eléctrico / Amarillo Alfarero / Terracota Coral / Verde Tajo, barra flotante de navegación y Bento Grids).
- **Exclusión Explícita:** El escáner de cerámica por cámara (`CameraX`, `ML Kit`, `Gemini Nano`) y el coleccionador de azulejos han sido **completamente eliminados del código y dependencias**.

---

## 2. Hoja de Ruta SDMD (4 Fases)

| Fase | Funcionalidad / Módulo | SPEC | PLAN | TASKS | Implementación / QA |
| :--- | :--- | :---: | :---: | :---: | :---: |
| **01** | [Estabilización y Arquitectura MAD](features/01-estabilizacion-y-arquitectura-mad/) | ✅ Aprobada | ✅ Aprobado | ✅ Listo | ✅ **COMPLETADA** |
| **02** | [Sistema de Diseño M3 Expressive](features/02-sistema-diseno-m3-expressive/) | ✅ Aprobada | ✅ Aprobado | ✅ Listo | ✅ **COMPLETADA** |
| **03** | [Hub Descubrimiento Juvenil (Bento & RSS)](features/03-hub-descubrimiento-juvenil/) | ✅ Aprobada | ✅ Aprobado | ✅ Listo | ✅ **COMPLETADA** |
| **04** | [Rutas, Comarca y Audio-Guía TTS](features/04-rutas-escaner-y-pasaporte-ceramico/) | ✅ Aprobada | ✅ Aprobado | ✅ Listo | ⏳ **Próxima en Ejecución** |

---

## 3. Resumen de la Fase 03 (Motor de Noticias Diarias y Hub Bento Grid) ✅

- [x] **TASK-01:** Modelo `CulturalEvent` enriquecido con `sourceName`, `sourceUrl`, `categoryTag`, `publishedTimestamp` y `NewsCategoryFilter` (*Todo*, *Talavera*, *Comarca*, *Agenda*, *Ocio*, *Guardados*). Entidades Room `cached_events` y `saved_events` migradas a versión 7.
- [x] **TASK-02:** `TalaveraRssParser` mejorado con sanitización XML, extracción de imágenes de `<media:content>` / `<enclosure>` / `<img>`, limpieza de trailers de WordPress y clasificación automática Ciudad vs. Comarca. `CulturalRepositoryImpl` actualizado con descarga concurrente de *La Voz del Tajo (Talavera + Comarcas)*, *LOVE Talavera* y *Cover Talavera*, deduplicación, ordenación cronológica y persistencia offline-first en Room.
- [x] **TASK-03:** `EventsViewModel` ampliado con filtrado reactivo por categorías, buscador insensible a tildes y mayúsculas (`normalizeForSearch()`), sincronización reactiva continua con guardados y recarga concurrente.
- [x] **TASK-04:** Portada `CulturalEventsScreen` refactorizada de 666 a 330 líneas, extrayendo `CulturalEventsComponents.kt` (313 líneas) con Bento Grid de Resumen Diario, barra de búsqueda tipo cápsula y chips con físicas spring, y `NewsEditorialCard.kt` (187 líneas) con botón funcional de apertura web original. Todos los componentes de UI cumplen holgadamente la regla de < 400 líneas.
- **Evidencia Empírica de Validación:**
  - `.\gradlew.bat :app:compileDebugKotlin` ➔ **BUILD SUCCESSFUL**
  - `.\gradlew.bat :app:testDebugUnitTest` ➔ **BUILD SUCCESSFUL** (100% tests pasados, incluyendo `TalaveraRssParserTest` y `EventsViewModelTest`)
  - `.\gradlew.bat :app:assembleDebug` ➔ **BUILD SUCCESSFUL** (APK generado)

---

## 4. Próximo Paso Inmediato

Iniciar la **Fase 04** siguiendo [`docs/features/04-rutas-escaner-y-pasaporte-ceramico/TASKS.md`](features/04-rutas-escaner-y-pasaporte-ceramico/TASKS.md):
1. **TASK-01:** Actualizar catálogo de rutas por Talavera y pueblos de la comarca (*Sierra de San Vicente, La Jara, Campana de Oropesa*).
2. **TASK-02:** Audio-guía narrada contextual ("Susurros del Tajo") para los puntos de interés patrimoniales.
3. **TASK-03:** Pulido de transiciones, verificación de accesibilidad y release APK final.
