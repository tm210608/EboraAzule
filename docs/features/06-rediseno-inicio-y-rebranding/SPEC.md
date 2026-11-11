# SPEC: Rediseño de Inicio y Bienvenida M3 Expressive + Rebranding a TalaGo

**Estado:** Aprobada

## Qué construimos y para quién

Renovamos la primera impresión y la identidad de marca de la aplicación para el usuario habitual y el nuevo visitante de **Talavera de la Reina y su Comarca** (*Sierra de San Vicente, La Jara y Campana de Oropesa*):

1. **Nueva Identidad Visual y Nombre Corto y Moderno (`TalaGo`):** Sustituir el nombre provisional *TalaveraCity* y los monogramas antiguos (*EA* / *TC*) por la marca oficial **TalaGo**, acompañada de un nuevo emblema visual neo-cerámico en azul cobalto esmaltado, blanco talavera y sol alfarero amarillo/terracota tanto en la app como en el icono del lanzador.
2. **Pantalla de Arranque Rápida (Splash Expresivo):** Reducir la espera inicial a una transición breve y fluida (< 500 ms) con el nuevo emblema **TalaGo** y tipografía de marca, evitando bloqueos prolongados al abrir la aplicación cada día.
3. **Bienvenida Bento de Primer Uso:** Sustituir la pantalla de bienvenida heredada (centrada en fotografía genérica y texto exclusivamente patrimonial) por una bienvenida **Material 3 Expressive** en cuadrícula Bento que presenta en segundos las tres claves reales de la app (*Prensa diaria unificada*, *Mapa Ciudad y Comarca con audio-guías* y *Lectura guardada sin cobertura*) únicamente en la primera apertura tras instalar, pasando directo a portada en usos posteriores.
4. **Cabecera Integrada en Portada:** Integrar la marca **TalaGo**, el nuevo emblema neo-cerámico y un saludo cercano según la hora del día (*¡Buenos días! / ¡Buenas tardes! / ¡Buenas noches!*) en la cabecera de la portada principal.

## Situación actual

- La pantalla de arranque muestra unas iniciales antiguas (*"EA"*) desconectadas de la identidad actual y retiene al usuario casi un segundo antes de pasar a la portada.
- La pantalla de bienvenida quedó desconectada del flujo principal y mantiene una estética y textos heredados de una etapa anterior (*alfarería*, *murallas*, *Explorar Patrimonio*).
- La aplicación sigue mostrando el nombre provisional *TalaveraCity* en la pantalla de lanzamiento, icono de la aplicación, cabecera principal, widget de inicio, mensajes al compartir y recordatorios.

## Dentro del alcance

- **RF-01: Rebranding Integral Visible a `TalaGo`:** Actualizar el nombre visible de la aplicación, su nuevo emblema e icono neo-cerámico en el lanzador, la cabecera de portada, el widget de pantalla de inicio, los recordatorios y la firma al compartir noticias con la marca **TalaGo**.
- **RF-02: Pantalla de Arranque Rápida y Coherente:** Mostrar el nuevo emblema neo-cerámico **TalaGo** y el nombre **TalaGo** durante una pausa breve (< 500 ms) antes de navegar al destino inicial correspondiente.
- **RF-03: Bienvenida Bento Expresiva en Primer Uso:** Rediseñar la bienvenida en formato Bento *Material 3 Expressive* con soporte de modo claro/oscuro y saludo dinámico por franja horaria (*mañana, tarde o noche*), mostrándose únicamente en la primera apertura de la app y saltando directo a portada en las aperturas siguientes tras completar la bienvenida.
- **RF-04: Cabecera de Portada con Saludo y Marca `TalaGo`:** Mostrar el saludo horario junto a la fecha del día, el nuevo emblema neo-cerámico y el nombre **TalaGo** en la parte superior de la pantalla principal de actualidad.

## Fuera de alcance

- Cambios en el identificador técnico interno de la aplicación en Android que obliguen a desinstalar o perder noticias guardadas del usuario.
- Creación de cuentas, pantallas de registro o permisos obligatorios en el onboarding.
- Funcionalidades de escaneo por cámara o coleccionismo de azulejos.

## Flujo de usuario

1. **Primera apertura tras instalar:** El usuario abre la app, ve brevemente el Splash Expresivo (450 ms) con el nuevo emblema cerámico cobalto y accede a la **Bienvenida Bento**, donde ve el saludo según la hora del día y las 3 tarjetas de valor (*Prensa unificada*, *Mapa y Comarca*, *Lectura offline*). Al pulsar **"Empezar ahora"**, entra en la portada principal y la app recuerda que ya completó la bienvenida.
2. **Aperturas diarias sucesivas:** El usuario abre la app para consultar las noticias del día; tras el Splash breve de 450 ms, aterriza **directamente en la portada "Hoy"** sin fricción ni pantallas intermedias, viendo el saludo horario, la fecha y el nuevo logotipo en la cabecera.
3. **Exploración directa opcional desde Bienvenida:** En la primera apertura, si el usuario prefiere ir al mapa, puede elegir directamente **"Explorar el Mapa"** desde la propia bienvenida.

## Datos y reglas de negocio

