# PLAN: Rediseño Visual Profesional y Rutas Comarcales (Fase 08)

**SPEC de referencia:** [`docs/features/08-rediseno-editorial-y-rutas-comarca/SPEC.md`](SPEC.md)  
**Versión de la spec revisada:** 2026-11-11  
**Estado:** Aprobado <!-- Borrador | En revisión | Aprobado -->

---

## Contexto técnico verificado

| Componente o archivo existente | Ruta verificada | Responsabilidad y uso previsto |
| --- | --- | --- |
| Tema y Paleta de Colores | `app/src/main/java/com/talaveracity/app/ui/theme/Color.kt` | Define los tokens cromáticos Light/Dark. Se actualizará al sistema de diseño Stitch **Contemporary Exploration** (`#00327D` Cobalto Noble, `#ECE2C9` Arena Cerámica, `#F8F9FA` Lienzo Limpio). |
| Formas y Bordes | `app/src/main/java/com/talaveracity/app/ui/theme/Shapes.kt` | Define los radios de esquina. Se moderarán los contenedores estructurales (`16.dp`–`20.dp`) eliminando las geometrías deformadas de `32.dp`. |
| Barra de Navegación Inferior | `app/src/main/java/com/talaveracity/app/ui/components/FloatingExpressiveNavBar.kt` | Actualmente es una cápsula gruesa flotante de 3 pestañas. Se transformará en una barra inferior integrada a ras de borde con 4 secciones limpias (**Hoy**, **Comarcas**, **Agenda**, **Guardados**) e iconos vectoriales. |
| Grafo de Navegación | `app/src/main/java/com/talaveracity/app/navigation/NavGraph.kt` | Orquesta las rutas Type-Safe con Navigation 3 y conecta las 4 pestañas de `NavSection`. |
| Pantalla Principal ("Hoy") | `app/src/main/java/com/talaveracity/app/ui/screens/CulturalEventsScreen.kt` | Pantalla principal de actualidad. Se limpiará la cabecera (con píldora de clima discreta `19°C` + lupa desplegable), tarjeta editorial de portada dividida (imagen superior + bloque blanco inferior) y lista sin emojis. |
| Componentes de Portada | `app/src/main/java/com/talaveracity/app/ui/screens/CulturalEventsComponents.kt` | Contiene `BentoDailySummary`, `SearchBarExpressive` y `CategoryChipsRow`. Se rediseñarán con estética editorial de periódico/revista sin cajas vacías ni emojis. |
| Tarjeta de Noticia | `app/src/main/java/com/talaveracity/app/ui/components/NewsEditorialCard.kt` | Tarjeta individual de noticias y eventos. Se estilizará con fondo blanco puro (`surfaceContainerLowest`), borde fino de `1.dp` (`outlineVariant`) y cero emojis. |
| Pulso Diario y Modo Lectura | `app/src/main/java/com/talaveracity/app/ui/screens/DailyPulseAndShimmer.kt` | Accesos rápidos ciudadanos y barra de lectura. Se sustituirán los emojis (`🏥`, `🌊`, `🎭`, `📖`, `⏱️`) por iconos vectoriales limpios. |
| Modelo de Dominio Comarcal | `app/src/main/java/com/talaveracity/app/domain/model/PuntoInteres.kt` | Define `ZonaGuia` y `PuntoInteres`. Se ampliará con las 3 comarcas explícitas (**Sierra de San Vicente**, **La Jara**, **Campana de Oropesa**) más **Talavera Ciudad**, añadiendo imagen panorámica, duración y dificultad de ruta. |
| Pantalla de Rutas y Comarcas | `app/src/main/java/com/talaveracity/app/ui/screens/ExplorationScreen.kt` y `ExplorationComponents.kt` | Mapa OpenStreetMap y carrusel de destinos. Se actualizará el selector de comarcas sin emojis y las tarjetas inferiores con fotografía panorámica, duración, dificultad y botón **"Ver en Mapa" / "Cómo llegar"**. |

**Convenciones y patrón de referencia:** Clean Architecture + MVVM + UDF inmutable (`val`), Dagger Hilt (`@HiltViewModel`), Navigation 3 Type-Safe (`@Serializable`), `collectAsStateWithLifecycle()`, Room Offline-First y cero archivos Composable por encima de 400 líneas.

---

## Solución propuesta

### 1. Identidad Visual "Contemporary Exploration" (RF-01)
- **Paleta cromática Stitch:**
  - `PrimaryLight = Color(0xFF00327D)` (Azul Cobalto Noble).
  - `PrimaryContainerLight = Color(0xFFDAE2FF)` y `OnPrimaryContainerLight = Color(0xFF001946)`.
  - `SecondaryContainerLight = Color(0xFFECE2C9)` (Arena Cerámica Cálida) y `OnSecondaryContainerLight = Color(0xFF201B0C)`.
  - `BackgroundLight = Color(0xFFF8F9FA)` y `SurfaceContainerLowestLight = Color(0xFFFFFFFF)` para tarjetas limpias sobre fondo marfil/gris tenue.
