# SPEC: Motor de Noticias Diarias y Hub Informativo de Talavera de la Reina y su Comarca

**Estado:** Aprobada

## Qué construimos y para quién

Para el usuario que quiere estar al día cada mañana de todo lo que ocurre en **Talavera de la Reina y su Comarca** (*Sierra de San Vicente, La Jara, Campana de Oropesa y pueblos de las Tierras de Talavera*), un motor de agregación diaria de noticias y agenda en tiempo real acompañado de un **Hub Informativo Material 3 Expressive** que permita:
1. Recibir automáticamente las noticias del día de los principales medios locales y comarcales (**La Voz del Tajo — Talavera y Comarcas**, **LOVE Talavera** y **Cover Talavera**).
2. Filtrar con un toque por ámbito (*🔥 Todo*, *🏙️ Talavera Ciudad*, *🌄 Comarca*, *🎭 Agenda y Cultura*, *🍻 Gastro y Ocio*, *⚽ Deportes*, *🔖 Guardados*) o buscar cualquier pueblo o tema en el buscador instantáneo.
3. Visualizar un **Bento Grid de Resumen Diario** (Noticia Principal de Portada, Última Hora en la Comarca, Próximos Planes/Agenda y Guardados).
4. Leer el resumen limpio con su fotografía real, conocer qué medio publica cada noticia y abrir el artículo completo en el navegador o compartirlo.

## Situación actual

1. **URLs de RSS rotas en el código actual:** `CulturalRepositoryImpl.kt` apunta únicamente a `talavera.es/agenda/feed/` (que no devuelve eventos), cayendo silenciosamente en 4 eventos mock estáticos sin avisar al usuario.
2. **Parser RSS limitado (`TalaveraRssParser.kt`):**
   - No extrae imágenes de `<media:content url="...">` (usado por *La Voz del Tajo*) ni de etiquetas `<img src="...">` dentro de `<content:encoded>` o `<description>` (usadas por *LOVE Talavera* y *Cover Talavera*).
   - No lee las etiquetas `<category>` ni `<link>`, por lo que se pierde el enlace al artículo original y la categoría de la noticia.
   - No decodifica entidades HTML (`&#8230;`, `&nbsp;`, `&quot;`) y muestra fechas crudas en inglés (`"Fri, 16 Oct 2026 09:58:07 +0000"`).
3. **Monolito de UI (667 líneas):** `CulturalEventsScreen.kt` supera el límite de 400 líneas, no tiene buscador ni filtros de Ciudad/Comarca, y tiene botones sin acción (`"Leer noticia"` con `onClick = {}`).

## Dentro del alcance

- **RF-01: Agregador Multi-Fuente RSS de Talavera y Comarca:** Sincronizar y combinar diariamente las noticias de:
  - *La Voz del Tajo (Local Talavera)*: `https://www.lavozdeltajo.com/rss/seccion/53/`
  - *La Voz del Tajo (Comarcas)*: `https://www.lavozdeltajo.com/rss/seccion/12/`
  - *La Voz del Tajo (Última Hora)*: `https://www.lavozdeltajo.com/rss/ultimasNoticias/`
  - *LOVE Talavera Diario*: `https://www.lovetalavera.com/feed/`
  - *Cover Talavera*: `https://www.covertalavera.com/feed/`
- **RF-02: Parser RSS Enriquecido (`TalaveraRssParser`):** Extraer imagen real (`media:content`, `enclosure` o primer `<img src>`), enlace original de la noticia (`sourceUrl`), nombre del medio (`sourceName`), categorías XML, texto limpio con entidades HTML decodificadas y fecha formateada en español legible (ej. *"Hoy, 10:15"* o *"16 oct 2026"*), ordenando las noticias de más reciente a más antigua.
- **RF-03: Clasificación Automática Ciudad vs. Comarca y Temáticas:** Clasificar cada noticia según su feed de origen, etiquetas `<category>` y menciones a municipios de la comarca (*Cazalegas, Pepino, Mejorada, Segurilla, Oropesa, Calera y Chozas, Velada, Cebolla, Castillo de Bayuela, El Real de San Vicente, Belvís de la Jara, Los Navalmorales...*) en los filtros: *🔥 Todo*, *🏙️ Talavera*, *🌄 Comarca*, *🎭 Agenda y Cultura*, *🍻 Gastro y Ocio*, *🔖 Guardados*.
- **RF-04: Hub Informativo Modular (< 400 líneas) con Bento Diario y Buscador:** Dividir `CulturalEventsScreen.kt` en componentes M3 Expressive con barra de búsqueda instantánea, botón de refresco diario con indicador de última actualización, Bento de Resumen Diario y tarjetas editoriales con botón `"Leer noticia"` 100% funcional.
- **RF-05: Caché Offline-First Diaria en Room:** Guardar las noticias descargadas en `cached_events` para que la app abra instantáneamente incluso sin cobertura y se actualice con las noticias del día en cuanto haya red o el usuario pulse refrescar.

## Fuera de alcance

- Muros de pago o inicio de sesión en portales externos.

