# PLAN: Homogeneización del Diseño Editorial y Translúcido en Pantallas Secundarias

**SPEC de referencia:** [`SPEC.md`](SPEC.md)  
**Versión de la spec revisada:** 2026-11-12  
**Estado:** Aprobado <!-- Borrador | En revisión | Aprobado -->

## Contexto técnico verificado

| Componente o archivo existente | Ruta verificada | Responsabilidad y uso previsto |
| --- | --- | --- |
| `TalaGoAtmosphericBackground.kt` | `app/src/main/java/com/talaveracity/app/ui/components/TalaGoAtmosphericBackground.kt` | Fondo atmosférico fotográfico difuminado del Tajo con halos de luz y tokens de cristal esmerilado (`TalaGoGlassTokens`). |
| `TalaGoEmblem.kt` | `app/src/main/java/com/talaveracity/app/ui/components/TalaGoEmblem.kt` | Wordmarks editoriales y acentos cerámicos. Se reutiliza la variante monumental y de sección con punto alfarero. |
| `ExplorationScreen.kt` | `app/src/main/java/com/talaveracity/app/ui/screens/ExplorationScreen.kt` | Pantalla de rutas y comarcas (356 líneas). Se adapta a contenedor transparente con `TalaGoAtmosphericBackground`. |
| `ExplorationComponents.kt` | `app/src/main/java/com/talaveracity/app/ui/screens/ExplorationComponents.kt` | Componentes de comarcas (chips, cabecera y ficha POI). Se rediseñan con tokens de cristal esmerilado y bordes ámbar. |
| `SavedNewsScreen.kt` | `app/src/main/java/com/talaveracity/app/ui/screens/SavedNewsScreen.kt` | Pantalla de guardados (308 líneas). Se adapta a atmósfera translúcida con tarjetas en cristal y empty state evocador. |
| `EventDetailScreen.kt` | `app/src/main/java/com/talaveracity/app/ui/screens/EventDetailScreen.kt` | Pantalla de lectura detallada (375 líneas). Se actualiza a cabecera translúcida, caja de lectura de alto contraste y botonera flotante. |
| `FloatingExpressiveNavBar.kt` | `app/src/main/java/com/talaveracity/app/ui/components/FloatingExpressiveNavBar.kt` | Barra de navegación flotante en cristal esmerilado ya adaptada en Fase 08. |

**Convenciones y patrón de referencia:** Clean Architecture + MVVM + UDF inmutable (`val`), Dagger Hilt (`@HiltViewModel`), Navigation 3 Type-Safe (`@Serializable`), `collectAsStateWithLifecycle()`, Room Offline-First y diseño **Material 3 Expressive** ("Neo-Cerámica Juvenil").

## Solución propuesta

1. **Lienzo Atmosférico Unificado:**
   - Envolver `ExplorationContent`, `SavedNewsScreen` y `EventDetailContent` con `TalaGoAtmosphericBackground(modifier = Modifier.fillMaxSize())`, configurando `containerColor = Color.Transparent` en los respectivos `Scaffold`.
   - Las transiciones de navegación entre pestañas mantienen una atmósfera crepuscular ininterrumpida.

2. **Pantalla de Comarcas y Rutas (`ExplorationScreen` & `ExplorationComponents`):**
   - Rediseño de `ComarcasTopHeader` con cabecera serifa `Comarcas.` en marfil cálido (`#F7E7CE`) con punto dorado alfarero (`#D4A338`) y subtítulo espaciado `SIERRA DE SAN VICENTE • LA JARA • OROPESA`.
   - Chips de filtrado (`ZonaGuia`) sobre superficie translúcida (`TalaGoGlassTokens.GlassSurfaceDark`) con realce en dorado alfarero y borde fino de 1.dp para la zona activa.
   - Visor de OpenStreetMap enmarcado con esquinas redondeadas (`24.dp`), borde sutil y controles translúcidos.
   - Ficha emergente inferior de destino/POI (`PoiFloatingCard`) en cristal ahumado translúcido con fotografía panorámica, sellos de dificultad y duración, botón de audio-cápsula TTS y botón de apertura en mapa.

3. **Pantalla de Guardados (`SavedNewsScreen`):**
   - Cabecera serifa `Guardados.` con contador dinámico y subtítulo `BIBLIOTECA OFFLINE • SIN CONEXIÓN`.
   - Lista de crónicas guardadas mediante tarjetas en cristal esmerilado translúcido con miniatura, sello de fuente en ámbar, título serifa y botón de descarte con confirmación en `Snackbar`.
   - `SavedEmptyState` evocador con icono cerámico translúcido y botón en dorado alfarero `Explorar bitácora →`.

4. **Pantalla de Detalle de Noticia (`EventDetailScreen`):**
   - Cabecera superior translúcida con botón de retorno circular en cristal esmerilado y botón de compartir nativo.
   - Imagen de portada con degradado suave hacia el fondo atmosférico.
   - Superficie de lectura translúcida (`GlassSurfaceDark` con opacidad calibrada para máximo contraste) con tipografía serif para el titular, metadatos en ámbar y texto de la crónica en marfil cálido con espaciado optimizado.
   - Botonera flotante inferior con reproducción TTS (con indicador de lectura activa) y botón para guardar/desguardar en Room.
   - Extracción de subcomponentes auxiliares si es necesario para mantener `EventDetailScreen.kt` estrictamente por debajo de las 400 líneas.