- **Erradicación total de emojis en UI:**
  - En `NewsCategoryFilter`, `ZonaGuia`, `GreetingSlot`, `DailyPulseBar`, `NewsEditorialCard`, `SavedNewsScreen` y `ExplorationComponents`, se eliminan los emojis decorativos de las etiquetas mostradas en pantalla, empleando únicamente iconos vectoriales `Icons.Rounded.*` y tipografía jerárquica.
- **Rediseño de la Portada "Hoy":**
  - **Cabecera compacta:** Emblema cerámico + `TalaGO` a la izquierda; píldora discreta del clima (`19°C` con icono vectorial de sol) + icono de búsqueda + botón de refresco a la derecha.
  - **Tarjeta Principal Editorial (Hero):** Contenedor blanco de `20.dp` de radio con borde sutil de `1.dp`, fotografía panorámica en la mitad superior y panel blanco inferior con etiqueta en mayúsculas en azul cobalto (`LA VOZ DEL TAJO • PORTADA`), titular en negrita oscura de alto contraste, hora y botón circular de flecha.
  - **Eliminación de las cajas rosas/amarillas de relleno:** En lugar del mosaico que desperdiciaba espacio mostrando `"0 Guardados"`, se muestra directamente la tarjeta editorial de portada seguida de un acceso rápido compacto y limpio y el listado de noticias/eventos con miniatura cuadrada a la izquierda.
- **Barra de Navegación Inferior Integrada (`FloatingExpressiveNavBar`):**
  - Pasa de ser una cápsula flotante gruesa a una barra anclada en el borde inferior con fondo blanco/pizarra translúcido (`0.96f`), línea divisoria superior de `1.dp` (`outlineVariant`) y 4 pestañas claras con icono vectorial y etiqueta: **Hoy**, **Comarcas**, **Agenda** y **Guardados**.
  - Al pulsar **Agenda**, se navega a la vista principal activando automáticamente el filtro de agenda cultural (`NewsCategoryFilter.AGENDA`).

### 2. Ampliación de Rutas y Patrimonio por Comarcas (RF-02)
- **Nuevas demarcaciones en `ZonaGuia`:**
  - `TODAS` ("Todas")
  - `TALAVERA_CIUDAD` ("Talavera Ciudad")
  - `SIERRA_SAN_VICENTE` ("Sierra de San Vicente" — centro `40.1350, -4.7650`, zoom `11.2`)
  - `LA_JARA` ("La Jara" — centro `39.7950, -4.9300`, zoom `10.8`)
  - `CAMPANA_OROPESA` ("Campana de Oropesa" — centro `39.9190, -5.1740`, zoom `11.2`)
- **Enriquecimiento de `PuntoInteres` (18 destinos y rutas reales):**
  - Se añaden propiedades inmutables `duracionRuta: String`, `dificultad: String` y `imageUrl: String` (fotografías representativas de patrimonio y naturaleza).
  - **Sierra de San Vicente:** *El Piélago y Castañar de San Vicente*, *Senda de Viriato y Castillo de Bayuela*, *Castillo de San Vicente y Cueva de Venus*, *Embalse de Cazalegas*.
  - **La Jara:** *Vía Verde de la Jara (Viaducto de Azután y Rincón)*, *Puente del Arzobispo (Cerámica UNESCO)*, *Estrecho de las Hoces del Guadiana / Río Uso*, *Ciudad Vascos (Yacimiento Andalusí)*.
  - **Campana de Oropesa:** *Castillo Condal de Oropesa*, *Museo y Bordados de Lagartera*, *Dehesa y Encinares de Oropesa*.
  - **Talavera Ciudad:** *Puente Viejo (Romano)*, *Museo Ruiz de Luna*, *Basílica del Prado*, *Murallas y Torres Albarranas*, *Plaza del Pan y Colegial*, *Ruta de los Murales Cerámicos*, *Puente Reina Sofía e Isla Grande*, *Teatros Victoria y Palenque*.

---

## Módulos y componentes afectados