- El saludo dinámico se calcula según la hora local del dispositivo: de 06:00 a 12:59 (*¡Buenos días!*), de 13:00 a 20:59 (*¡Buenas tardes!*) y de 21:00 a 05:59 (*¡Buenas noches!*).
- El estado de "bienvenida completada" persiste localmente entre sesiones tras pulsar el botón de entrada principal o secundario.
- Todos los textos visibles de marca sustituyen por completo el antiguo nombre *TalaveraCity* y las siglas heredadas *EA* / *TC*.

## Comportamiento mobile y casos alternativos

| Situación | Comportamiento esperado |
| --- | --- |
| Carga o acción en curso | Transición fluida entre el arranque, la bienvenida y la portada mediante elementos visuales compartidos y físicas de resortes. |
| Sin datos (estado vacío) | La bienvenida y la pantalla de arranque son 100% autocontenidas con iconos y recursos vectoriales locales, sin depender de fotografías externas para cargarse. |
| Entrada inválida | No aplica (pantallas sin campos de texto libre). |
| Error o espera excesiva | Si falla la lectura del estado local de primera apertura, la app abre directamente en la portada principal sin quedar bloqueada. |
| Sin conexión o conexión interrumpida | Arranque, bienvenida y portada funcionan completamente sin conexión gracias a recursos locales y caché previa. |
| Cancelar o volver atrás | Una vez pasada la bienvenida o el arranque hacia la portada, pulsar Atrás nunca devuelve al usuario al Splash ni repite el onboarding. |
| Pasar a segundo plano y regresar | Al volver a la app no se reinicia la bienvenida si ya se había entrado en portada. |
| Recrear la pantalla (rotación / tema) | Tanto la bienvenida como el arranque se adaptan a modo claro, modo oscuro y pantallas pequeñas o grandes manteniendo scroll vertical si fuera necesario. |
| Reabrir después de terminarse el proceso | Al reabrir tras haber completado el primer uso, entra directamente a la portada de noticias tras la transición de arranque. |
| Permisos (Cámara / Ubicación / Notificaciones) | No se solicita ningún permiso durante la bienvenida ni al arrancar. |
| Accesibilidad y Material 3 Expressive | Contraste elevado en tarjetas Bento claro/oscuro, tamaños de fuente legibles y botones de altura mínima accesible (`>= 48.dp`). |

**Puntos de la guía no aplicables y motivo:** Entrada inválida (sin formularios en el flujo de bienvenida); Permisos de cámara y visión (excluidos del proyecto).

## Restricciones del pedido

- Estética **Material 3 Expressive** coherente con la paleta "Cobalto & Tajo" ya existente.
- Ningún archivo visual de pantalla podrá superar las **400 líneas**.
- Respetar el flujo **SDMD**: no iniciar la implementación técnica hasta contar con aprobación explícita de esta especificación y su posterior plan.

## Criterios de aceptación

- **CA-01 — RF-01 (Rebranding Completo a `TalaGo`):** Dado el nombre **TalaGo** y el emblema neo-cerámico aprobados, cuando el usuario abre el lanzador del dispositivo, la pantalla de arranque, la portada principal, comparte una noticia o visualiza el widget, entonces ve de forma consistente **TalaGo** y su nuevo emblema sin rastros visibles de *"TalaveraCity"* ni siglas *"EA"* o *"TC"*.
- **CA-02 — RF-02, RF-03 (Flujo de Arranque Inteligente y Bienvenida Bento):** Dado un usuario que abre la aplicación por primera vez, cuando supera el arranque rápido (< 500 ms), entonces visualiza la nueva Bienvenida Bento adaptada a la hora del día y al tema claro/oscuro; y cuando pulsa *"Empezar ahora"* (o *"Explorar el Mapa"*) y vuelve a abrir la app en otra sesión, entonces entra directamente a la portada *"Hoy"* sin volver a ver la bienvenida.
- **CA-03 — RF-04 (Cabecera con Saludo Horario):** Dada la portada principal abierta en modo claro u oscuro, cuando el usuario visualiza la cabecera superior, entonces muestra el saludo acorde a la hora local junto a la fecha actual, el emblema cerámico y la marca **TalaGo**.

## Cómo se comprueba el comportamiento

| Criterio | Condiciones y pasos | Resultado esperado |
| --- | --- | --- |
| CA-01 | Revisión global de textos visibles de marca en recursos, pantallas, widget y compartición + compilación y verificación en dispositivo. | Cero apariciones visibles de *TalaveraCity*, *EA* o *TC*; nombre **TalaGo** y nuevo icono neo-cerámico visibles en dispositivo. |
| CA-02 | Tests unitarios del controlador/estado de primer uso + verificación de tiempos de arranque y navegación en el dispositivo. | La primera apertura pasa por Bienvenida Bento y marca completado; aperturas posteriores saltan directo a portada. |
| CA-03 | Verificación visual en Compose Preview (claro y oscuro) y en dispositivo conectado. | Saludo horario legible, fecha, emblema y marca **TalaGo** integrados correctamente sin solapamientos. |

## Decisiones pendientes

Ninguna. Decisiones aprobadas por el usuario:
- **Nombre oficial visible:** **TalaGo**.
- **Icono / emblema:** Emblema neo-cerámico cobalto + blanco talavera + sol alfarero (lanzador Android e identidad interna).
- **Flujo de inicio:** Splash breve (< 500 ms) -> Bienvenida Bento solo en primera apertura -> usos sucesivos directo a portada *"Hoy"* con saludo horario en cabecera.
