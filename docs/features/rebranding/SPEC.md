# SPEC: Rebranding integral y experiencia principal "¿Qué hago hoy?"

**Estado:** Borrador <!-- Borrador | En revisión | Aprobada -->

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

Rediseño integral de propósito, experiencia de uso, identidad verbal e identidad visual de la aplicación móvil informativa y de ocio de **Talavera de la Reina y su comarca** (*Sierra de San Vicente, La Jara y Campana de Oropesa*), dirigida a **jóvenes y adultos jóvenes de 18 a 35 años**.

La aplicación pasa de ser un lector de prensa local con un mapa patrimonial secundario a una **guía viva todo-en-uno cuya pantalla principal y función estrella responde al instante a "¿Qué hago hoy / este finde?"**, combinando planes urbanos, ocio, escapadas por la comarca, agenda cultural, actualidad diaria de medios locales y utilidades prácticas de apoyo, con una personalidad cercana, urbana, atrevida y con estética cerámica talaverana reinterpretada en clave moderna.

## Situación actual

- La aplicación actual muestra al abrir una portada centrada en titulares de prensa diaria procedentes de canales públicos locales (*La Voz del Tajo*, *LOVE Talavera* y *Cover Talavera*), mientras que la agenda aparece como un filtro secundario con contenido de ejemplo muy limitado.
- La identidad visual y de marca actual mezcla denominaciones distintas, transmite un tono editorial genérico y no conecta emocionalmente con un público joven de 18 a 35 años.
- La guía comarcal cuenta con 18 enclaves y rutas documentados entre Talavera ciudad y sus tres comarcas, con fotografías locales, puntos clave, consejos prácticos, audio-guías habladas y mapa abierto sin clave de pago, pero carece de una vista en lista, filtros orientados al tipo de plan y conexión directa con la pantalla principal.
- Los guardados sin conexión y el buzón ciudadano de sugerencias ya existen, pero están planteados alrededor de noticias y avisos generales en lugar de centrarse en planes y propuestas de ocio.

## Dentro del alcance

- **RF-01 · Pantalla principal estrella "¿Qué hago hoy?":** Al abrir la app tras la bienvenida inicial, la pantalla principal debe mostrar planes accionables para Talavera y su comarca organizados por relevancia temporal (`Hoy`, `Esta noche`, `Este finde`, `Cualquier día`) y destacar un "Planazo del día / del finde".
- **RF-02 · Filtros rápidos de plan y selector aleatorio ("Sorpréndeme"):** El usuario debe poder filtrar los planes en un toque por momento, categoría/vibra (`Gratis`, `Con colegas`, `Aire libre`, `Tapeo y gastro`, `Cultura y música`, `Escapada comarca`), zona y búsqueda de texto, así como solicitar una sugerencia aleatoria coherente con los filtros activos y pedir otra alternativa.
- **RF-03 · Catálogo de planes sin servidor propio:** Los planes mostrados deben nutrirse sin requerir servidor privado ni cuentas de usuario, combinando planes permanentes y estacionales de Talavera y la comarca, eventos de ocio detectados automáticamente desde las fuentes informativas locales y una cartelera semanal ligera actualizable remotamente con respaldo local sin conexión.
- **RF-04 · Ficha completa de plan y acciones rápidas:** Al abrir cualquier plan, el usuario debe ver título, imagen, descripción clara, franja o fecha recomendada, ubicación/municipio, coste orientativo, duración estimada, etiqueta de zona y acciones directas para guardar en favoritos, compartir por mensajería/redes, abrir ubicación en mapas externos o programar un recordatorio local.
- **RF-05 · Explorador de Talavera y las 3 comarcas (Mapa y Lista):** La sección de exploración territorial debe permitir alternar entre vista de mapa interactivo y vista de lista ordenada, filtrar por demarcación (`Talavera Ciudad`, `Sierra de San Vicente`, `La Jara`, `Campana de Oropesa`, `Todas`), duración y tipo de experiencia, y abrir fichas detalladas con puntos clave, consejo práctico y audio-guía opcional.
- **RF-06 · Sección de apoyo de Actualidad y Servicios locales:** Las noticias diarias de *La Voz del Tajo*, *LOVE Talavera* y *Cover Talavera* (ventana de los últimos 15 días, lectura limpia en la app y apertura en navegador integrado) junto con accesos prácticos locales (utilidades ciudadanas y acceso al buzón de propuestas) deben agruparse en una sección de apoyo diferenciada, sin desplazar a los planes en la pantalla principal. La pantalla principal podrá incluir únicamente un bloque resumen compacto que enlace a dicha sección (pendiente de confirmar en D2).
- **RF-07 · Biblioteca offline "Mis Planes" y recordatorios:** El usuario debe poder guardar y retirar planes, rutas y noticias en su dispositivo sin iniciar sesión, consultarlos sin conexión a internet organizados por tipo (`Para hacer`, `Rutas`, `Lecturas`), deshacer un borrado reciente y gestionar recordatorios locales para planes con fecha.
- **RF-08 · Propuesta ciudadana de planes y sugerencias:** El buzón ciudadano existente debe adaptarse para que cualquier persona pueda proponer nuevos planes o eventos locales, sugerir rutas o avisar de información desactualizada indicando categoría, comarca y texto validado, sin necesidad de registro.
- **RF-09 · Bienvenida exprés e identidad unificada:** Sustituir las referencias visibles de la marca anterior por el nuevo nombre, tono de voz cercano con humor local y nuevo sistema visual tanto en modo claro como en modo oscuro, adaptando la bienvenida inicial para captar intereses locales opcionales en local o permitir entrar directamente a los planes.
- **RF-10 · Widget de pantalla de inicio orientado a planes:** El widget existente en el escritorio del dispositivo debe mostrar el plan destacado vigente (título, zona y momento/fuente) y abrir la app al tocarlo.

