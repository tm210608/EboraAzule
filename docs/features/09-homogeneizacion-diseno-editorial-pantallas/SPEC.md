# SPEC: Homogeneización del Diseño Editorial y Translúcido en Pantallas Secundarias

**Estado:** Aprobada <!-- Borrador | En revisión | Aprobada -->

## Qué construimos y para quién

Homogeneizamos la experiencia visual y editorial de la aplicación para que todas las pantallas secundarias y de contenido (**Comarcas y Rutas**, **Crónicas Guardadas** y **Detalle/Lectura de Crónica**) compartan la misma identidad estética inmersiva de la pantalla de inicio: atmósfera *Atardecer Cerámico* difuminada sobre el río Tajo, superficies de cristal esmerilado translúcido (*frosted glass*), tipografía editorial serifa de alto contraste y acentos en dorado alfarero.

Permite al usuario (vecino de Talavera o visitante de las comarcas) navegar de forma fluida y coherente entre la bitácora de actualidad, las rutas en el mapa, su biblioteca sin conexión y la lectura de artículos sin experimentar saltos bruscos a fondos planos o componentes genéricos.

## Situación actual

- La pantalla principal (**Hoy**) cuenta con el fondo atmosférico multicapa con fotografía del río Tajo difuminada, halos de luz cobalto/ámbar, cabecera editorial monumental serifa con punto alfarero y tarjetas en cristal translúcido.
- Sin embargo, las pantallas de **Comarcas/Mapa** (`ExplorationScreen`), **Guardados** (`SavedNewsScreen`) y **Detalle de Noticia** (`EventDetailScreen`) utilizan fondos planos opacos (`MaterialTheme.colorScheme.background`), cabeceras convencionales y divisores estándar, provocando una fractura visual y de tono editorial al cambiar de pestaña o abrir un artículo.
- La funcionalidad existente (filtrado de 18 rutas por comarcas, visor OpenStreetMap, reproducción de audio-guía TTS, persistencia de guardados offline y compartición nativa) funciona correctamente y debe preservarse íntegramente.

## Dentro del alcance

- **RF-01 — Atmósfera y Fondo Continuo:** Extender el lienzo atmosférico *Atardecer Cerámico* (fotografía difuminada, halos y filigrana de azulejería) como envolvente continua en las pantallas de Comarcas, Guardados y Detalle de Crónica.
- **RF-02 — Pantalla de Comarcas y Rutas Translúcida:**
  - Cabecera monumental editorial armonizada (`Comarcas.` con acento dorado alfarero y subtítulo espaciado).
  - Selector de comarcas (Todas, Sierra de San Vicente, La Jara, Campana de Oropesa, Talavera) con chips translúcidos y realce en ámbar alfarero para la zona activa.
  - Visor cartográfico enmarcado con bordes redondeados y acabado translúcido que conviva con la atmósfera.
  - Ficha emergente inferior de destino/POI en cristal esmerilado translúcido con fotografía panorámica, sellos de viaje, datos de ruta (duración, dificultad), botón de reproducción de audio-cápsula TTS y acceso a mapa externo.
- **RF-03 — Pantalla de Guardados en Cristal Esmerilado:**
  - Cabecera editorial serifa `Guardados.` con contador de elementos e indicador de lectura sin conexión.
  - Tarjetas de noticias guardadas en cristal esmerilado translúcido con miniatura, sello de fuente en ámbar, título serifa, botón de eliminación rápida y confirmación para deshacer.
  - Estado vacío (*Empty State*) poético con icono cerámico translúcido y botón de retorno a la bitácora principal.
- **RF-04 — Pantalla de Detalle y Lectura Inmersiva:**
  - Cabecera translúcida flotante con botón circular de retorno.
  - Portada con degradado suave sobre la imagen del artículo y tipografía editorial de gran escala para el titular.
  - Caja de lectura con superficie translúcida de alta legibilidad que permita vislumbrar el fondo atmosférico sin comprometer el contraste del texto.
  - Barra o botonera flotante de acciones rápidas (Guardar/Desguardar, Audio-Lectura TTS y Compartir).

## Fuera de alcance

- Escaneo de cerámica por cámara (`CameraX` / `ML Kit` / `Gemini Nano`) y coleccionador de azulejos (excluidos explícitamente del proyecto por decisión de producto).
- Nuevas fuentes externas de datos o modificación de los contratos de red RSS ya existentes.
- Cambios en el motor cartográfico subyacente (se mantiene OpenStreetMap sin API Key).

## Flujo de usuario

1. **Exploración de Comarcas:** El usuario pulsa la pestaña "Comarcas" en la barra de navegación flotante. La pantalla se abre sobre el fondo crepuscular del Tajo. El usuario filtra por "Sierra de San Vicente" usando los chips translúcidos, pulsa un punto en el mapa y la ficha de información emerge suavemente en cristal esmerilado con la foto y el botón de audio-guía.
2. **Consulta de Guardados:** El usuario selecciona la pestaña "Guardados". Visualiza sus noticias guardadas sobre el mismo fondo cerámico unificado, en tarjetas de cristal con bordes ámbar. Al deslizar o tocar eliminar, la tarjeta desaparece con opción de deshacer en snackbar. Si no hay elementos, se presenta un mensaje evocador y un botón para volver a la actualidad.
3. **Lectura Detallada:** Desde cualquier noticia en "Hoy" o "Guardados", el usuario pulsa en la crónica. La pantalla de lectura se desliza manteniendo la atmósfera visual, con una cabecera de cristal, tipografía editorial clara y controles flotantes para escuchar la noticia por TTS o guardarla para más tarde.

## Datos y reglas de negocio

