# SPEC: Mejoras Competitivas Material 3 Expressive — Modo Lectura, Mapa Sincronizado, Pulso Diario y Guardados Avanzados

**Estado:** Aprobada

## Qué construimos y para quién

A partir del estudio comparativo del mercado de aplicaciones (Google Play, App Store y Web Apps), incorporamos en **TalaveraCity** las funcionalidades diferenciales que superan los puntos débiles de los medios web locales y apps municipales de Talavera de la Reina y su comarca (*Sierra de San Vicente, La Jara y Campana de Oropesa*):

1. **Modo Lectura In-App "Zero-Bloat", Audio-Noticia TTS y Municipio Comarcal Exacto:** Lectura limpia con párrafos estructurados extraídos del contenido completo RSS, tiempo estimado de lectura, ajuste de tamaño tipográfico (`A- / A+`), lectura en voz alta de noticias en español y etiquetado automático del pueblo exacto de la comarca (*Cazalegas*, *Oropesa*, *Pepino*, *Cebolla*, *Mejorada*, *Velada*, *Calera y Chozas*, *Belvís de la Jara*, etc.).
2. **Experiencia de Portada con Pull-to-Refresh, Esqueletos Shimmer y Pulso Diario de Talavera:** Gesto natural de arrastrar para actualizar, carga con esqueletos animados Material 3 Expressive y barra rápida de servicios ciudadanos (*Farmacias de Guardia en Talavera*, *Ruta del Tajo* y *Agenda Cultural*).
3. **Guía Interactiva 2.0 con Mapa Sincronizado, Carrusel Inferior y Mini-Player Persistente:** Animación automática de la cámara del mapa al cambiar de comarca o seleccionar un rincón, carrusel inferior de tarjetas explorables estilo *Airbnb/Komoot*, nuevos puntos patrimoniales (*Ruta de los Murales Cerámicos*, *Puente Reina Sofía / Isla Grande*, *Teatros Palenque y Victoria*) y mini-reproductor flotante para seguir explorando el mapa sin cortar la audio-guía.
4. **Guardados con Deslizar para Borrar + Deshacer y Widget con Titulares Reales:** Gesto de deslizar con opción de deshacer borrado en *Guardados* y actualización del widget de pantalla de inicio con el titular real más reciente almacenado en el dispositivo.

## Situación actual

1. **Texto de noticias aplanado y sin controles de lectura:** Actualmente el lector elimina los saltos de párrafo y prioriza el resumen corto frente al contenido extendido del feed, sin ofrecer control de tamaño de letra, tiempo estimado de lectura ni lectura por voz de la noticia.
2. **Refresco solo por botón y carga con spinner simple:** La pantalla principal carece de gesto *Pull-to-Refresh* y de esqueletos *Shimmer*, y no incluye accesos rápidos a servicios diarios como las farmacias de guardia.
3. **Cámara de mapa estática al filtrar comarcas y audio acoplado al panel:** Cambiar de chip entre *Talavera*, *Sierra de San Vicente*, *La Jara* o *Campana de Oropesa* filtra los marcadores pero no mueve la cámara del mapa ni muestra un carrusel visual de lugares; además, cerrar la ficha detiene el audio.
4. **Guardados sin opción de deshacer y widget con texto fijo:** Eliminar un guardado es inmediato sin barra de deshacer, y el widget de Android muestra un texto estático.

## Dentro del alcance