## Fuera de alcance

- Cuentas de usuario, registro, inicio de sesión o perfiles personales sincronizados en la nube.
- Servidor propio de backend o base de datos remota gestionada por cuenta de usuario.
- Funcionalidades sociales y de comunidad de Fase 2: reseñas públicas, puntuaciones con estrellas, comentarios entre usuarios, chat, subida directa de fotos o listas colaborativas en tiempo real.
- Monetización, anuncios, suscripciones, venta de entradas o pasarelas de pago.
- Escaneo de cerámica mediante cámara, reconocimiento visual por inteligencia artificial y coleccionador/pasaporte de azulejos.

## Flujo de usuario

1. **Primera apertura (Bienvenida exprés):**
   1. El usuario abre la aplicación por primera vez y visualiza la pantalla de arranque y bienvenida con la nueva identidad visual y tono local.
   2. Opcionalmente marca sus preferencias iniciales de ocio o zona (guardadas únicamente en el dispositivo) o pulsa entrar directamente.
   3. Accede a la pantalla principal **"¿Qué hago hoy?"** sin que se le solicite registro ni permisos invasivos por adelantado.

2. **Elegir un plan en "¿Qué hago hoy?":**
   1. El usuario llega a la pestaña principal, donde ve el saludo según la hora del día, el selector temporal (`Hoy`, `Esta noche`, `Este finde`, `Cualquier día`), los filtros rápidos de vibra y el planazo destacado.
   2. Selecciona un filtro (por ejemplo, `Este finde` + `Gratis`) o pulsa **"Sorpréndeme"** para recibir una propuesta aleatoria dentro de los filtros elegidos.
   3. Pulsa sobre el plan elegido para abrir su ficha completa, donde puede guardarlo, activar un recordatorio local, compartirlo o abrir la ubicación en su app de mapas.

3. **Explorar Talavera y su comarca (Mapa o Lista):**
   1. El usuario entra en la sección **Explorar** y elige ver los enclaves en el mapa interactivo o en formato lista.
   2. Filtra por zona (por ejemplo, `Sierra de San Vicente` o `La Jara`) o busca un municipio o ruta por nombre.
   3. Selecciona un punto para ver una tarjeta resumen o abrir su ficha detallada, donde consulta qué ver, consejos prácticos, cómo llegar o inicia la audio-guía hablada si lo desea.