- La selección de comarcas en el mapa actualiza la lista de puntos de interés filtrados y centra el visor en el área correspondiente.
- Las noticias guardadas se leen desde la base de datos local y permanecen accesibles sin conexión a internet en todo momento.
- La reproducción de audio TTS debe poder iniciarse, pausarse y detenerse tanto desde la ficha de comarca como desde el detalle de la noticia.
- El contraste de texto sobre superficies translúcidas debe cumplir estrictamente las directrices de legibilidad (texto principal en marfil cálido `#F7E7CE` o blanco sobre fondo oscuro con contraste > 4.5:1).

## Comportamiento mobile y casos alternativos

| Situación | Comportamiento esperado |
| --- | --- |
| Carga o acción en curso | Indicadores circulares y pulsos de carga con acento ámbar alfarero sobre superficie de cristal esmerilado. |
| Sin datos (estado vacío) | En Guardados, se muestra un estado evocador con icono cerámico translúcido y llamada a la acción ("Explorar crónicas"). |
| Entrada inválida | No aplica (no hay formularios de entrada de texto libre en estas vistas). |
| Error o espera excesiva | Mensaje claro sobre superficie translúcida con botón de reintento en caso de fallo al abrir enlaces o cargar mapa. |
| Sin conexión o conexión interrumpida | Las rutas, fichas de comarcas y noticias previamente guardadas continúan plenamente operativas y legibles. El mapa muestra las teselas en caché. |
| Cancelar o volver atrás | El botón flotante de retorno y el gesto de atrás del sistema regresan a la pantalla previa con animación fluida. |
| Pasar a segundo plano y regresar | Se conserva la comarca seleccionada, el punto de interés abierto en el mapa y la posición de scroll en la lectura. |
| Recrear la pantalla (rotación / tema) | Se mantiene el estado de selección, ficha activa y scroll mediante persistencia de estado. |
| Reabrir después de terminarse el proceso | Se restaura la pestaña activa y los filtros aplicados. |
| Permisos (Cámara / Ubicación) | Solo permiso de ubicación opcional para centrar el mapa; si se deniega, el mapa se posiciona en Talavera de la Reina por defecto. Cámara no aplica. |
| Accesibilidad y Material 3 Expressive | Contraste mínimo 4.5:1, áreas táctiles mínimas de 48.dp en todos los botones circulares y chips, y etiquetas descriptivas para lectores de pantalla. |

**Puntos de la guía no aplicables y motivo:** Cámara/ML Kit (eliminados del alcance del producto).

## Restricciones del pedido

- **Material 3 Expressive & Google MAD:** Clean Architecture, UDF inmutable (`StateFlow`), Dagger Hilt, Navigation 3 Type-Safe.
- **Regla de Monolitos:** Ningún archivo Composable puede superar las 400 líneas de código.
- **Identidad Visual:** Misma paleta que la Fase 08 (Cobalto `#00327D`, Ámbar Alfarero `#D4A338`, Terracota `#9E472A`, Marfil `#F7E7CE`) y tokens de cristal esmerilado compartidos.

## Criterios de aceptación

- **CA-01 — RF-01:** Dado que el usuario navega a la pantalla de Comarcas, Guardados o Detalle de Noticia, cuando la pantalla se renderiza, entonces se visualiza de fondo el lienzo atmosférico del Atardecer Cerámico en lugar de un color sólido plano.
- **CA-02 — RF-02:** Dado que el usuario está en la pantalla de Comarcas, cuando interactúa con los chips de filtrado o selecciona un punto de interés, entonces los componentes se presentan con superficies de cristal esmerilado, bordes ámbar sutiles y la ficha del POI se despliega con tipografía editorial y botón de audio TTS funcional.
- **CA-03 — RF-03:** Dado que el usuario accede a Guardados, cuando tiene crónicas guardadas, entonces se muestran en tarjetas de cristal esmerilado con título serifa y opción de descarte con confirmación; si la lista está vacía, se visualiza el estado evocador con botón de navegación.
- **CA-04 — RF-04:** Dado que el usuario abre una crónica para lectura detallada, cuando se desplaza por el texto, entonces la cabecera translúcida y la caja de lectura mantienen un contraste nítido y permiten reproducir el audio TTS o alternar el estado de guardado.
- **CA-05 — Restricciones Arquitectónicas:** Dado el código fuente implementado, cuando se analizan los archivos Composables y se ejecutan los tests unitarios, entonces ningún archivo supera las 400 líneas y el 100% de los tests unitarios se ejecutan exitosamente.

## Cómo se comprueba el comportamiento

| Criterio | Condiciones y pasos | Resultado esperado |
| --- | --- | --- |
| CA-01 | Abrir la app e ir a Comarcas, Guardados y Detalle de noticia | Fondo atmosférico con río Tajo difuminado visible en todas las vistas sin fondos planos opacos |
| CA-02 | En Comarcas, pulsar chips de zona y tocar un marcador o tarjeta | Chips con realce ámbar translúcido y ficha inferior emergente en cristal esmerilado con audio TTS |
| CA-03 | En Guardados con artículos y vacía | Tarjetas en cristal translúcido con acción de borrado o mensaje evocador según corresponda |
| CA-04 | Abrir cualquier noticia y probar lectura y acciones | Cabecera y cuerpo translúcidos con contraste accesible y botones flotantes de TTS y guardado operativos |
| CA-05 | Ejecutar `gradlew.bat :app:testDebugUnitTest` e inspeccionar líneas de código | 0 tests fallidos y todos los archivos UI menores a 400 líneas |

## Decisiones pendientes

- Ninguna. La dirección estética y el alcance funcional están alineados con la decisión confirmada del usuario (Fusión Opción 3 + Opción 2 Atardecer Cerámico).
