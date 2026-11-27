# PLAN: Rediseño Visual TalaGo (Estilo Chronicle Stitch)

**SPEC de referencia:** `docs/features/redesign-stitch-chronicle/SPEC.md`
**Versión de la spec revisada:** Aprobada (2026-11-13)
**Estado:** Aprobado <!-- Borrador | En revisión | Aprobado -->

<!-- PARA LA PERSONA
Copia esta plantilla como PLAN.md junto a la SPEC.md aprobada.
Este documento define la solución técnica. Una vez revisado, el agente puede
derivar TASKS.md con tareas, dependencias y comprobaciones.
-->

<!-- PARA EL AGENTE
- Lee la SPEC.md aprobada, las instrucciones del proyecto y MOBILE_GUIDELINES.md.
  Si falta un documento necesario o la spec no está aprobada, indícalo antes de avanzar.
- Inspecciona el repositorio. Referencia rutas verificadas y distingue las nuevas propuestas.
- Propón una solución proporcional al alcance y coherente con el proyecto.
  Reutiliza lo existente y justifica nuevas dependencias o cambios de arquitectura.
- Distingue hechos, decisiones confirmadas y propuestas. Consulta las decisiones
  no resueltas; haz pocas preguntas por vez y actualiza el plan con las respuestas.
- Referencia los requisitos y criterios por su ID, sin copiar toda la spec.
- Si una decisión cambia el comportamiento o alcance, vuelve a la spec y solicita
  confirmación. No resuelvas una duda de producto mediante una suposición técnica.
- Conserva estos comentarios. No implementes durante la planificación.
- Solicita aprobación antes de marcar el plan como Aprobado. La autorización
  para implementar debe ser explícita; no se deduce del estado de los documentos.
-->

## Contexto técnico verificado

| Componente o archivo existente | Ruta verificada | Responsabilidad y uso previsto |
| --- | --- | --- |
| Paleta de colores M3 | `app/src/main/java/com/talaveracity/app/ui/theme/Color.kt` | Define actualmente la paleta editorial `Contemporary Exploration`. Se actualizará con los tokens Light/Dark de Stitch (RF-01). |
| Tema Compose M3 | `app/src/main/java/com/talaveracity/app/ui/theme/Theme.kt` | Configura `LightColorScheme`, `DarkColorScheme`, `dynamicColor = false` y barra de estado Edge-to-Edge. |
| Formas M3 | `app/src/main/java/com/talaveracity/app/ui/theme/Shapes.kt` | Define `TalaveraCityShapes`, `PillShape`, `HeroCardShape`, `FloatingBarShape` y `BentoTileShape`. |
| Tipografía M3 | `app/src/main/java/com/talaveracity/app/ui/theme/Typography.kt` | Define la escala `Typography` actual sobre `FontFamily.SansSerif`. Se actualizará a `Bricolage Grotesque` + `Plus Jakarta Sans`. |
| Rutas Navigation 3 | `app/src/main/java/com/talaveracity/app/navigation/Routes.kt` | Rutas `@Serializable` `NavKey` (`Splash`, `Welcome`, `CulturalEvents`, `Exploration`, `SavedNews`, `EventDetail`). Se reutiliza sin cambios de firma. |
| Arquitectura del proyecto | `docs/ARCHITECTURE.md` | Confirma Clean Architecture + MVVM + UDF inmutable, límite de 400 líneas por archivo UI y uso de `ui/components/` + `ui/screens/` + `ui/viewmodel/`. |
| Catálogo de versiones | `gradle/libs.versions.toml` | Incluye `androidx-compose-ui-text-google-fonts`, Navigation 3 (`1.1.1`), Room (`2.7.0`), Hilt (`2.55`), Coil (`2.7.0`) y osmdroid (`6.1.20`). |

**Convenciones y patrón de referencia:** Arquitectura Google MAD con Clean Architecture (`presentation -> domain <- data`), UDF inmutable (`StateFlow<UiState>` recolectado con `collectAsStateWithLifecycle()`), separación `*Screen` (con `hiltViewModel()`) + `*Content` (stateless con `@Preview`), archivos UI `< 400` líneas y Navigation 3 Type-Safe.

## Solución propuesta

Se propone una renovación puramente visual y de flujo de interacción en la capa de presentación (`ui/theme/`, `ui/components/`, `ui/screens/` y `ui/viewmodel/` donde sea necesario para filtros/reset), manteniendo intactos los contratos de dominio y la persistencia Offline-First en Room:

1. **Sistema de Diseño Dual Stitch (`ui/theme/`):**
   - `Color.kt`: Sustituir la paleta actual por los tokens exactos de Stitch:
     - **Light:** `background`/`surface` `#EFFFD9`, `surfaceContainerLow` `#E9F9D3`, `surfaceContainer` `#E4F4CE`, `surfaceContainerHigh` `#DEEEC8`, `surfaceContainerLowest` `#FFFFFF`, `primary` `#3D6700`, `primaryContainer` `#4E8200`, `secondary` `#395CA7`, `tertiary` `#815200`, `onSurface` `#131F08`, `outlineVariant` `#C2C9B3`.
     - **Dark:** `background`/`surface`/`surfaceContainerLowest` `#0A0A14`, `surfaceContainerLow` `#131326`, `surfaceContainer` `#181830`, `surfaceContainerHigh` `#1F1F3A`, `surfaceContainerHighest` `#242444`, `outlineVariant` `#2B2B52`, `primary` `#FFD700`, `onPrimary` `#0F0F28`, `secondary` `#4FC3F7`, `tertiary` `#FFD299`, `onSurface` `#F5F5F7`.
   - `Typography.kt`: Configurar `Bricolage Grotesque` para `display*`/`headline*` y `Plus Jakarta Sans` para `title*`/`body*`/`label*` mediante `androidx.compose.ui.text.googlefonts` (con fallback `FontFamily.SansSerif` si no hay red en el primer arranque).
   - `Shapes.kt`: Ajustar radios a `16.dp` (`medium`), `32.dp` (`large` / tarjetas principales) y píldora `9999.dp` (`PillShape`).

2. **Shell y Cabecera Común (`ui/components/`):**
   - Extraer o actualizar una cabecera reutilizable estilo Stitch (`TalaGoTopBar`, `64.dp`, superficie translúcida con `HorizontalDivider` o borde inferior de `1.dp` en `outlineVariant`), logo clickable en Inicio para resetear filtros a `Todos`, subtítulo de sección (`Hoy`, `Comarcas`, `Guardados`), chip `Offline` y botón de búsqueda.
   - Mantener la barra inferior de 3 pestañas (`Hoy`, `Comarcas`, `Guardados`) sin botón flotante de cámara ni bóveda cifrada.

3. **Adaptación de Pantallas (`ui/screens/`):**
   - **Inicio (`CulturalEventsScreen`):** Buscador redondeado, fila de chips (`Todos`, `Talavera`, `Comarca`, `Deportes`, `Agenda`, `Gastronomía`), carrusel horizontal destacado (`HorizontalPager` o `LazyRow` con `rememberSnapFlingBehavior`) con tarjetas de ancho ~84% para mostrar asomo de la siguiente, y tarjetas compactas (`80.dp` de miniatura cuadrada) para la lista diaria.
   - **Comarcas / Mapa (`ExplorationScreen` + `ExplorationComponents`):** Mapa `osmdroid` ocupando la parte superior abierta con buscador y chips flotantes; pines fotográficos con imagen única por expedición; un único `BottomSheetScaffold` / panel inferior deslizable compacto (`rounded-t-xl`, tirador superior, miniatura cuadrada `2/5` + resumen `3/5` + botón píldora CTA + acceso a mapas externos).
   - **Guardados (`SavedNewsScreen`):** Control segmentado píldora (`SingleChoiceSegmentedButtonRow`), carrusel horizontal de colecciones rápidas (`Sierra de San Vicente`, `La Jara`, `Campana de Oropesa`) y tarjetas/grid de favoritos offline.
   - **Detalle (`EventDetailScreen`):** Hero fotográfico con degradado inferior, barra superior con volver/favorito/compartir, chips de contexto, cuerpo editorial, reproductor de audio-cápsula en píldora, tarjeta de topografía/puntos próximos y botón `Abrir en Mapas Externos`.

## Módulos y componentes afectados

**Tabla de módulos:** No aplica (proyecto de módulo único `:app`).

