# SPEC: Rediseño Visual TalaGo (Estilo Chronicle Stitch)

**Estado:** Aprobada <!-- Borrador | En revisión | Aprobada -->

<!-- PARA LA PERSONA
Copia esta plantilla como SPEC.md en una carpeta de la funcionalidad.
Pide al agente que la complete contigo usando MOBILE_GUIDELINES.md.
SPEC.md define qué debe cumplirse; PLAN.md desarrolla cómo implementarlo;
TASKS.md organiza los pasos de ejecución.
-->

<!-- PARA EL AGENTE
- Lee las instrucciones del proyecto y MOBILE_GUIDELINES.md. Inspecciona el
  repositorio para comprobar el comportamiento actual. Si falta la guía, pide su ubicación.
- Completa esta spec con la persona: investiga lo comprobable y consulta las
  decisiones pendientes. Haz pocas preguntas por vez y actualiza las respuestas.
- No inventes requisitos ni exclusiones. Distingue propuestas de decisiones
  confirmadas y marca como PENDIENTE lo que aún no esté resuelto.
- Aplica las consideraciones mobile relevantes sin ampliar el alcance automáticamente.
- No incluyas diseño de clases, tablas, componentes, archivos o algoritmos:
  esos detalles pertenecen a PLAN.md. Sí registra restricciones explícitas del pedido.
- Mantén el documento breve y proporcional a la funcionalidad. Conserva los comentarios.
- Un documento completo no está aprobado automáticamente. Solicita aprobación
  antes de marcarlo como Aprobada. No implementes durante esta etapa.
-->

## Qué construimos y para quién

Rediseño integral de la interfaz de usuario de **TalaGo** (información diaria, agenda y guía de Talavera de la Reina y sus comarcas) adoptando el lenguaje visual, la jerarquía y los flujos del diseño **Chronicle Travel Journal** creado en Google Stitch, en sus dos temas oficiales (**Modo Claro** verde oliva/crema y **Modo Oscuro** azul noche/oro).

El usuario final dispondrá de una experiencia móvil más limpia, legible y diferenciada visualmente: cabecera superior clara con retorno rápido al estado inicial, portada editorial con carrusel destacado y tarjetas compactas, mapa de comarcas despejado con panel inferior deslizable, sección de guardados segmentada y vista de detalle con reproductor de audio-cápsula y puntos próximos.

## Situación actual

Actualmente la aplicación cuenta con las pantallas principales funcionales (Inicio/Hoy, Mapa/Comarcas, Guardados y Detalle), pero presenta problemas visuales y de usabilidad reportados por el usuario:
- La cabecera superior no se distingue suficientemente del cuerpo de la pantalla.
- En la pantalla de mapa, la franja de tarjetas superpuesta ocupa demasiado espacio visual y algunas expediciones mostraban imágenes repetidas o poco integradas.
- Al navegar o filtrar en la pantalla inicial, falta un acceso directo e intuitivo (como pulsar el logotipo superior) para restablecer la vista inicial completa.
- Se necesita incorporar el filtro específico de **Deportes** en la pantalla inicial.

Deben conservarse las fuentes de noticias locales/comarcales (La Voz del Tajo, LOVE Talavera, Cover Talavera), la lectura offline de elementos guardados, las 3 comarcas (Sierra de San Vicente, La Jara, Campana de Oropesa), el mapa sin clave de pago y las audio-cápsulas informativas.

## Dentro del alcance

- **RF-01 (Sistema Visual Dual Stitch):** Adopción de la paleta exacta de Modo Claro (superficie `#EFFFD9`, tarjetas blancas `#FFFFFF`, primario verde oliva `#3D6700`, secundario cobalto `#395CA7`, terciario ámbar `#815200`) y Modo Oscuro (superficie azul noche `#0A0A14`, tarjetas `#131326`/`#181830`, bordes `#2B2B52`, primario oro `#FFD700`, secundario cielo `#4FC3F7`, terciario `#FFD299`), junto con la jerarquía tipográfica (`Bricolage Grotesque` en titulares y `Plus Jakarta Sans` en cuerpo/etiquetas) y radios redondeados amplios / píldoras.
- **RF-02 (Cabecera Superior Diferenciada y Retorno al Inicio):** Barra superior fija con efecto translúcido, separador/borde inferior nítido respecto al contenido, logotipo de TalaGo, título y subtítulo de sección, indicador de estado offline y acceso de búsqueda. Pulsar sobre el logotipo de TalaGo en la pantalla inicial restablece los filtros al estado de arranque (`Todos`, sin búsqueda activa).
- **RF-03 (Pantalla Inicial — Hoy):** Buscador superior redondeado, fila horizontal de chips de filtro (`Todos`, `Talavera`, `Comarca`, `Deportes`, `Agenda`, `Gastronomía`), carrusel horizontal destacado (*Lo más destacado de hoy*) con ajuste de parada (*snap*) y asomo parcial de la siguiente tarjeta, y listado vertical compacto de noticias/eventos con miniatura cuadrada, fuente, fecha y etiqueta.
- **RF-04 (Mapa y Comarcas Despejado):** Vista de mapa abierta en la parte superior con buscador y filtros flotantes (`Todos`, `Sierra de San Vicente`, `La Jara`, `Campana de Oropesa`, `Favoritos`), pines fotográficos únicos y reales por cada ruta o punto de interés, y un único panel inferior deslizable (*bottom sheet*) compacto que muestra la ficha del punto seleccionado (foto cuadrada, resumen, etiquetas y botón principal de acción + acceso a mapas externos).
- **RF-05 (Guardados y Colecciones):** Pantalla con control segmentado en píldora para alternar entre vistas (p. ej. `Guardados` / `Comarcas` o `Noticias` / `Rutas`), carrusel horizontal de colecciones rápidas por comarca y tarjetas/cuadrícula de contenidos guardados disponibles sin conexión.
- **RF-06 (Detalle de Noticia / Punto de Interés):** Cabecera con botones de volver, favorito y compartir; imagen principal de gran formato con degradado inferior; chips de contexto (ubicación, fecha, fuente/categoría); cuerpo de lectura; reproductor en píldora para audio-cápsula; tarjeta de mapa de alrededores con puntos próximos y botón para abrir en mapas externos.

