# TASKS: Rediseño Visual Profesional y Rutas Comarcales (Fase 08)

**SPEC de referencia:** [`SPEC.md`](SPEC.md)  
**PLAN de referencia:** [`PLAN.md`](PLAN.md)

---

## Lista de Tareas Atómicas y Verificables

- [x] **T-01 (RF-01 / CA-01):** Actualizar `Color.kt` y `Shapes.kt` al sistema de diseño de Google Stitch **Contemporary Exploration** (`#00327D` Azul Cobalto Noble, `#ECE2C9` Arena Cerámica, `#F8F9FA` Lienzo Limpio, `#FFFFFF` Tarjetas Blancas con borde `#E1E3E4` y radios de esquina equilibrados `16.dp`–`20.dp`).
- [x] **T-02 (RF-02 / CA-03):** Actualizar `PuntoInteres.kt` y `CulturalEvent.kt`:
  - Estructurar `ZonaGuia` en `TODAS`, `SIERRA_SAN_VICENTE`, `LA_JARA`, `CAMPANA_OROPESA` y `TALAVERA_CIUDAD` (sin emojis en UI).
  - Ampliar `PuntoInteres` a 18 rutas y destinos reales de Talavera y sus 3 comarcas con imagen panorámica (`imageUrl`), duración (`duracionRuta`) y dificultad (`dificultad`).
- [x] **T-03 (RF-01 / CA-02):** Rediseñar `FloatingExpressiveNavBar.kt` y `NavGraph.kt`:
  - Transformar la cápsula flotante en una barra de navegación inferior integrada a ras de borde con fondo blanco/pizarra, borde fino superior de `1.dp` y 4 secciones con icono vectorial y texto siempre legible: **Hoy**, **Comarcas**, **Agenda** y **Guardados**.
- [x] **T-04 (RF-01 / CA-01):** Rediseñar `CulturalEventsScreen.kt`, `CulturalEventsComponents.kt`, `NewsEditorialCard.kt`, `DailyPulseAndShimmer.kt` y `SavedNewsScreen.kt`:
  - Cabecera compacta con emblema cerámico, `TalaGO`, píldora de clima discreta (`19°C` con icono vectorial de sol), lupa desplegable y botón de refresco.
  - Tarjeta editorial principal de portada dividida (imagen panorámica superior + panel blanco inferior con categoría en azul cobalto, titular oscuro en negrita, fecha y botón circular de flecha).
  - Eliminar las cajas vacías (`"0 Guardados"`) y todos los emojis decorativos (`🔥`, `🏙️`, `🌄`, `🎭`, `🏥`, `🌊`, `⏱️`, `📍`).
  - Tarjetas de noticias blancas con borde fino de `1.dp` y miniatura cuadrada a la izquierda.
- [x] **T-05 (RF-01 / RF-02 / CA-03):** Rediseñar `ExplorationScreen.kt` y `ExplorationComponents.kt`:
  - Cabecera limpia `"Rutas y Comarcas"` y chips de comarca en Azul Cobalto (`#00327D`) y Arena Cerámica (`#ECE2C9`) sin emojis.
  - Panel inferior y carrusel con fotografía panorámica del destino, etiqueta `"RUTA RECOMENDADA"`, duración, dificultad y botón `"Ver en Mapa y Ficha"` / `"Cómo llegar"`.
- [x] **T-06 (CA-01 / CA-02 / CA-03):** Actualizar y ampliar `ExplorationViewModelTest.kt` y `SavedViewModelTest.kt`, ejecutar `compileDebugKotlin`, `testDebugUnitTest` e instalar en el dispositivo móvil (`2412DPC0AG`).