| Componente o ruta (`com.talaveracity.app.*`) | Acción | Cambio y responsabilidad | Requisito relacionado |
| --- | --- | --- | --- |
| `ui.theme.Color` y `ui.theme.Shapes` | Modificar | Aplicar paleta Stitch Contemporary Exploration (`#00327D`, `#ECE2C9`, `#F8F9FA`) y radios de esquina equilibrados (`16.dp`–`20.dp`). | RF-01 |
| `domain.model.CulturalEvent` | Modificar | Limpiar uso visual de emojis en filtros y mantener compatibilidad de serialización. | RF-01 |
| `domain.model.PuntoInteres` | Modificar | Estructurar `ZonaGuia` en Talavera + 3 comarcas (Sierra de San Vicente, La Jara, Campana de Oropesa) y ampliar catálogo a 18 rutas/POIs con duración, dificultad e imagen. | RF-02 |
| `ui.components.FloatingExpressiveNavBar` | Modificar | Rediseñar como barra inferior integrada a ras de borde con 4 pestañas (**Hoy**, **Comarcas**, **Agenda**, **Guardados**). | RF-01, CA-02 |
| `navigation.NavGraph` | Modificar | Conectar la pestaña **Agenda** y **Comarcas** dentro del flujo de navegación principal. | RF-01, RF-02 |
| `ui.screens.CulturalEventsScreen` y `CulturalEventsComponents` | Modificar | Cabecera editorial con píldora de clima `19°C` y lupa, tarjeta Hero dividida (foto arriba + panel blanco abajo), chips en Azul Cobalto y Arena sin emojis. | RF-01, CA-01 |
| `ui.components.NewsEditorialCard` | Modificar | Tarjeta blanca con borde fino de `1.dp`, miniatura cuadrada a la izquierda y metadatos sin emojis. | RF-01, CA-01 |
| `ui.screens.DailyPulseAndShimmer` | Modificar | Sustituir emojis por iconos vectoriales en accesos rápidos y barra de modo lectura. | RF-01, CA-01 |
| `ui.screens.ExplorationScreen` y `ExplorationComponents` | Modificar | Selector de comarcas sin emojis y tarjetas inferiores con fotografía panorámica, duración, dificultad y acción de mapa. | RF-01, RF-02, CA-03 |
| `test...ExplorationViewModelTest` | Modificar | Actualizar y ampliar tests unitarios para verificar el filtrado por las 3 comarcas reales y los 18 destinos. | CA-03 |

---

## Estrategia de validación

| Criterio | Método y test existente o propuesto | Entorno y datos necesarios | Evidencia prevista |
| --- | --- | --- | --- |
| **CA-01** (Aspecto Visual Profesional y Cero Emojis) | Compilación Kotlin, Android Lint y captura real en el dispositivo físico `2412DPC0AG`. | Dispositivo conectado por ADB. | Captura de pantalla de la portada "Hoy" mostrando la nueva estética editorial sin emojis. |
| **CA-02** (Barra de Navegación Integrada y Ergonómica) | Inspección visual y prueba de scroll hasta el final del listado en el dispositivo físico. | Dispositivo conectado por ADB. | Captura mostrando la barra inferior integrada con las 4 pestañas (**Hoy, Comarcas, Agenda, Guardados**) sin solapar titulares. |
| **CA-03** (Exploración de Rutas por Comarcas) | Ejecución de `ExplorationViewModelTest` con JUnit 5 y verificación en el mapa interactivo del teléfono. | JVM local + Dispositivo ADB. | 100% de tests en verde y captura de la pantalla "Rutas y Comarcas" filtrando por *Sierra de San Vicente*, *La Jara* y *Campana de Oropesa*. |

**Comandos verificados para compilar y ejecutar tests:**
```powershell
.\gradlew.bat :app:compileDebugKotlin
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:lintDebug
.\gradlew.bat :app:installDebug
```

---

## Orden de implementación

1. **Paso 1 — Tema y Sistema Visual Stitch (`Color.kt`, `Shapes.kt`):** Actualizar la paleta al Azul Cobalto Noble (`#00327D`), Arena Cerámica (`#ECE2C9`) y fondos limpios (`#F8F9FA` / `#FFFFFF`), ajustando formas.
2. **Paso 2 — Dominio de Comarcas (`PuntoInteres.kt`, `CulturalEvent.kt`):** Definir las zonas comarcales (*Sierra de San Vicente*, *La Jara*, *Campana de Oropesa*, *Talavera Ciudad*) y enriquecer los 18 puntos/rutas con duración, dificultad e imagen.
3. **Paso 3 — Barra Inferior Integrada y Navegación (`FloatingExpressiveNavBar.kt`, `NavGraph.kt`):** Transformar la barra inferior en barra integrada de 4 secciones (**Hoy**, **Comarcas**, **Agenda**, **Guardados**).
4. **Paso 4 — Rediseño Editorial de Portada "Hoy" y Guardados (`CulturalEventsScreen.kt`, `CulturalEventsComponents.kt`, `NewsEditorialCard.kt`, `DailyPulseAndShimmer.kt`, `SavedNewsScreen.kt`):** Implementar cabecera con clima y buscador, tarjeta Hero tipo periódico, tarjetas compactas con borde fino y cero emojis.
5. **Paso 5 — Rediseño de Rutas y Comarcas (`ExplorationScreen.kt`, `ExplorationComponents.kt`):** Implementar filtros por comarca y tarjetas con foto panorámica, duración, dificultad y botón de mapa.
6. **Paso 6 — Pruebas Unitarias, Lint e Instalación en el Móvil:** Actualizar `ExplorationViewModelTest`, ejecutar JUnit 5 + Lint, instalar en el móvil (`2412DPC0AG`) y capturar pantallas reales del resultado.