## Fuera de alcance

- Captura de fotografías con cámara del dispositivo (botón flotante *Capturar* del diseño original de Stitch).
- Diario personal de viajes, edición o creación manual de recuerdos por el usuario y bóveda cifrada local.
- Escaneo de cerámica o reconocimiento visual por inteligencia artificial.
- Sistemas de cuentas de usuario, registro o sincronización en la nube.

## Flujo de usuario

1. El usuario abre **TalaGo** y visualiza la pantalla **Hoy** con el tema claro u oscuro según la configuración del sistema, la cabecera superior claramente separada del contenido, el buscador, los chips de filtro (incluyendo **Deportes**), el carrusel destacado y la lista compacta de actualidad.
2. Si el usuario aplica filtros o búsquedas en **Hoy** y desea volver rápidamente a la vista inicial completa, pulsa el logotipo de **TalaGo** en la cabecera superior y la pantalla se restablece al filtro `Todos`.
3. Al pulsar una tarjeta del carrusel o de la lista, accede a la pantalla de **Detalle**, donde lee la noticia/relato, consulta las etiquetas de contexto, puede marcarla como favorita, compartirla, reproducir la audio-cápsula en formato píldora o abrir la ubicación en mapas externos.
4. Al cambiar a la pestaña **Comarcas / Mapa** en la barra inferior, ve el mapa abierto con pines circulares con foto única para cada punto. Al pulsar un pin o seleccionar una expedición, el panel inferior deslizable muestra su ficha resumida sin invadir el mapa, permitiendo abrir el detalle completo o navegar en mapas externos.
5. Al cambiar a la pestaña **Guardados**, alterna mediante el control segmentado entre sus noticias guardadas offline y las colecciones rápidas por comarca.

## Datos y reglas de negocio

- Cada noticia muestra obligatoriamente: titular, fuente (`La Voz del Tajo`, `LOVE Talavera` o `Cover Talavera`), fecha, categoría/etiqueta y una imagen representativa (o placeholder coherente si no hay imagen disponible).
- El filtro **Deportes** en la pantalla inicial agrupa las noticias deportivas locales y comarcales.
- Cada ruta o punto de interés en el mapa debe tener una imagen real única y acorde a su temática/localización (sin repetir la misma fotografía entre expediciones distintas).
- El estado de favorito/guardado se conserva de forma persistente en el dispositivo para su consulta sin conexión.
- Los filtros de la barra inferior mantienen la navegación directa entre `Hoy`, `Comarcas` y `Guardados`.

## Comportamiento mobile y casos alternativos

| Situación | Comportamiento esperado |
| --- | --- |
| Carga o acción en curso | Se muestra un indicador de carga visual acorde al tema activo sin bloquear la navegación inferior ni la cabecera. |
| Sin datos | Si una búsqueda o filtro (p. ej. `Deportes` o `Guardados`) no tiene resultados, se muestra un estado vacío claro con opción para restablecer filtros. |
| Entrada inválida | Si el buscador recibe solo espacios o caracteres sin coincidencias, no produce errores y muestra el estado vacío correspondiente. |
| Error o espera excesiva | Si falla la carga de red de noticias, se muestran los datos en caché disponibles y un aviso breve con opción de reintentar. |
| Sin conexión o conexión interrumpida | El indicador de cabecera refleja el estado offline; las noticias guardadas, colecciones y textos en caché siguen siendo legibles. |
| Cancelar o volver atrás | Desde Detalle o con el panel del mapa expandido, volver atrás cierra el panel o regresa a la pestaña origen conservando la posición y filtros. |
| Pasar a segundo plano y regresar | Si una audio-cápsula estaba reproduciéndose o pausada, su estado se gestiona de forma segura al pausar/volver a la app sin bloqueos. |
| Recrear la pantalla | Rotar el dispositivo o cambiar el tema del sistema (Claro/Oscuro) preserva el filtro activo, la búsqueda, el punto seleccionado en el mapa y el elemento en detalle. |
| Reabrir después de terminarse el proceso | El usuario conserva sus elementos guardados/favoritos y vuelve a una pantalla inicial funcional. |
| Otros puntos aplicables de la guía | Respeta áreas seguras del sistema (Edge-to-Edge), contraste accesible en ambos temas (Claro y Oscuro) y áreas táctiles mínimas de `48dp` en botones y chips. |