4. **Consultar actualidad local y servicios de apoyo:**
   1. El usuario accede a la sección de apoyo (**Actualidad y Servicios**) desde la navegación principal o desde el bloque compacto en la portada.
   2. Filtra noticias por ámbito o temática, abre la lectura limpia dentro de la app o visita el medio original.
   3. Desde la misma sección puede abrir utilidades locales o entrar al buzón para proponer un plan o reportar un dato incorrecto.

5. **Consultar "Mis Planes" sin conexión:**
   1. El usuario abre **Mis Planes** (por ejemplo, estando en una ruta rural sin cobertura).
   2. Navega entre sus planes, rutas y lecturas guardadas localmente y puede quitar elementos con opción inmediata de deshacer.

## Datos y reglas de negocio

- **Atributos mínimos de un Plan / Evento:** identificador único, título legible, descripción sin etiquetas rotas ni textos de relleno, categoría/vibra, demarcación territorial (Talavera ciudad o municipio/comarca), momento o vigencia temporal (`Hoy`, `Esta noche`, `Este finde`, `Todo el año` / estacional), coste orientativo (`Gratis` o rango/precio indicado), duración estimada o fecha/hora, imagen válida (con respaldo visual si falta en origen) y origen/fuente.
- **Clasificación territorial:** todo contenido asociado a municipios de *Sierra de San Vicente*, *La Jara* o *Campana de Oropesa* debe etiquetarse en su comarca correspondiente y no quedar mezclado como ciudad genérica.
- **Separación Planes vs. Noticias:** los artículos informativos generales (sucesos, política municipal, obras) no deben mostrarse como planes de ocio; únicamente los eventos accionables o propuestas curadas aparecen en el listado de planes.
- **Vigencia y frescura:**
  - Las noticias diarias mantienen una ventana máxima de publicación de 15 días; las más antiguas se retiran automáticamente de la vista diaria (conservándose solo si el usuario las guardó expresamente).
  - La lista de noticias y planes se presenta sin duplicados por enlace o título normalizado, ordenada del más reciente o próximo al más antiguo.
- **Reglas del selector aleatorio ("Sorpréndeme"):** solo elige entre los planes que cumplen los filtros activos en ese momento; si el usuario pulsa repetir, prioriza no mostrar inmediatamente el mismo plan consecutivo mientras existan al menos dos opciones.
- **Validación del Buzón / Propuesta de plan:** requiere seleccionar categoría, comarca opcional y un mensaje descriptivo de entre 10 y 500 caracteres antes de habilitar el envío; el alias es opcional (por defecto anónimo).
- **Privacidad y almacenamiento local:** preferencias iniciales, filtros guardados en sesión y biblioteca de "Mis Planes" permanecen exclusivamente en el dispositivo sin asociarse a identidad personal ni cuentas externas.

## Comportamiento mobile y casos alternativos

