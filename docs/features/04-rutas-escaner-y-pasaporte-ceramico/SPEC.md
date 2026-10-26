# SPEC: Guía Interactiva y Mapa de Talavera y su Comarca + Lectura Completa de Noticias

**Estado:** Aprobada

## Qué construimos y para quién

Para el usuario personal de **TalaveraCity**, dos experiencias clave que completan el uso diario informativo y de ocio:
1. **Mapa y Guía de Talavera y su Comarca (`ExplorationScreen`):** Un explorador sin bloqueos de GPS que permite consultar puntos de interés, naturaleza, gastronomía y patrimonio tanto de **Talavera de la Reina** (*Puente Romano, Basílica del Prado, Murallas, Isla Grande / Río Tajo, Plaza del Pan*) como de las **Tierras de Talavera / Comarca** (*Embalse de Cazalegas, Castillo de Oropesa, Sierra de San Vicente / El Piélago, Vía Verde de la Jara, Lagartera*), con filtros por zona y **Audio-Guías en voz real (`TextToSpeech`)**.
2. **Lectura Completa de Noticias y Eventos (`EventDetailScreen`):** Una ficha editorial Material 3 Expressive que muestra la fuente de la noticia (*La Voz del Tajo*, *LOVE Talavera*, *Cover Talavera*), el ámbito (*Ciudad* vs *Comarca*), botón para **abrir la noticia completa en el medio original**, botón para **compartir la noticia** (WhatsApp/Telegram) y botón de **guardar en Favoritos**.

## Situación actual

1. **Mapa bloqueado por permiso GPS y centrado solo en 6 puntos del casco (`ExplorationScreen` y `PuntoInteres`):**
   - Si el usuario no concede `ACCESS_FINE_LOCATION`, la pantalla bloquea todo el mapa e impide consultar la guía.
   - `PuntoInteres` solo tiene 6 monumentos del centro de Talavera, sin ningún rincón ni escapada de la Comarca.
   - El reproductor de audio simula una barra con `delay(100)` sin emitir voz real.
2. **Pantalla de Detalle pensada solo para eventos presenciales (`EventDetailScreen`):**
   - No muestra qué medio publica la noticia ni incluye botón para abrir el enlace original (`sourceUrl`) en el navegador ni botón de compartir noticia.

## Dentro del alcance

- **RF-01: Guía de Puntos de Interés de Talavera y su Comarca:** Ampliar `PuntoInteres` con enclaves de la Comarca (*Embalse de Cazalegas*, *Castillo de Oropesa*, *Sierra de San Vicente - El Piélago*, *Vía Verde de la Jara*) y permitir filtrar en el mapa/carrusel entre *🔥 Todo*, *🏙️ Talavera Ciudad*, *🌄 Escapadas Comarca* y *🌿 Naturaleza y Tajo*.
- **RF-02: Mapa Accesible sin Bloqueo GPS y Audio-Guías con Voz Real (`TextToSpeech`):** Permitir explorar todos los puntos del mapa y carrusel aunque el usuario no active el GPS, e integrar `TextToSpeech` en español para escuchar la descripción hablada de cada lugar.
- **RF-03: Vista de Detalle de Noticia/Evento Enriquecida (`EventDetailScreen`):** Mostrar badge del medio de comunicación y ámbito, botón principal **"Leer artículo completo en [Medio]"** (abriendo `sourceUrl` en el navegador), acción de **Compartir noticia** (`Intent.ACTION_SEND`) y botón de **Guardar / Quitar de Guardados**.

## Fuera de alcance

- Cualquier referencia a escaneo de cerámica o colección de azulejos.

## Flujo de usuario

1. **Al leer una noticia:** El usuario pulsa una noticia de Talavera o de la Comarca en la portada, lee el resumen limpio en `EventDetailScreen`, la guarda si le interesa o pulsa **"Leer artículo completo"** para abrir la web del diario o **"Compartir"** para enviarla.
2. **Al explorar Ciudad y Comarca:** El usuario abre la pestaña **🗺️ Mapa**, selecciona el filtro *🌄 Escapadas Comarca*, toca *Embalse de Cazalegas* o *Vía Verde de la Jara*, escucha su Audio-Guía en español o abre la ruta en Google Maps.

## Datos y reglas de negocio

- Cada `PuntoInteres` incluye su zona (`ZonaGuia`: `TALAVERA_CIUDAD`, `COMARCA_NATURALEZA`, `COMARCA_PATRIMONIO`), municipio y texto de locución.
- En `EventDetailScreen`, si `sourceUrl` no está vacío, se habilita la apertura directa del enlace original.

## Comportamiento mobile y casos alternativos

| Situación | Comportamiento esperado |
| --- | --- |
| Carga o acción en curso | Transición fluida entre el listado y el detalle de la noticia. |
| Sin datos | Si un artículo no tiene URL externa, oculta el botón de abrir web externa y mantiene lectura local y compartir texto. |
| Entrada inválida | No aplica. |
| Error o espera excesiva | Si el navegador o Google Maps no están disponibles, captura la excepción de forma segura sin cerrar la app. |
| Sin conexión o conexión interrumpida | Las noticias guardadas, los POIs de Talavera y Comarca y el motor de voz `TextToSpeech` funcionan 100% offline. |
| Cancelar o volver atrás | Al salir de `ExplorationScreen`, `TextToSpeech` detiene inmediatamente la locución. |
| Pasar a segundo plano y regresar | Conserva la noticia abierta o el punto seleccionado en el mapa. |
| Recrear la pantalla (rotación / tema) | `EventDetailViewModel` y `ExplorationViewModel` mantienen su estado. |
| Reabrir después de terminarse el proceso | Recarga la noticia desde la caché de Room o favoritos. |
| Permisos | El permiso de ubicación en el mapa es opcional (soporta ubicación aproximada, exacta o sin permiso). |
| Accesibilidad y Material 3 Expressive | Botones de compartir, guardar y escuchar con alto contraste y `contentDescription`. |

**Puntos de la guía no aplicables y motivo:** Cámara e IA de visión (No aplica: eliminado por decisión del usuario).

## Restricciones del pedido

- Ningún archivo de UI supera las **400 líneas**.

## Criterios de aceptación

- **CA-01 — RF-01, RF-02:** Dado un usuario con o sin permiso de ubicación, cuando entra en *Mapa y Guía* y selecciona el filtro *🌄 Comarca*, entonces visualiza los puntos de interés de la comarca de Talavera y puede escuchar su Audio-Guía sin bloqueo de pantalla.
- **CA-02 — RF-03:** Dada una noticia abierta en `EventDetailScreen`, cuando el usuario visualiza la pantalla, entonces ve el nombre del medio, el botón para abrir la noticia original en el navegador y el botón para compartirla.

## Cómo se comprueba el comportamiento

| Criterio | Condiciones y pasos | Resultado esperado |
| --- | --- | --- |
| CA-01 | Test unitario `ExplorationViewModelTest` filtrando por `COMARCA` y activando audio | Devuelve los POIs comarcales y activa el estado de reproducción |
| CA-02 | Test unitario `EventDetailViewModelTest` y compilación de `EventDetailScreen` | Expone correctamente `sourceName`, `sourceUrl` y estado `isSaved` |

## Decisiones pendientes

- Ninguna.