| Componente o ruta | Acción | Cambio y responsabilidad | Requisito relacionado |
| --- | --- | --- | --- |
| `app/src/main/java/com/talaveracity/app/ui/theme/Color.kt` | Modificar | Tokens exactos Light/Dark de Stitch Chronicle | RF-01 |
| `app/src/main/java/com/talaveracity/app/ui/theme/Theme.kt` | Modificar | Mapeo de `LightColorScheme` y `DarkColorScheme` + barras de sistema | RF-01 |
| `app/src/main/java/com/talaveracity/app/ui/theme/Typography.kt` | Modificar | Familias `Bricolage Grotesque` y `Plus Jakarta Sans` con pesos y tamaños Stitch | RF-01 |
| `app/src/main/java/com/talaveracity/app/ui/theme/Shapes.kt` | Modificar | Radios `16.dp`, `32.dp` y píldora | RF-01 |
| `app/src/main/java/com/talaveracity/app/ui/components/TalaGoTopBar.kt` | Crear (propuesto) | Cabecera unificada de `64.dp` con divisor inferior, logo clickable, estado offline y búsqueda | RF-02 |
| `app/src/main/java/com/talaveracity/app/ui/screens/CulturalEventsScreen.kt` (y subcomponentes) | Modificar | Nuevo layout Stitch: buscador, chips con `Deportes`, carrusel snap y tarjetas compactas | RF-02, RF-03 |
| `app/src/main/java/com/talaveracity/app/ui/screens/ExplorationScreen.kt` y `ExplorationComponents.kt` | Modificar | Mapa abierto arriba + `BottomSheet` compacto abajo + fotos únicas por expedición | RF-04 |
| `app/src/main/java/com/talaveracity/app/ui/screens/SavedNewsScreen.kt` | Modificar | Control segmentado píldora, colecciones por comarca y cards de favoritos | RF-05 |
| `app/src/main/java/com/talaveracity/app/ui/screens/EventDetailScreen.kt` | Modificar | Hero con degradado, chips de contexto, reproductor píldora de audio-cápsula y mapa/POIs cercanos | RF-06 |

*(Nota: Los nombres exactos de subcomponentes extraídos para mantener cada archivo `< 400` líneas se verificarán y ajustarán al inspeccionar el cuerpo completo de cada `*Screen.kt` durante la implementación).*

## Datos y contratos

- **Modelos y contratos de entrada y salida:** Se reutilizan los modelos de dominio y entidades Room existentes. En el filtro de categorías de Inicio se asegura el valor/etiqueta `Deportes` en el enum/estado de filtro correspondiente.
- **Identificadores, relaciones y restricciones:** Cada expedición/POI en Comarcas conserva su identificador único y su URL/recurso de imagen único y no duplicado.
- **Origen de los datos mostrados y transformaciones:** Fuentes RSS existentes (`La Voz del Tajo`, `LOVE Talavera`, `Cover Talavera`) y catálogo local de comarcas/POIs sin cambios de backend.
- **Persistencia, consultas y actualizaciones:** Room sigue siendo la SSOT para caché y favoritos offline.
- **Convivencia entre datos locales y remotos:** Sin cambios en la estrategia Offline-First existente.
- **Compatibilidad y migraciones de datos existentes:** No requiere migración de esquema de base de datos.

## Estado, operaciones y errores

- **Gestión del estado de interfaz y navegación:** Cada pantalla mantiene su `@HiltViewModel` y `StateFlow<UiState>` inmutable con `val`. La acción `ResetFilters` (al pulsar el logo de TalaGo en `Hoy`) limpia la búsqueda y vuelve el filtro seleccionado a `Todos`.
- **Conservación y restauración del estado:** Los filtros activos, texto de búsqueda, selección de pestaña en el control segmentado y punto seleccionado en el mapa se conservan en el `ViewModel` / `SavedStateHandle` ante rotación o cambio de tema Claro/Oscuro.
- **Ejecución, concurrencia y cancelación de operaciones:** Sin nuevas corrutinas largas; las animaciones `spring` y `BottomSheetState` operan en el ciclo de Compose. El reproductor de audio-cápsula libera o pausa su recurso de audio de forma segura al salir o pasar a segundo plano.
- **Errores, reintentos y prevención de duplicados:** Se mantienen los estados vacío, carga y error con reintento en `Hoy`, `Comarcas` y `Guardados` respetando el nuevo esquema de colores.
- **Otras consideraciones mobile aplicables y su solución:** Edge-to-Edge con `WindowInsets` y `innerPadding` de `Scaffold`; contraste WCAG en modo claro y oscuro; áreas táctiles mínimas de `48.dp`; archivos divididos por debajo de `400` líneas.

## Dependencias y configuración

- Se reutiliza `androidx-compose-ui-text-google-fonts` ya presente en `gradle/libs.versions.toml` (verificando si ya está declarada en `app/build.gradle.kts` al iniciar la Etapa 4; en caso contrario se añade al bloque `dependencies`).
- No se añaden librerías externas nuevas ni se requieren permisos adicionales.

