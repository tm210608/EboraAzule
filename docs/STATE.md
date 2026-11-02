# Estado del Proyecto: TalaveraCity (SDMD)

**Última actualización:** 2026-11-02  
**Fase actual:** Todas las Fases SDMD Completadas (Proyecto 100% Estabilizado y Desplegado en Emulador)  
**Estado global:** Fases 1, 2, 3 y 4 Completadas con éxito (Compilación Kotlin, Tests Unitarios, APK Debug e Instalación en AVD 100% en verde)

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
| **04** | [Rutas, Comarca y Audio-Guía TTS](features/04-rutas-escaner-y-pasaporte-ceramico/) | ✅ Aprobada | ✅ Aprobado | ✅ Listo | ✅ **COMPLETADA** |

---

## 3. Resumen de la Fase 04 (Rutas, Comarca, Audio-Guía TTS y Detalle) ✅

- [x] **TASK-01:** Incorporados en `PuntoInteres.kt` los destinos comarcales (*Embalse de Cazalegas, Castillo de Oropesa, Sierra de San Vicente - El Piélago, Vía Verde de la Jara, Lagartera*) y el enum `ZonaGuia` (*Talavera Ciudad, Comarca, Naturaleza*).
- [x] **TASK-02:** `ExplorationScreen.kt` (379 líneas) refactorizado para eliminar el bloqueo de GPS, permitiendo consultar el mapa siempre, filtrar puntos por zona y reproducir la locución con `TextToSpeech` real en español ("Susurros del Tajo").
- [x] **TASK-03:** `EventDetailScreen.kt` (351 líneas) enriquecido con metadatos de medio, botón para abrir el enlace original en el navegador y acción del sistema para compartir.
- **Evidencia Empírica de Validación:**
  - `.\gradlew.bat :app:compileDebugKotlin` ➔ **BUILD SUCCESSFUL**
  - `.\gradlew.bat :app:testDebugUnitTest` ➔ **BUILD SUCCESSFUL** (13 tests en verde)
  - `.\gradlew.bat :app:installDebug` ➔ **BUILD SUCCESSFUL** (instalado en emulador `Medium_Phone_API_36.1`)
  - Verificación visual en directo mediante capturas ADB.