- **RF-01: Modo Lectura In-App Enriquecido, Audio-Noticia y Detección de Municipio Comarcal:** Conservar los párrafos del artículo completo cuando el feed lo incluya, mostrar tiempo estimado de lectura (`⏱️ X min`), selector de tamaño de texto (`A- / A+`), botón para escuchar la noticia con voz en español, botón de recordatorio y etiqueta con el nombre del municipio exacto de la comarca.
- **RF-02: Portada con Pull-to-Refresh, Shimmer y Accesos de Pulso Diario:** Permitir actualizar arrastrando hacia abajo, mostrar esqueletos animados durante la carga inicial y ofrecer píldoras de utilidad diaria (*🏥 Farmacias de Guardia*, *🌊 Paseo del Tajo*, *🎭 Agenda de Hoy*).
- **RF-03: Mapa con Cámara Sincronizada, Carrusel de Tarjetas, Mini-Player de Audio y Nuevos POIs:** Animar el mapa al cambiar de zona o tarjeta del carrusel inferior, añadir los 3 nuevos puntos clave de Talavera (*Murales Cerámicos*, *Puente de Hierro*, *Teatros Palenque y Victoria*) y mantener un mini-reproductor flotante con progreso dinámico mientras suena la audio-guía.
- **RF-04: Gestión de Guardados con Deshacer y Widget de Última Hora:** Permitir deslizar para eliminar una noticia guardada con mensaje de confirmación y botón *"Deshacer"*, y mostrar en el widget de Android el último titular real guardado en caché local.

## Fuera de alcance

- Cualquier función de escaneo por cámara o coleccionismo de azulejos (excluido expresamente del proyecto).
- Creación de cuentas de usuario o servidores propios en la nube.

## Flujo de usuario

1. **Lectura diaria y servicios rápidos:** El usuario abre la pestaña **HOY**, arrastra hacia abajo para refrescar los 5 canales RSS, consulta de un vistazo las noticias con su pueblo comarcal exacto y tiempo de lectura, o toca *🏥 Farmacias de Guardia* para consultar las farmacias abiertas hoy en Talavera.
2. **Modo lectura y voz en detalle:** Al abrir una noticia, lee el texto estructurado en párrafos limpios, ajusta el tamaño de letra con `A+`, pulsa **"🔊 Escuchar noticia"** para oír el artículo o programa un recordatorio si es un evento.
3. **Exploración sincronizada del mapa:** En la pestaña **MAPA**, el usuario toca el filtro *🌄 Sierra de San Vicente*; la cámara vuela suavemente hacia la sierra y el carrusel inferior muestra sus rincones. Al pulsar *Escuchar Audio-Guía* y minimizar la ficha, un mini-reproductor flotante sigue narrando la historia mientras el usuario explora otros puntos del mapa.
4. **Gestión segura de guardados:** En **GUARDADOS**, si el usuario desliza una noticia por error, aparece un aviso inferior con el botón **"Deshacer"** que restaura la noticia al instante.

## Datos y reglas de negocio

- El tiempo estimado de lectura se calcula a razón de 200 palabras por minuto (mínimo 1 minuto).
- Si el título o cuerpo de una noticia contiene el nombre de un municipio de las Tierras de Talavera (*Cazalegas, Oropesa, Pepino, Cebolla, Mejorada, Segurilla, Sotillo de las Palomas, Marrupe, Hinojosa de San Vicente, El Real de San Vicente, Castillo de Bayuela, Navamorcuende, Belvís de la Jara, Alcaudete de la Jara, Los Navalmorales, La Pueblanueva, Calera y Chozas, Velada, Gamonal, Talavera la Nueva, Lagartera, Puente del Arzobispo*), su ubicación se etiqueta con dicho municipio y se clasifica automáticamente como noticia de Comarca.
- El texto del artículo conserva los saltos de párrafo dobles (`\n\n`) y filtra pies promocionales repetitivos.

## Comportamiento mobile y casos alternativos

