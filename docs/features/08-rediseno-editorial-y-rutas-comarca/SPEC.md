# SPEC: Rediseño Visual Profesional y Rutas Comarcales

**Estado:** Aprobada <!-- Borrador | En revisión | Aprobada -->

## Qué construimos y para quién

Construimos una experiencia visualmente profesional, elegante y cuidada para TalaveraCity, transformando la app para que deje atrás cualquier estética artificial o infantil ("aspecto de IA") y adopte el acabado de una publicación de diseño y guía turística de primer nivel.

Esta transformación beneficia tanto a los vecinos jóvenes y adultos de Talavera que consultan a diario las noticias locales y eventos, como a los visitantes y turistas que buscan descubrir el patrimonio cerámico y la riqueza natural y cultural de las tres grandes comarcas vecinas: la **Sierra de San Vicente**, **La Jara** y la **Campana de Oropesa**.

Con esta entrega, el usuario podrá:
1. Disfrutar de una interfaz limpia, equilibrada y moderna, con tipografía nítida, colores cerámicos nobles (azul cobalto profundo y tonos arena cálidos) e iconografía sobria sin emojis decorativos que distraigan.
2. Explorar noticias, eventos y lugares en tarjetas estructuradas tipo revista, con fechas legibles y jerarquía visual clara.
3. Descubrir nuevas rutas y puntos de interés específicos no solo del casco histórico de Talavera, sino organizados por sus comarcas naturales, con tiempos aproximados y ubicación precisa.

---

## Situación actual

Actualmente la app es completamente funcional y cuenta con mapa OpenStreetMap offline-first y agregador de noticias en tiempo real. Sin embargo, su diseño visual acusa varias debilidades:
- **Sobrecarga de emojis:** Se utilizan emoticonos como iconos decorativos en cabeceras, botones y tarjetas, lo que genera una apariencia amateur o generada automáticamente.
- **Formas y esquinas exageradas:** Los botones y contenedores emplean radios de curvatura excesivamente redondeados que reducen el espacio útil y transmiten una sensación infantil.
- **Colores estridentes:** La combinación simultánea de azules eléctricos, amarillos saturados y corales produce fatiga visual.
- **Barra de navegación flotante invasiva:** La barra inferior flota sobre el contenido en forma de cápsula gruesa, restando visibilidad a los últimos elementos de cada pantalla.
- **Contenido comarcal limitado:** La guía turística y las rutas están centradas casi exclusivamente en el centro urbano de Talavera, dejando desatendidas las comarcas tradicionales (San Vicente, La Jara y Oropesa).

---

## Dentro del alcance

- **RF-01 — Identidad Visual Profesional ("Talavera Contemporánea"):**
  - Sustituir la paleta saturada por una armonía cromática editorial inspirada en la cerámica de Talavera: azul cobalto noble como tono de referencia, fondos marfil/gris neutro muy limpio, acentos arena mate y líneas divisorias muy finas.
  - Eliminar por completo los emojis decorativos de la interfaz (botones, pestañas, cabeceras y categorías) y reemplazarlos por iconos vectoriales sutiles y profesionales.
  - Reemplazar los botones y tarjetas hiper-redondeados por formas arquitectónicas equilibradas con esquinas suaves y proporciones limpias.
  - Rediseñar la barra de navegación inferior para que se integre de forma natural en la base de la pantalla, con fondo translúcido suave y pestañas limpias que no tapen contenido.
  - Reorganizar la pantalla principal ("Hoy") y la sección cultural con una estructura editorial tipo revista, con titulares claros, distintivos de fecha estilizados (mes en texto y día numérico) y categorías ordenadas.

- **RF-02 — Rutas y Patrimonio de las Comarcas de Talavera:**
  - Incorporar rutas temáticas y puntos de interés categorizados por las tres comarcas:
    1. **Sierra de San Vicente:** Naturaleza, miradores y arquitectura serrana (rutas de senderismo, castillos y bosques de castaños).
    2. **La Jara:** Vía Verde, paisajes fluviales y artesanía tradicional.
    3. **Campana de Oropesa:** Patrimonio medieval, castillos y bordados históricos (Lagartera y Oropesa).
  - Permitir al usuario filtrar en el mapa y en la guía tanto por la ciudad de Talavera como por cada una de sus tres comarcas.
  - Mostrar en cada ruta o lugar información clave: tiempo estimado de visita o recorrido, distancia y resumen cultural en lenguaje claro.

---

## Fuera de alcance

- Escaneo de cerámica por cámara y coleccionables virtuales (excluidos explícitamente para mantener la app ligera y rápida).
- Pasarela de compra o reserva de entradas dentro de la app (se ofrecen enlaces externos o información de taquilla).
- Sistema de cuentas de usuario obligatorias con inicio de sesión o contraseñas.

---

## Flujo de usuario