| Situación | Comportamiento esperado |
| :--- | :--- |
| Carga o acción en curso | Mostrar esqueletos de carga integrados en la pantalla al iniciar por primera vez o indicador discreto de refresco sin bloquear la navegación ni duplicar envíos en formularios mientras se procesa la petición. |
| Sin datos | Si una combinación de filtros o búsqueda no devuelve planes o noticias, mostrar un estado vacío cercano con tono local y un botón de un toque para limpiar filtros. En "Mis Planes" vacío, mostrar invitación directa a explorar planes en la pantalla principal. |
| Entrada inválida | En el buscador, ignorar mayúsculas, tildes y espacios sobrantes. En el buzón de propuestas, informar en pantalla si el texto tiene menos de 10 caracteres o alcanza el límite de 500, manteniendo deshabilitado el botón de envío hasta que sea válido. |
| Error o espera excesiva | Si fallan las fuentes remotas o exceden el tiempo de espera, mostrar los datos cacheados más recientes si existen junto con un aviso discreto y botón de reintentar; si no hay caché previa, mostrar catálogo local de respaldo en planes/rutas y mensaje claro en acciones que requieren red (como enviar una propuesta). |
| Sin conexión o conexión interrumpida | Permitir navegar por los planes locales embebidos, las 18+ rutas comarcales con sus imágenes locales, las noticias en caché reciente y todo el contenido de "Mis Planes" sin conexión. Si el usuario intenta abrir un enlace externo o enviar una propuesta sin red, mostrar aviso claro y permitir reintentar al recuperar cobertura. |
| Cancelar o volver atrás | El gesto o botón atrás cierra primero paneles desplegables, buscadores abiertos o fichas detalladas antes de salir de la app, sin perder la pestaña ni los filtros activos de la lista anterior. Si está sonando una audio-guía al salir de una ficha de detalle, se detiene limpiamente. |
| Pasar a segundo plano y regresar | Al minimizar la app o cambiar a otra aplicación (por ejemplo, al abrir mapas externos o el navegador integrado) y regresar, el usuario vuelve exactamente a la pantalla, pestaña, filtros y posición donde estaba; las cargas o envíos en curso no se duplican. |
| Recrear la pantalla | Ante rotación, cambio de tema claro/oscuro o ajuste de tamaño de texto del sistema, se mantienen los filtros seleccionados, la búsqueda escrita, el borrador del formulario de propuestas y la lista cargada, sin solapamientos ni botones cortados. |
| Reabrir después de terminarse el proceso | Al volver a abrir la app tras cerrarse por completo por el sistema, se omiten las pantallas de bienvenida si ya se completaron, se restaura inmediatamente el último catálogo guardado en caché y "Mis Planes" permanece intacto. |
| Permisos y capacidades del dispositivo | La app es 100% funcional si el usuario rechaza o revoca los permisos de ubicación o notificaciones: la ubicación solo mejora la referencia de cercanía en el mapa y las notificaciones solo se solicitan al activar un recordatorio explícito, ofreciendo un aviso claro y alternativa sin bloquear ninguna pantalla. |
| Accesibilidad y pantallas | Todos los controles interactivos mantienen áreas táctiles accesibles, contraste suficiente en modo claro y oscuro, compatibilidad con lector de pantalla y respeto a las barras del sistema (borde a borde) y teclado en pantalla en formularios. |

**Puntos de la guía no aplicables y motivo:**
- *Cámara, micrófono y permisos multimedia de captura:* No aplican porque el escáner visual y las funciones de captura están explícitamente fuera de alcance.
- *Pagos, biometría e inicio de sesión:* No aplican en el relanzamiento al tratarse de una aplicación gratuita sin cuentas ni monetización.
- *Trabajo prolongado en segundo plano con subida de archivos:* No aplica al no haber subida de contenido multimedia ni cuentas de usuario; solo existen descargas ligeras bajo demanda y recordatorios locales programados.

## Restricciones del pedido

- Aplicación nativa Android gratuita para distribución en Google Play, sin monetización ni anuncios en esta fase.
- Relanzamiento sin cuentas de usuario, sin servidor propio y sin servicios de comunidad en tiempo real (que quedan reservados para una Fase 2).
- Ámbito geográfico obligatorio: Talavera de la Reina y sus tres comarcas (*Sierra de San Vicente, La Jara y Campana de Oropesa*).
- Identidad híbrida obligatoria: personalidad urbana, atrevida y cercana para público 18–35 años combinada con estética cálida/artesana inspirada en la cerámica talaverana moderna.
- Soporte completo de funcionamiento sin conexión para favoritos/planes guardados y rutas principales, con mapas abiertos sin dependencia de claves comerciales de pago.

## Criterios de aceptación