## Estrategia de validación

| Criterio | Método y test existente o propuesto | Entorno y datos necesarios | Evidencia prevista |
| --- | --- | --- | --- |
| CA-01 | Previews `@Preview` Light/Dark + inspección visual en móvil físico | Dispositivo físico con cambio entre tema Claro y Oscuro | Capturas en Claro y Oscuro verificando contraste y tipografía |
| CA-02 | Test unitario en ViewModel de Inicio (acción reset al pulsar logo) + prueba manual en dispositivo | Estado inicial con filtro `Deportes` y texto en buscador | Test en verde (`testDebugUnitTest`) + captura tras pulsar logo |
| CA-03 | Prueba visual y funcional en dispositivo físico | Feed de noticias con categorías y deportes | Captura mostrando chip `Deportes`, carrusel snap y lista compacta |
| CA-04 | Inspección de catálogo de imágenes de comarcas + prueba en dispositivo físico | Mapa `osmdroid` con las 3 comarcas y sus expediciones | Capturas del mapa abierto, panel inferior compacto y fotos únicas |
| CA-05 | Prueba funcional en `SavedNewsScreen` en dispositivo físico | Al menos 1 noticia guardada y colecciones de comarcas | Captura alternando ambos segmentos del control píldora |
| CA-06 | Prueba funcional en `EventDetailScreen` en dispositivo físico | Artículo/POI con imagen, ubicación y audio-cápsula | Captura de pantalla de detalle + reproducción/pausa y enlace externo |

**Comprobaciones de regresión:** Ejecución completa de `:app:compileDebugKotlin`, `:app:testDebugUnitTest`, `:app:lintDebug` y `:app:assembleDebug` sin errores ni regresiones en navegación o favoritos offline.

**Comandos verificados para compilar y ejecutar tests:**
- `.\gradlew.bat :app:compileDebugKotlin`
- `.\gradlew.bat :app:testDebugUnitTest`
- `.\gradlew.bat :app:lintDebug`
- `.\gradlew.bat :app:assembleDebug`

**Pruebas en dispositivo, emulador o simulador:** Verificación prioritaria en el **móvil físico** conectado vía `adb` (`android layout` / `android screen` para validar posiciones reales), comprobando ambos temas (Claro y Oscuro) y gestos de desplazamiento del `BottomSheet` y carrusel.

**Limitaciones del entorno:** En la sesión actual `run_command` está bloqueado por caché del hook antiguo de `sdd-android-pro` (ya desactivado en `hooks.json` con `"enabled": false`). Antes de iniciar la Etapa 4 (implementación), será necesario abrir una nueva conversación o recargar el IDE para ejecutar Gradle y desplegar en el móvil físico.

## Orden de implementación

1. **Tema y Tipografía (`RF-01`):** Actualizar `Color.kt`, `Typography.kt`, `Shapes.kt` y `Theme.kt` + verificar `compileDebugKotlin`.
2. **Cabecera y Navegación (`RF-02`):** Crear `TalaGoTopBar` con divisor visual y acción de reset en el logo + integrar en pantallas principales.
3. **Pantalla Inicial `Hoy` (`RF-03`):** Rediseñar `CulturalEventsScreen`, añadir filtro `Deportes`, carrusel snap y tarjetas compactas.
4. **Pantalla `Comarcas / Mapa` (`RF-04`):** Reemplazar franja invasiva por `BottomSheet` compacto estilo Stitch y asegurar fotos reales únicas por expedición.
5. **Pantallas `Guardados` y `Detalle` (`RF-05`, `RF-06`):** Aplicar control segmentado/colecciones en `SavedNewsScreen` y hero + reproductor píldora + puntos próximos en `EventDetailScreen`.
6. **Puerta de Calidad y Móvil Físico:** Ejecutar suite Gradle completa, tests unitarios y validar visualmente en el móvil físico.

## Riesgos y decisiones pendientes

- **Riesgos y medidas acordadas:**
  - *Límite de 400 líneas por archivo UI:* Dividir cada pantalla en `*Screen`, `*Content` y subcomponentes en `ui/components/` o archivos específicos por sección.
  - *Descarga de fuentes Google Fonts sin conexión inicial:* Configurar fallback seguro a `FontFamily.SansSerif` en `Typography.kt` para no bloquear nunca el renderizado offline.
- **Decisiones pendientes:** Ninguna.