1. **Apertura de la aplicación:** El usuario accede a la pantalla principal "Hoy", encontrando una portada limpia y ordenada: el clima actual presentado con un icono sutil, el titular más relevante del día en tarjeta grande con imagen cuidada y una cuadrícula equilibrada con los próximos eventos culturales.
2. **Navegación fluida:** Mediante la barra inferior integrada, el usuario cambia entre "Hoy", "Rutas y Mapa", "Agenda Cultural" y "Guardados" sin saltos ni barras flotantes molestas.
3. **Exploración de Comarcas:**
   - En la sección de rutas o en el mapa, el usuario ve selectores claros: *Talavera Ciudad*, *Sierra de San Vicente*, *La Jara* y *Campana de Oropesa*.
   - Al pulsar una comarca, la lista y el mapa se actualizan inmediatamente mostrando los destinos destacados, rutas naturales y monumentos de esa zona.
4. **Detalle del destino:** Al tocar una tarjeta, el usuario consulta la ficha con fotografía en alta calidad, breve historia o descripción práctica, tiempo de acceso y botón para localizarlo en el mapa.

---

## Datos y reglas de negocio

- **Jerarquía tipográfica:** Títulos en fuente sans-serif moderna con pesos diferenciados (negrita para titulares, peso regular para párrafos de lectura cómoda), garantizando alto contraste con el fondo.
- **Sin pictogramas informales:** Ningún texto del sistema llevará emojis integrados (prohibido "🌤️ Tiempo", "📰 Noticias", "🏺 Rutas"). Se emplean iconos vectoriales sobrios de línea y relleno tenue.
- **Estructura comarcal:** Cada punto de interés y cada ruta debe pertenecer a una de las cuatro demarcaciones válidas:
  - Talavera Centro y Ribera.
  - Comarca Sierra de San Vicente.
  - Comarca de La Jara.
  - Comarca Campana de Oropesa.
- **Persistencia local:** Los filtros seleccionados por el usuario y los lugares guardados se conservan en el dispositivo aunque se cierre la app.

---

## Comportamiento mobile y casos alternativos

| Situación | Comportamiento esperado |
| --- | --- |
| Carga inicial de datos | Esqueletos de carga sutiles en gris claro, sin bloqueos visuales ni animaciones exageradas. |
| Sin conexión a internet | La app muestra los datos previamente guardados (noticias en caché, rutas y mapas ya descargados) con aviso no intrusivo. |
| Filtro de comarca sin resultados | Mensaje sobrio indicando que no hay rutas en esa categoría, con sugerencia de ver todas las comarcas. |
| Recreación de pantalla (giro o cambio de tamaño) | La vista y el filtro activo se mantienen exactamente en la misma posición sin volver al principio. |
| Toque en tarjeta de ruta | Transición suave y limpia hacia el detalle o hacia el mapa centrado en el punto seleccionado. |
| Modo oscuro / claro | Fondos adaptados con contraste óptimo (negros y pizarras nobles en oscuro, marfiles y blancos puros en claro). |

---

## Criterios de aceptación

- **CA-01 — Aspecto Visual Profesional y Cero Emojis:**
  - *Dado* que el usuario abre cualquier pantalla de la app (Hoy, Rutas, Agenda o Guardados),
  - *Cuando* revisa cabeceras, botones, pestañas de navegación y categorías,
  - *Entonces* todos los iconos son vectoriales sobrios, no hay emojis en textos de control y la paleta cromática utiliza el azul cerámico noble y fondos limpios sin saturación estridente.

- **CA-02 — Barra de Navegación Integrada y Ergonómica:**
  - *Dado* que el usuario navega y se desplaza verticalmente por una lista larga de noticias o eventos,
  - *Cuando* llega al final de la pantalla,
  - *Entonces* el último elemento es plenamente visible y accesible, sin quedar tapado por una cápsula flotante gruesa.

- **CA-03 — Exploración de Rutas por Comarcas:**
  - *Dado* que el usuario está en la sección de Rutas o Mapa,
  - *Cuando* selecciona el filtro de una comarca (*Sierra de San Vicente*, *La Jara* o *Campana de Oropesa*),
  - *Entonces* se muestran las rutas y puntos de interés específicos de esa zona comarcal con su información práctica y localización en el mapa.

---

## Cómo se comprueba el comportamiento

| Criterio | Condiciones y pasos | Resultado esperado |
| --- | --- | --- |
| CA-01 | Abrir la app en el dispositivo móvil y revisar visualmente todas las secciones. | Ausencia total de emojis decorativos en interfaz, paleta azul cerámico sobria y tipografía limpia. |
| CA-02 | Desplazarse al fondo en la pantalla de noticias y en la de agenda. | El contenido inferior no queda oculto ni solapado por la barra de navegación. |
| CA-03 | Tocar sucesivamente cada botón de comarca (Sierra de San Vicente, La Jara, Campana de Oropesa). | La lista y los marcadores del mapa cambian para reflejar los destinos de la comarca elegida. |

---

## Decisiones pendientes

- Confirmar si el usuario prefiere mantener el nombre de las pestañas en español llano: *"Hoy"*, *"Rutas"*, *"Agenda"* y *"Guardados"*.
- Validar si la paleta de colores de Stitch "Talavera Contemporánea" (Azul Cobalto Noble `#00327d`, Arena Cerámica `#ece2c9` y Fondo Limpio `#f8f9fa`) se ajusta al nivel de sofisticación deseado.