## Módulos y componentes afectados

| Componente o ruta (`com.talaveracity.app.*`) | Acción | Cambio y responsabilidad | Requisito relacionado |
| --- | --- | --- | --- |
| `ui/screens/ExplorationScreen.kt` | Modificar | Integrar `TalaGoAtmosphericBackground`, `Scaffold` transparente y conservar estado UDF. | [RF-01, RF-02] |
| `ui/screens/ExplorationComponents.kt` | Modificar | Chips y cabecera en cristal translúcido, ficha emergente POI en cristal con audio TTS. | [RF-02] |
| `ui/screens/SavedNewsScreen.kt` | Modificar | Fondo atmosférico, cabecera serifa, tarjetas de guardados en cristal y empty state evocador. | [RF-01, RF-03] |
| `ui/screens/EventDetailScreen.kt` | Modificar | Fondo atmosférico, cabecera flotante, caja de lectura en cristal de alto contraste y controles TTS. | [RF-01, RF-04] |
| `ui/components/TalaGoAtmosphericBackground.kt` | Reutilizar | Reutilizar tokens de color y superficie de cristal esmerilado. | [RF-01, RF-02, RF-03, RF-04] |

## Datos y contratos

- **Modelos de UI:** `ExploracionUiState` y `EventDetailUiState` se mantienen inmutables con propiedades `val`.
- **Integración de Datos:**
  - `PuntoInteres` proporciona 18 rutas y destinos con metadatos de comarca, duración y audio TTS.
  - `CulturalEvent` proporciona noticias de *La Voz del Tajo*, *LOVE Talavera* y *Cover Talavera* persistidas en Room vía `EventDao`.
- **Compatibilidad:** Cero cambios destructivos en la base de datos o contratos de dominio.

## Estado, operaciones y errores

- **UDF & Concurrencia:** Los ViewModels (`ExplorationViewModel`, `SavedViewModel`, `EventDetailViewModel`) gestionan el estado reactivo con `StateFlow` y `viewModelScope`.
- **Ciclo de vida:** Observación de estado mediante `collectAsStateWithLifecycle()` en todos los Composables.
- **Límite de Monolitos:** Cada archivo Composable se mantiene estrictamente por debajo de las 400 líneas de código.

## Dependencias y configuración

- No se requieren nuevas dependencias en `build.gradle.kts`. Se utilizan Jetpack Compose Foundation, Material 3, Coil y Navigation 3.

## Estrategia de validación

| Criterio | Método y test existente o propuesto | Entorno y datos necesarios | Evidencia prevista |
| --- | --- | --- | --- |
| CA-01 | Comprobación visual en emulador/dispositivo de Comarcas, Guardados y Detalle | App ejecutándose en dispositivo físico / emulador | Fondo atmosférico visible uniformemente en las 3 pantallas |
| CA-02 | Navegación e interacción con comarcas, mapa y ficha POI | Puntos de interés cargados en `ExplorationViewModel` | Ficha translúcida con audio TTS funcional y chips con realce ámbar |
| CA-03 | Guardar noticia, ver lista en Guardados y eliminar con deshacer | Base de datos Room con noticias guardadas | Tarjetas translúcidas con opción de descarte y snackbar operativo |
| CA-04 | Abrir detalle de noticia, scroll y control TTS | Noticia con texto completo y TTS disponible | Lectura fluida, alto contraste y reproducción de audio funcional |
| CA-05 | Ejecución de tests unitarios y conteo de líneas | `.\gradlew.bat :app:testDebugUnitTest` | 100% tests en verde y todos los archivos UI < 400 líneas |

**Comandos verificados para compilar y ejecutar tests:**
```powershell
.\gradlew.bat :app:compileDebugKotlin
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:installDebug
```

## Orden de implementación

1. **Paso 1:** Homogeneizar `ExplorationScreen.kt` y `ExplorationComponents.kt` con fondo atmosférico, cabecera `Comarcas.` en cristal y ficha de POI flotante.
2. **Paso 2:** Homogeneizar `SavedNewsScreen.kt` con fondo atmosférico, cabecera serifa `Guardados.`, tarjetas translúcidas y empty state cerámico.
3. **Paso 3:** Homogeneizar `EventDetailScreen.kt` con fondo atmosférico, cabecera translúcida flotante, caja de lectura de alto contraste y barra TTS flotante.
4. **Paso 4:** Verificación empírica completa: conteo de líneas (< 400 líneas), tests unitarios (`testDebugUnitTest`), compilación Kotlin e instalación en móvil físico.

## Riesgos y decisiones pendientes

- **Riesgo:** Contraste de texto en la lectura de artículos largos sobre fondo translúcido.
  - **Mitigación:** Aplicar una superficie de cristal con opacidad mínima de 85% (`#121824` al 88%) en la caja de texto para garantizar un ratio de contraste > 7:1 (nivel AAA) con texto marfil cálido (`#F7E7CE`).
- **Decisiones pendientes:** Ninguna.