| Situación | Comportamiento esperado |
| --- | --- |
| Carga o acción en curso | En carga inicial sin caché se muestran esqueletos animados (*Shimmer*); al refrescar con datos previos se muestra el indicador elástico superior de *Pull-to-Refresh*. |
| Sin datos (estado vacío) | Si un filtro no devuelve resultados o no hay guardados, se muestra una ilustración expresiva con acción para limpiar filtros o volver a portada. |
| Entrada inválida | Búsquedas con espacios vacíos o caracteres especiales se normalizan sin provocar errores. |
| Error o espera excesiva | Si falla la red al hacer *Pull-to-Refresh*, se mantiene visible la caché local y se informa de forma no intrusiva. |
| Sin conexión o conexión interrumpida | Lectura de noticias en caché, guardados, mapa de POIs y voz TTS funcionan 100% sin conexión. |
| Cancelar o volver atrás | Al salir del detalle de noticia o de la pantalla de mapa, cualquier locución de voz activa se detiene limpiamente. |
| Pasar a segundo plano y regresar | Se conserva el filtro activo, la búsqueda y el tamaño de fuente seleccionado. |
| Recrear la pantalla (rotación / tema) | El estado de UI se preserva en claro y oscuro sin perder la posición ni los datos cargados. |
| Reabrir después de terminarse el proceso | La app restaura la navegación y carga inmediatamente la base de datos local. |
| Permisos (Cámara / Ubicación / Notificaciones) | Ninguna pantalla bloquea su uso por permisos; el mapa opera sin requerir GPS. |
| Accesibilidad y Material 3 Expressive | Áreas táctiles mínimas de `48.dp`, selector de tamaño de fuente (`A- / A+`) y descripciones de contenido para lectores de pantalla. |

**Puntos de la guía no aplicables y motivo:** Cámara e IA en dispositivo (No aplica: excluido expresamente del alcance del proyecto).

## Restricciones del pedido

- Ningún archivo Composable puede superar las **400 líneas**.
- Estado UDF 100% inmutable (`val`) y arquitectura Clean Architecture + MVVM + Hilt.

## Criterios de aceptación

- **CA-01 — RF-01 (Modo Lectura y Municipio Comarcal):** Dado un feed RSS con `<content:encoded>` en párrafos y mención a un pueblo como *Cazalegas* u *Oropesa*, cuando se parsea y se abre en el detalle, entonces se conservan los saltos de párrafo, se etiqueta con el municipio exacto y el usuario puede ajustar el tamaño de fuente o escuchar la noticia con voz.
- **CA-02 — RF-02 (Pull-to-Refresh, Shimmer y Pulso Diario):** Dada la pantalla principal de actualidad, cuando el usuario arrastra hacia abajo o está cargando inicialmente, entonces se activa la recarga con indicador *Pull-to-Refresh* o esqueletos *Shimmer*, y dispone de accesos rápidos a servicios como *Farmacias de Guardia*.
- **CA-03 — RF-03 (Mapa Sincronizado, Carrusel y Mini-Player):** Dada la guía interactiva, cuando el usuario selecciona una zona comarcal o desliza el carrusel inferior, entonces la cámara del mapa se desplaza al lugar correspondiente y, si inicia una audio-guía y cierra el panel de detalle, el audio continúa en el mini-reproductor flotante.
- **CA-04 — RF-04 (Guardados con Deshacer y Widget Real):** Dada la pantalla de Guardados, cuando el usuario elimina una noticia y pulsa *"Deshacer"* en el aviso inferior, entonces la noticia vuelve a guardarse inmediatamente.

## Cómo se comprueba el comportamiento

| Criterio | Condiciones y pasos | Resultado esperado |
| --- | --- | --- |
| CA-01 | Tests unitarios en `TalaveraRssParserTest` validando párrafos y detección de municipios comarcales + verificación en `EventDetailScreen`. | Párrafos preservados (`\n\n`), ubicación `"Cazalegas"` / `"Oropesa"` detectada y controles de lectura operativos. |
| CA-02 | Tests unitarios en `EventsViewModelTest` (`isRefreshing` en `PullToRefresh`) + verificación visual en emulador. | Estado de refresco desacoplado de la lista cargada y barra de pulso diario funcional. |
| CA-03 | Tests unitarios en `ExplorationViewModelTest` validando los nuevos POIs, `minimizarFichaPoi()` con audio persistente y filtrado zonal. | 13 POIs totales, audio activo tras minimizar panel y carrusel sincronizado en UI. |
| CA-04 | Tests unitarios en `SavedViewModelTest` validando `restaurarEvento()` tras borrado + compilación de `EventWidgetProvider`. | Restauración exacta del ítem eliminado y widget leyendo de Room. |

## Decisiones pendientes

- Ninguna.