- **CA-01 · RF-01:** Dado un usuario que ya completó la bienvenida inicial, cuando abre la aplicación, entonces accede directamente a la pantalla principal "¿Qué hago hoy?" mostrando el selector temporal, el plan destacado del día/finde y propuestas de ocio antes que noticias generales.
- **CA-02 · RF-02:** Dado un usuario en la pantalla principal "¿Qué hago hoy?", cuando selecciona una combinación de filtro temporal y vibra (por ejemplo `Este finde` y `Gratis`), entonces solo se muestran planes que cumplen ambos criterios y un contador o listado coherente; si pulsa "Sorpréndeme", entonces se le propone un plan aleatorio de entre los filtrados.
- **CA-03 · RF-03:** Dado un dispositivo conectado a internet en la actualización inicial o manual, cuando se refrescan los datos sin servidor propio, entonces la app combina el catálogo local de planes, la cartelera ligera remota (si está disponible) y los eventos de ocio extraídos de las fuentes locales RSS sin duplicados; si la cartelera remota falla, entonces mantiene los planes locales sin mostrar pantalla en blanco.
- **CA-04 · RF-04:** Dado un usuario que pulsa sobre cualquier plan en portada o resultados, cuando se abre su ficha de detalle, entonces visualiza descripción, ubicación, coste orientativo, duración/horario y puede guardar, compartir, abrir en mapas externos o programar un recordatorio sin abandonar inesperadamente el flujo.
- **CA-05 · RF-05:** Dado un usuario en la sección Explorar, cuando alterna entre vista de mapa y vista de lista o selecciona una comarca concreta (`Sierra de San Vicente`, `La Jara`, `Campana de Oropesa` o `Talavera Ciudad`), entonces ambas vistas muestran exclusivamente los enclaves de esa selección y permiten abrir su ficha completa con puntos clave y consejo práctico.
- **CA-06 · RF-06:** Dado un usuario que entra en la sección de apoyo de Actualidad y Servicios, cuando consulta las noticias diarias, entonces ve titulares de los últimos 15 días de *La Voz del Tajo*, *LOVE Talavera* y *Cover Talavera* clasificados por ámbito y con acceso a utilidades locales, sin que la prensa desplace al contenido de planes en la portada.
- **CA-07 · RF-07:** Dado un usuario sin conexión a internet que ha guardado planes o rutas previamente, cuando abre "Mis Planes" en modo avión, entonces puede consultar todo su contenido guardado filtrado por categoría, y si retira un elemento recibe confirmación con opción inmediata de "Deshacer".
- **CA-08 · RF-08:** Dado un usuario que abre el buzón para proponer un plan o reportar un error, cuando escribe menos de 10 caracteres, entonces el envío permanece deshabilitado con indicación clara; cuando escribe entre 10 y 500 caracteres válidos con red disponible y pulsa enviar, entonces recibe confirmación de envío y no puede duplicar el envío por pulsaciones repetidas.
- **CA-09 · RF-09:** Dado un usuario en cualquier pantalla en modo claro u oscuro, o en la primera apertura de la app, cuando interactúa con la navegación y textos de interfaz, entonces todas las etiquetas visibles reflejan la nueva marca y tono cercano acordado sin restos de marcas anteriores ni cortes visuales por tamaño de fuente o barras del sistema.
- **CA-10 · RF-10:** Dado un usuario con el widget de la app colocado en la pantalla de inicio del teléfono, cuando el widget se actualiza, entonces muestra un plan vigente con su ubicación/momento y al pulsarlo abre la aplicación.
- **CA-11 · Comportamiento mobile:** Dado un usuario que rechaza el permiso de ubicación o notificaciones, o que rota el dispositivo y pasa la app a segundo plano durante una consulta, cuando vuelve a la pantalla, entonces la app continúa siendo plenamente usable sin bloqueos, conservando sus filtros activos o borrador en curso.

## Cómo se comprueba el comportamiento

