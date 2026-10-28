# Estado del Proyecto: TalaveraCity (SDMD)

**Última actualización:** 2026-10-28  
**Fase actual:** Fase 3 — Motor de Noticias Diarias (RSS Multi-fuente) y Hub Informativo con Bento Grid  
**Estado global:** Fases 1 y 2 Completadas con éxito (Compilación Kotlin, Tests Unitarios y APK Debug 100% en verde)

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
| **03** | [Hub Descubrimiento Juvenil (Bento & RSS)](features/03-hub-descubrimiento-juvenil/) | ✅ Aprobada | ✅ Aprobado | ✅ Listo | ⏳ **Próxima en Ejecución** |
| **04** | [Rutas, Comarca y Audio-Guía TTS](features/04-rutas-escaner-y-pasaporte-ceramico/) | ✅ Aprobada | ✅ Aprobado | ✅ Listo | ⏸️ Pendiente Fase 3 |

---

## 3. Resumen de la Fase 02 (Sistema de Diseño M3 Expressive y Barra Flotante) ✅

- [x] **TASK-01:** Paleta vibrante "Cobalto & Tajo" implementada en `Color.kt` con soporte de contenedores tonales `surfaceContainer*`. En `Theme.kt` se fijó `dynamicColor = false` por defecto para preservar la identidad local de Talavera.
- [x] **TASK-02:** Creado `Shapes.kt` con escala M3 Expressive (`8.dp` a `32.dp`) y formas neo-cerámicas (`PillShape`, `HeroCardShape`, `FloatingBarShape`, `AsymmetricCardShape`). Creado `ExpressiveMotion.kt` con físicas `spring` elásticas (`SnappySpring`, `BouncySpring`, etc.). Completada la escala de 15 estilos tipográficos editoriales en `Typography.kt`.
- [x] **TASK-03:** Implementada la barra flotante `FloatingExpressiveNavBar.kt` con 3 destinos exclusivos (**Hoy**, **Mapa**, **Guardados**). Eliminados los accesos y callbacks residuales de escaneo/colección. Creado `SavedNewsScreen.kt` y `SavedViewModel.kt` con estado reactivo inmutable. Integrado shell en `NavGraph.kt` preservando **Hoy** como raíz única de la pila de navegación.
- **Evidencia Empírica de Validación:**
  - `.\gradlew.bat :app:compileDebugKotlin` ➔ **BUILD SUCCESSFUL**
  - `.\gradlew.bat :app:testDebugUnitTest` ➔ **BUILD SUCCESSFUL** (100% tests pasados)
  - `.\gradlew.bat :app:assembleDebug` ➔ **BUILD SUCCESSFUL** (APK generado)

---

## 4. Próximo Paso Inmediato

Iniciar la **Fase 03** siguiendo [`docs/features/03-hub-descubrimiento-juvenil/TASKS.md`](features/03-hub-descubrimiento-juvenil/TASKS.md):
1. **TASK-01:** Motor de agregación RSS multi-fuente (*La Voz del Tajo Talavera y Comarcas*, *LOVE Talavera*, *Cover Talavera*) y parser enriquecido (`TalaveraRssParser.kt`).
2. **TASK-02:** Clasificación y filtrado por ámbito (*Talavera Ciudad*, *Comarca*, *Agenda/Cultura*, *Ocio*, *Guardados*) y buscador instantáneo.
3. **TASK-03:** Refactorización modular de la portada con Bento Grid diario y tarjetas editoriales interactivas (< 400 líneas).