## Flujo de usuario

1. El usuario abre la app por la mañana: ve inmediatamente las noticias de hoy de Talavera y su comarca con la hora de última actualización.
2. En el **Bento Resumen del Día**, ve de un vistazo el titular principal de Talavera, el titular destacado de la Comarca y el contador de noticias de Agenda/Ocio.
3. Si quiere ver solo qué pasa en los pueblos de alrededor, toca el chip **🌄 Comarca** o escribe el nombre de un pueblo (ej. *"Cazalegas"* o *"Oropesa"*) en el buscador.
4. Al tocar cualquier noticia (o su botón *"Leer noticia"*), abre la vista de lectura donde puede leer el resumen ampliado, guardarla en **🔖 Guardados**, compartirla por WhatsApp o pulsar **"Leer noticia completa en [Medio]"** para abrir el artículo original.

## Datos y reglas de negocio

- Deduplicación por título normalizado o `id`/`link` para evitar mostrar dos veces la misma noticia si aparece en dos canales del mismo medio.
- Ordenación cronológica descendente por timestamp de publicación (`pubDate`).

## Comportamiento mobile y casos alternativos

| Situación | Comportamiento esperado |
| --- | --- |
| Carga o acción en curso | Si ya hay noticias en caché local, se muestran al instante mientras se actualiza en segundo plano con un indicador sutil de sincronización. |
| Sin datos (filtro sin resultados) | Tarjeta M3 Expressive indicando que no hay noticias para ese filtro/búsqueda hoy, con botón para restablecer filtros. |
| Entrada inválida | La búsqueda ignora mayúsculas y tildes (`"cazalegas"` encuentra `"Cazalegas"`, `"jose"` encuentra `"José"`). |
| Error o espera excesiva | Si una de las 5 fuentes RSS falla o tarda más de 8 segundos, las demás fuentes se muestran con normalidad sin fallar toda la carga (`supervisorScope` / `runCatching` por fuente). |
| Sin conexión o conexión interrumpida | Muestra las noticias guardadas en la caché local (`cached_events`) de Room e indica la última vez que se actualizó. |
| Cancelar o volver atrás | Si hay búsqueda o filtro activo, permite volver al listado general. |
| Pasar a segundo plano y regresar | Conserva el filtro activo, la búsqueda y la posición de lectura. |
| Recrear la pantalla (rotación / tema) | `EventsViewModel` mantiene las noticias en memoria sin repetir las peticiones HTTP. |
| Reabrir después de terminarse el proceso | Carga inmediata desde Room y refresco automático de las noticias del día. |
| Permisos | No requiere ningún permiso para leer y actualizar noticias. |
| Accesibilidad y Material 3 Expressive | Etiquetas claras de medio y categoría, contraste alto y tipografía escalable. |

**Puntos de la guía no aplicables y motivo:** Cámara o Bluetooth (No aplica).

## Restricciones del pedido

- Ningún archivo `.kt` de UI supera las **400 líneas**.
- Uso de flujos reactivos y `collectAsStateWithLifecycle()`.

## Criterios de aceptación

- **CA-01 — RF-01, RF-02:** Dado un XML de RSS con `<media:content>`, `<content:encoded>` con `<img>`, entidades HTML y `<pubDate>`, cuando `TalaveraRssParser` lo procesa, entonces devuelve objetos con imagen extraída, texto sin etiquetas ni entidades HTML, enlace original y fecha formateada en español.
- **CA-02 — RF-01, RF-05:** Dado el repositorio de noticias, cuando una fuente RSS falla pero las otras responden, entonces devuelve con éxito las noticias combinadas y ordenadas de las fuentes operativas y las guarda en Room.
- **CA-03 — RF-03:** Dada la lista de noticias diarias, cuando el usuario selecciona el filtro **🌄 Comarca** o escribe en el buscador, entonces se muestran únicamente las noticias pertenecientes a la comarca o que coinciden con el texto buscado.
- **CA-04 — RF-04:** Dada una tarjeta de noticia en pantalla, cuando el usuario pulsa sobre la tarjeta o sobre el botón `"Leer noticia"`, entonces navega a la pantalla de detalle de esa noticia.

## Cómo se comprueba el comportamiento

| Criterio | Condiciones y pasos | Resultado esperado |
| --- | --- | --- |
| CA-01 | Test unitario `TalaveraRssParserTest` con XML real de La Voz del Tajo y Cover/LOVE Talavera | Extrae imagen, limpia HTML, extrae link y formatea fecha |
| CA-02 | Test unitario de repositorio / ViewModel con múltiples fuentes | Tolerancia a fallos individuales y deduplicación |
| CA-03 | Test unitario `EventsViewModelTest` probando filtros (`CIUDAD`, `COMARCA`, `GUARDADOS`) y búsqueda | Filtrado exacto e insensible a tildes |
| CA-04 | Inspección y compilación de `CulturalEventsScreen.kt` y `CulturalEventsComponents.kt` | Ambos < 400 líneas y todos los botones conectados |

## Decisiones pendientes

- Ninguna.