| Criterio | Condiciones y pasos | Resultado esperado |
| :--- | :--- | :--- |
| CA-01 | Completar bienvenida en primera apertura, cerrar la app y volver a abrirla. | Abre directamente "¿Qué hago hoy?" con filtros temporales y plan destacado por encima de cualquier contenido informativo secundario. |
| CA-02 | En "¿Qué hago hoy?", activar filtros combinados y pulsar "Sorpréndeme" dos veces seguidas. | Solo aparecen planes coincidentes; "Sorpréndeme" devuelve un plan dentro del subconjunto filtrado evitando repetir el mismo de forma consecutiva si hay alternativas. |
| CA-03 | Simular respuesta correcta y respuesta fallida de las fuentes remotas durante un refresco. | Con red correcta se unifican fuentes sin duplicados; con fallo remoto se muestran planes embebidos/cacheados sin fallo bloqueante. |
| CA-04 | Abrir ficha de un plan, pulsar Guardar, Compartir, Cómo llegar y Recordar. | Cada acción ejecuta el flujo esperado (guardado local, selector de compartir del sistema, mapas externos o aviso de recordatorio). |
| CA-05 | En Explorar, filtrar por cada comarca y alternar entre Mapa y Lista; abrir un enclave. | Los marcadores del mapa y las tarjetas de lista coinciden con la comarca elegida y abren la ficha enriquecida completa. |
| CA-06 | Acceder a Actualidad y Servicios, comprobar antigüedad de artículos y abrir lectura en app. | Solo aparecen noticias de los últimos 15 días correctamente clasificadas junto a las utilidades locales. |
| CA-07 | Guardar un plan y una ruta, activar modo avión, abrir "Mis Planes" y borrar un elemento pulsando Deshacer. | El contenido es accesible offline y "Deshacer" restaura el elemento eliminado al instante. |
| CA-08 | Abrir buzón, probar texto de 5 caracteres, luego texto válido de 40 caracteres y pulsar enviar dos veces rápido. | Con 5 caracteres el envío está bloqueado; con texto válido se envía una sola vez y muestra estado de éxito. |
| CA-09 | Revisar bienvenida, portada, mapa, detalle y buzón en tema claro, tema oscuro y fuente grande. | Nueva marca y tono consistentes en todas las vistas, contraste correcto y cero elementos solapados o cortados. |
| CA-10 | Añadir el widget al escritorio del sistema, esperar o forzar actualización y tocarlo. | Muestra un plan o propuesta vigente y abre la app al tocarlo. |
| CA-11 | Denegar ubicación y notificaciones; escribir en buscador o formulario, rotar pantalla, ir a segundo plano y volver. | La app funciona sin cierres ni bloqueos y conserva estado de filtros, búsqueda y borrador. |

## Decisiones pendientes

> Las siguientes decisiones funcionales requieren validación del cliente (las opciones detalladas con recomendación están documentadas en el documento de estrategia de producto):

- **PENDIENTE-01 (Barra de navegación principal):** Confirmar entre 4 pestañas (`Hoy`, `Explorar`, `Actualidad y Servicios`, `Mis Planes` — recomendada), 5 pestañas o 3 pestañas.
- **PENDIENTE-02 (Presencia de noticias en portada):** Confirmar si la portada `"¿Qué hago hoy?"` incluye un bloque compacto de 3 titulares al final del scroll (recomendada) o queda 100% libre de prensa general.
- **PENDIENTE-03 (Bienvenida inicial):** Confirmar si la bienvenida incluye selector rápido de gustos/zona en local (recomendada) o entrada directa sin pantalla previa.
- **PENDIENTE-04 (Actualización de cartelera semanal sin servidor):** Confirmar si se utiliza archivo estático remoto ligero con respaldo local (recomendada) o únicamente fuentes ya existentes en la app.
- **PENDIENTE-05 (Contexto meteorológico en portada):** Confirmar si se muestra chip ligero del tiempo actual para recomendar planes de interior o exterior (recomendada).
- **PENDIENTE-06 (Audio-guías habladas):** Confirmar si se mantienen como opción secundaria discreta en fichas de rutas/artículos (recomendada) o se retiran.
- **PENDIENTE-07 (Nombre definitivo de la marca y dirección visual):** Pendiente de selección por el cliente entre las propuestas de marca y dirección visual entregadas en paralelo.