**Puntos de la guía no aplicables y motivo:**
- *Permisos sensibles (cámara/escritura):* No aplica porque la captura de fotos y edición de diario quedan fuera de alcance.
- *Formularios de autenticación/envío:* No aplica porque es una app informativa sin registro ni creación de entradas.

## Restricciones del pedido

- Mantener fielmente la **Opción B**: Modo Claro verde oliva/crema (`#EFFFD9` / `#3D6700`) y Modo Oscuro azul noche/oro (`#0A0A14` / `#FFD700`) extraídos del proyecto Stitch *Chronicle Travel Journal*.
- Seguir arquitectura Google MAD, Jetpack Compose con Material 3 y flujo SDMD del proyecto.
- Verificar visualmente los cambios en dispositivo físico Android una vez implementados.

## Criterios de aceptación

- **CA-01 · RF-01:** Dado el ajuste de tema claro u oscuro en el dispositivo, cuando el usuario abre TalaGo, entonces todas las pantallas aplican exactamente los colores, tipografías y radios del tema correspondiente de Stitch sin elementos rotos ni falta de contraste.
- **CA-02 · RF-02:** Dado el usuario en la pantalla inicial con algún filtro o búsqueda activa, cuando observa la cabecera superior y pulsa sobre el logotipo de TalaGo, entonces la cabecera se distingue claramente del contenido mediante su divisor/borde y la pantalla inicial se restablece al estado de arranque (`Todos`).
- **CA-03 · RF-03:** Dado el usuario en la pantalla inicial (`Hoy`), cuando navega por los chips de filtro, entonces aparece el filtro `Deportes` junto al resto de categorías, el carrusel destacado permite desplazamiento horizontal con asomo de la siguiente tarjeta y la lista inferior muestra tarjetas compactas.
- **CA-04 · RF-04:** Dado el usuario en la pantalla de `Comarcas / Mapa`, cuando visualiza el mapa y selecciona un pin o expedición, entonces el mapa permanece despejado en la zona superior, cada expedición muestra una imagen única relacionada y el panel inferior deslizable presenta la ficha sin tapar el mapa completo.
- **CA-05 · RF-05:** Dado el usuario en `Guardados`, cuando pulsa el control segmentado superior, entonces alterna suavemente entre sus elementos guardados offline y las colecciones rápidas por comarca.
- **CA-06 · RF-06:** Dado el usuario en la pantalla de `Detalle`, cuando consulta un artículo o punto de interés, entonces visualiza la imagen hero, los chips de contexto, el texto completo, el reproductor de audio-cápsula en píldora (cuando aplique) y el acceso al mapa de alrededores / mapas externos.

## Cómo se comprueba el comportamiento

| Criterio | Condiciones y pasos | Resultado esperado |
| --- | --- | --- |
| CA-01 | Abrir la app y alternar tema del sistema entre Claro y Oscuro recorriendo las 4 pantallas. | Paleta verde oliva/crema en Claro y azul noche/oro en Oscuro aplicadas con contraste legible. |
| CA-02 | Seleccionar filtro `Deportes` o escribir en búsqueda y pulsar el logotipo superior de TalaGo. | La cabecera muestra separación visual nítida y los filtros vuelven a `Todos`. |
| CA-03 | Desplazar chips de categoría, deslizar el carrusel destacado y hacer scroll por la lista diaria. | Chip `Deportes` visible y funcional, carrusel con *snap* y tarjetas compactas alineadas. |
| CA-04 | Entrar en `Comarcas`, comprobar espacio libre del mapa, pulsar varios pines y revisar fotos. | Panel inferior compacto y deslizable; ninguna foto repetida entre expediciones distintas. |
| CA-05 | Entrar en `Guardados` y pulsar ambas opciones del control segmentado. | Cambio inmediato de contenido manteniendo tarjetas offline y colecciones por comarca. |
| CA-06 | Abrir un detalle con ubicación y audio-cápsula, pulsar play/pause, favorito y mapa externo. | Reproductor responde, favorito persiste y enlace externo abre la aplicación de mapas. |

## Decisiones pendientes

- Ninguna.
