# Estado del Proyecto: TalaveraCity (SDMD)

**Última actualización:** 2026-10-26  
**Fase actual:** Fase 2 — Sistema de Diseño Material 3 Expressive ("Neo-Cerámica Juvenil") y Shell de Navegación Flotante  
**Estado global:** Fase 1 Completada con éxito (Compilación Kotlin, Tests Unitarios y APK Debug 100% en verde)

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
| **02** | [Sistema de Diseño M3 Expressive](features/02-sistema-diseno-m3-expressive/) | ✅ Aprobada | ✅ Aprobado | ✅ Listo | ⏳ **Próxima en Ejecución** |
| **03** | [Hub Descubrimiento Juvenil (Bento & RSS)](features/03-hub-descubrimiento-juvenil/) | ✅ Aprobada | ✅ Aprobado | ✅ Listo | ⏸️ Pendiente Fase 2 |
| **04** | [Rutas, Comarca y Audio-Guía TTS](features/04-rutas-escaner-y-pasaporte-ceramico/) | ✅ Aprobada | ✅ Aprobado | ✅ Listo | ⏸️ Pendiente Fase 3 |

---

## 3. Resumen de la Fase 01 (Estabilización y Arquitectura MAD) ✅

- [x] **TASK-01:** Subsistema de escáner y colección de cerámica eliminado completamente (cero referencias residuales; `CameraX` y `ML Kit` retirados de `build.gradle.kts`).
- [x] **TASK-02:** Paleta en `Color.kt` restaurada (`AmarilloCeramica`, `VerdeCobre`, `Terracota`), colisión de `Typography` resuelta (eliminado `Type.kt` duplicado) y tipografía desacoplada de certificados gms.
- [x] **TASK-03:** Inyección de dependencias con Hilt `@EntryPoint` y `goAsync()` implementada en `EventWidgetProvider.kt`.
- [x] **TASK-04:** Manejo seguro de intents (`IntentUtils.kt`) con `runCatching` para enlaces web y Google Maps; validación de permiso `POST_NOTIFICATIONS` en `NotificationHelper.kt`.
- [x] **TASK-05:** Tests unitarios migrados al paquete `com.talaveracity.app` bajo JUnit 5 con `junit-platform-launcher` y MockK.
- **Evidencia Empírica de Validación:**
  - `.\gradlew.bat :app:compileDebugKotlin` ➔ **BUILD SUCCESSFUL**
  - `.\gradlew.bat :app:testDebugUnitTest` ➔ **BUILD SUCCESSFUL** (100% tests pasados)
  - `.\gradlew.bat :app:assembleDebug` ➔ **BUILD SUCCESSFUL** (APK generado)

---

## 4. Próximo Paso Inmediato

Iniciar la **Fase 02** siguiendo [`docs/features/02-sistema-diseno-m3-expressive/TASKS.md`](features/02-sistema-diseno-m3-expressive/TASKS.md):
1. **TASK-01:** Implementar tokens de diseño Material 3 Expressive ("Neo-Cerámica Juvenil": formas `28.dp`–`32.dp`, físicas `spring`, tokens de elevación y color).
2. **TASK-02:** Diseñar e implementar la `FloatingExpressiveNavBar` (barra flotante con efecto blur y 3 destinos: *Hoy*, *Mapa y Comarca*, *Guardados*).
3. **TASK-03:** Refactorizar el shell principal (`MainScaffoldScreen` y navegación adaptativa con Navigation 3).
