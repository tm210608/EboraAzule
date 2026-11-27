# Estrategia de Producto y Rebranding — Nuevo Ecosistema Local para Talavera y Comarca

> **Documento:** Estrategia de Producto (`PRODUCT.md`)  
> **Público objetivo:** Jóvenes y adultos jóvenes (18–35 años) de Talavera de la Reina y su comarca (*Sierra de San Vicente, La Jara y Campana de Oropesa*).  
> **Estado:** Borrador para revisión del cliente (alineado con `SPEC.md` en estado `Borrador`).

---

## 1. Diagnóstico breve de la app actual (`TalaveraCity` / `TalaGo`)

El proyecto actual (`com.talaveracity.app`) cuenta con una base técnica sólida en Android moderno (Clean Architecture + MVVM + Room offline-first + Dagger Hilt + Navigation 3 + Jetpack Compose + OpenStreetMap), pero sufre una **desconexión de propósito, identidad y jerarquía visual**:

1. **Propósito invertido:** La pantalla principal (`CulturalEventsScreen`, pestaña `Hoy`) funciona como un agregador de noticias de prensa local (*La Voz del Tajo*, *LOVE Talavera*, *Cover Talavera*), relegando la `Agenda` a un simple filtro que hoy apenas muestra 2 eventos estáticos de prueba (`Exposición Ruiz de Luna` y `Ruta Nocturna`).
2. **Identidad fragmentada y poco memorable:** Conviven el nombre `TalaveraCity` (en paquete y docs), `TalaGo` (en `strings.xml`, top bar y navegación) y una estética editorial clásica que el usuario percibe como fría o genérica ("no transmite nada" al público de 18–35 años).
3. **Desaprovechamiento del patrimonio comarcal:** Existen 18 enclaves reales documentados (`PuntoInteres`) con fotos locales propias, *highlights*, consejos prácticos y audio-guías por TTS en Talavera Ciudad, Sierra de San Vicente, La Jara y Campana de Oropesa, pero están encerrados en una pestaña secundaria orientada a mapa (`Comarcas`) y en un carrusel pasivo, sin traducirse en **planes accionables** ("¿qué hago hoy con mis amigos / este finde?").
4. **Utilidades aisladas:** El widget de escritorio (`EventWidgetProvider`) muestra el último titular de prensa en lugar de un plan; la barra `DailyPulseBar` menciona accesos como Farmacias de Guardia sin un flujo completo de servicios; y el Buzón de Sugerencias (Google Forms + Google Sheets) se enfoca en incidencias o rutas, no en captar planes vivos de la escena local.

### Matriz de transición: qué se conserva, se transforma o se elimina

| Estado | Elementos actuales de la app | Decisión estratégica |
| :--- | :--- | :--- |
| **Se conserva** | • Arquitectura offline-first con Room (caché de 15 días y guardados locales).<br>• Parser RSS/Atom de *La Voz del Tajo* (Talavera y Comarca), *LOVE Talavera* y *Cover Talavera*, más extractor de artículo completo y Chrome Custom Tabs.<br>• Catálogo de 18 enclaves de Talavera y las 3 comarcas con fotografías locales reales, *highlights* y consejos prácticos.<br>• Mapa interactivo con OpenStreetMap (`osmdroid`) sin API keys de pago.<br>• Buzón de sugerencias sin backend propio (Google Forms + Sheets).<br>• Recordatorios locales (notificaciones) y widget de pantalla de inicio. | Mantener como cimientos técnicos y contenido verificado, evitando reinventar lo que ya funciona bien offline y sin servidor. |
| **Se transforma / reutiliza** | • **Pantalla principal (`Hoy`):** pasa de feed de noticias a **Hub Estrella "¿Qué hago hoy?"** centrado en planes inmediatos (hoy, esta noche, este finde).<br>• **`Agenda`:** deja de ser un filtro RSS con 2 mocks y se convierte en el motor de **Planes y Ocio** con filtros rápidos de momento, vibra, coste y zona.<br>• **`Comarcas` (`ExplorationScreen`):** evoluciona a **Explorar (Mapa + Lista)** orientado a escapadas, senderos, miradores y pueblos, manteniendo la audio-guía TTS como extra opcional.<br>• **`Guardados`:** pasa de "crónicas guardadas" a **Mis Planes** (carpeta offline de planes para el finde, rutas pendientes y lecturas).<br>• **Onboarding Bento (`WelcomeScreen`):** se convierte en bienvenida exprés con selector opcional de intereses/zona ("¿Qué te mueve?") en lugar de tarjetas de prensa.<br>• **Widget de inicio:** pasa de mostrar un titular genérico a mostrar **"Plan destacado de hoy / este finde"**. | Reorientar cada pieza existente para que responda en menos de 10 segundos a *"¿Qué hacemos hoy en Talavera o por la comarca?"*. |
| **Se elimina / reemplaza** | • **Naming actual (`TalaveraCity` / `TalaGo`):** se sustituye íntegramente por la nueva marca seleccionada en `BRAND.md`.<br>• **Eventos mock estáticos (`mock_event_1`, `mock_event_2`):** se reemplazan por un catálogo real curado de planes + eventos extraídos.<br>• **Jerarquía de prensa como protagonista:** las noticias dejan de abrir la app y pasan a sección de apoyo.<br>• **Tono institucional/turístico rancio:** se sustituye por microcopy cercano, joven, con humor local y guiños cerámicos modernos.<br>• **Restos conceptuales de escáner cerámico / coleccionador de azulejos:** confirmados fuera de alcance. | Eliminar fricción, ruido informativo y estética impersonal. |

---

## 2. Nueva Arquitectura de Información y Navegación

El corazón de la app deja de ser *"leer qué ha pasado"* y pasa a ser *"decidir qué vas a hacer hoy"*.

### Estructura de navegación principal (Barra flotante inferior)

1. **`Hoy` (Pestaña Estrella — "¿Qué hago hoy?")**
   - **Saludo contextual + pulso del día:** Saludo con tono local según franja horaria y día de la semana (ej. jueves/viernes ya activa modo *"Planazo de finde"*), opcionalmente acompañado de contexto meteorológico ligero.
   - **Selector temporal inmediato (1 toque):** `Hoy` · `Esta noche` · `Este finde` · `Cualquier día`.
   - **Chips de vibra / filtro rápido:** `Todo` · `Gratis` · `Con colegas` · `Aire libre` · `Tapeo y gastro` · `Cultura y música` · `Escapada comarca`.
   - **Módulo interactivo "Sorpréndeme" (ruleta cerámica):** Botón rápido para indecisos que propone un plan acorde a los filtros activos con opción de "Dame otro".
   - **Bento Hero "El planazo del día":** Tarjeta protagonista asimétrica con el plan más relevante del momento (foto, zona, coste aproximado, horario y acción directa de guardar/compartir/cómo llegar).
   - **Bloques curados:**
     - *"Para hoy o esta noche"* (eventos puntuales, música, exposiciones, tardeo).
     - *"Escapadas exprés por la comarca"* (carrusel rápido a 15–45 min en coche hacia Sierra de San Vicente, La Jara o Campana de Oropesa).
     - *"Lo que suena hoy en Talavera"* (banda compacta de 3 titulares locales de apoyo con enlace a la pestaña de `Actualidad y Servicios`, sin invadir la Home).

2. **`Explorar` (Mapa + Lista de Talavera y Comarcas)**
   - **Alternancia Mapa / Lista:** Vista mapa OpenStreetMap (ya existente) + nueva vista lista/tarjetas para explorar cómodamente sin pelearse con pines en pantalla pequeña.
   - **Filtros territoriales y de plan:** `Todas` · `Talavera Ciudad` · `Sierra de San Vicente` · `La Jara` · `Campana de Oropesa`, combinables con duración (`< 1h`, `Media jornada`, `Día completo`) y tipo (`Naturaleza`, `Patrimonio y cerámica`, `Miradores / Atardecer`, `Plan con agua / verano`).
   - **Ficha de enclave enriquecida:** Lo mejor del `PoiDetailScreen` actual (foto, *highlights*, consejo práctico, audio-guía TTS opcional, cómo llegar en mapas externos y compartir por WhatsApp).

3. **`Actualidad y Servicios` (Sección de apoyo)**
   - **Actualidad local y comarcal (RSS):** Noticias diarias de *La Voz del Tajo*, *LOVE Talavera* y *Cover Talavera* con los filtros existentes (`Todo`, `Talavera`, `Comarcas`, `Deportes`, `Cultura`, `Gastro`) y lectura limpia in-app + Chrome Custom Tabs.
   - **Servicios útiles de bolsillo:** Bloque práctico para el día a día juvenil/local (farmacias de guardia, enlaces oficiales útiles como agenda municipal/transporte/polideportivo y acceso directo al **Buzón Local** para proponer un plan o reportar un horario desactualizado).

4. **`Mis Planes` (Guardados Offline)**
   - **Organización útil (sin cuenta):** Segmentación en `Para hacer` (planes, eventos y escapadas guardadas), `Rutas` y `Lecturas`.
   - **Recordatorios activos:** Lista rápida de avisos programados para eventos o planes del fin de semana.
   - **Disponibilidad 100% sin cobertura:** Pensado para consultar rutas en la Sierra de San Vicente o La Jara donde falla el 4G.

### Decisiones abiertas de navegación e IA (para confirmar con el cliente)

- **D1 · Número de pestañas en la barra flotante inferior:**
  - **Opción A `(Recomendada)`:** **4 pestañas** (`Hoy`, `Explorar`, `Actualidad y Servicios`, `Mis Planes`), integrando los servicios útiles como bloque superior o sub-segmento dentro de `Actualidad y Servicios`. Mantiene la barra limpia, legible y con toque M3 Expressive sin apelotonar iconos.
  - **Opción B:** **5 pestañas** separando `Actualidad` y `Servicios` como pestañas independientes. Riesgo: los servicios estáticos no generan uso diario suficiente y recargan la barra inferior.
  - **Opción C:** **3 pestañas** (`Hoy`, `Explorar`, `Mis Planes`), moviendo las noticias RSS a un acceso secundario desde `Hoy` y el menú superior. Riesgo: invisibiliza demasiado las 3 fuentes RSS ya integradas.

- **D2 · Presencia de noticias RSS en la Home (`Hoy`):**
  - **Opción A `(Recomendada)`:** **Bloque compacto de apoyo al final del scroll** (*"En 30 segundos: qué pasa hoy en Talavera"*, máximo 3 titulares que llevan a `Actualidad y Servicios`), manteniendo el 85% superior 100% dedicado a planes y ocio.
  - **Opción B:** **Cero noticias en `Hoy`**; únicamente aparecen en la pestaña `Actualidad y Servicios`.
  - **Opción C:** **Mezclar noticias de ocio/gastro directamente en el feed principal de planes**, mostrando también un carrusel medio de actualidad general.

- **D3 · Onboarding inicial (`WelcomeScreen`):**
  - **Opción A `(Recomendada)`:** **Bienvenida en 1 sola pantalla interactiva** con selector rápido de intereses (`Naturaleza`, `Conciertos y cultura`, `Tapeo y tardeo`, `Pueblos con encanto`) y zona habitual (`Talavera` o `Comarca`), guardados solo en local y saltables en 1 toque.
  - **Opción B:** **Entrada directa sin onboarding** a `Hoy` en la primera apertura.
  - **Opción C:** **Carrusel de 3 diapositivas** explicando las secciones de la app (mayor fricción para público 18–35).

---

## 3. Alcance: MVP Relanzamiento vs. Fase 2 (Comunidad)

| Capacidad | MVP Relanzamiento (Sin cuentas ni servidor propio) | Fase 2 (Comunidad con Firebase / Backend) |
| :--- | :--- | :--- |
| **Identidad y diseño** | Rebranding total (nuevo nombre, icono, paleta, tipografía expresiva, microcopy con humor local). | Evolución de insignias/avatares comunitarios. |
| **Descubrimiento de planes ("¿Qué hago hoy?")** | Hub principal con filtros rápidos (momento, vibra, coste, zona), "Planazo del día" y "Sorpréndeme". | Recomendador personalizado según historial y planes populares en tiempo real. |
| **Catálogo de planes y agenda** | Combinación de catálogo evergreen local + extracción desde RSS + JSON remoto ligero sin servidor propio. | Panel de promotores locales y publicación dinámica en tiempo real. |
| **Guía de Talavera y 3 Comarcas** | 18+ enclaves y rutas en Mapa OSM + Vista Lista, fichas ricas, audio-guía TTS opcional y "Cómo llegar". | Rutas creadas por usuarios, estado del sendero reportado en vivo y puntos colaborativos. |
| **Noticias y Servicios** | RSS unificado (*La Voz del Tajo*, *LOVE Talavera*, *Cover Talavera*) en pestaña de apoyo + enlaces/utilidades locales. | Alertas push segmentadas por municipio, barrio o interés (FCM). |
| **Guardados y recordatorios** | Guardado offline local, recordatorios programados en dispositivo y compartir formateado a WhatsApp/RRSS. | Listas compartidas con amigos ("Votamos el plan del sábado") y sincronización multidispositivo. |
| **Participación ciudadana** | **Buzón Local** (Google Forms existente) para proponer planes, eventos o corregir datos sin registro. | Cuentas de usuario (Firebase Auth), reseñas, valoraciones, fotos de usuarios y comentarios moderados. |
| **Monetización** | App 100% gratuita, sin anuncios ni muros de pago. | A definir tras consolidar masa crítica local. |

---

## 4. Estrategia de fuentes de datos para "Planes y ocio" sin servidor propio

Para que *"¿Qué hago hoy?"* tenga contenido fresco cada semana **sin levantar un backend ni mantener bases de datos en servidor**, se propone una arquitectura de fuentes de coste cero y mantenimiento mínimo:

1. **Capa 1 — Reclasificación y extracción desde RSS locales (Automática y diaria):**
   - Aprovechar los 5 feeds ya integrados (*La Voz del Tajo* Ciudad, Comarca y Últimas; *LOVE Talavera*; *Cover Talavera*) y añadir feeds RSS abiertos de agenda/cultura local si están disponibles y estables.
   - Mejorar las reglas de clasificación para separar claramente **"Plan / Evento accionable"** (conciertos, exposiciones, rutas guiadas, ferias, tapas, fiestas de pueblo, cine, teatro, deporte local) de **"Noticia informativa general"** (política, sucesos, obras).
   - Solo los ítems clasificados como plan/ocio alimentan el carrusel de novedades de `Hoy`; el resto vive en la sección de apoyo `Actualidad y Servicios`.

2. **Capa 2 — Motor de "Planes Siempre Activos" y Estacionales (Embebidos + offline 100%):**
   - Transformar los 18 POIs actuales y ampliar con micro-planes urbanos reales para público 18–35 (ej. *Atardecer en el Puente de Hierro + paseo por la Isla Grande*, *Ruta de murales cerámicos + tapeo por el Casco*, *Escapada al Castañar del Piélago*, *Tarde de embalse en Cazalegas*, *Vía Verde de la Jara en bici*, *Castillo de Oropesa + Lagartera*).
   - Enriquecer cada plan con atributos útiles para el público joven: **franja horaria ideal** (`Mañana`, `Tarde`, `Noche / Atardecer`), **coste** (`Gratis`, `< 10 €`, `De pago`), **compañía** (`Con colegas`, `En pareja`, `Solo/a`, `En familia`), **estacionalidad** (ej. otoño para el castañar, verano para gargantas/embalse) y **duración**.

3. **Capa 3 — Cartelera semanal en archivo estático remoto ligero (Cero servidor, actualización sin pasar por Play Store):**
   - Publicar un único archivo JSON estático alojado en GitHub Pages / repositorio público de solo lectura (sin costes de servidor ni Firebase) con la cartelera destacada de la semana / findes y fiestas comarcales (Mondas, Ferias de San Isidro/San Mateo, mercados, música en directo).
   - La app lo descarga en segundo plano con caché Room offline: si no hay red o falla la descarga, sigue mostrando los planes locales embebidos + última caché válida.

4. **Capa 4 — Pipeline de propuestas ciudadanas con el Google Forms actual:**
   - Reetiquetar el Buzón de Sugerencias para que el primer botón sea *"Proponer un plan o evento para este finde"*.
   - Las propuestas llegan automáticamente al Google Sheets existente; en 10 minutos a la semana se revisan y pasan al catálogo estático remoto.

5. **Capa 5 — Contexto meteorológico ligero sin API key (Opcional):**
   - Consulta puntual a Open-Meteo (gratuita y sin API key) para Talavera y cabeceras comarcales con caché breve: si hace buen tiempo prioriza planes al aire libre y miradores; si llueve o hace calor extremo en verano, sugiere museos, teatro, talleres cerámicos o planes de sombra/agua.

### Decisiones abiertas de fuentes de datos (para confirmar con el cliente)

- **D4 · Estrategia para actualizar la agenda semanal de planes sin servidor:**
  - **Opción A `(Recomendada)`:** **Híbrida (RSS reclasificado + Catálogo evergreen embebido + JSON estático ligero en GitHub Pages/CDN gratuito)**. Cero costes, cero mantenimiento de servidor y permite publicar planazos del finde en minutos sin actualizar la app en Google Play.
  - **Opción B:** **Solo RSS locales + Catálogo embebido en la APK**. Cero dependencias externas adicionales, pero cualquier evento puntual no publicado en RSS requiere actualizar la app.
  - **Opción C:** **Hoja de Google Sheets pública en solo lectura (CSV/JSON) como fuente curada**. Muy cómoda para editar desde el móvil, aunque depende de los límites de disponibilidad/formato de Google Sheets frente a un JSON estático cacheable.

- **D5 · Widget contextual del tiempo (Open-Meteo sin API key) en la Home:**
  - **Opción A `(Recomendada)`:** **Sí, chip ligero de tiempo + recomendación inteligente** (ej. *"22° despejado · Ideal para tardeo o senda por el Tajo"*), con degradación silenciosa si no hay red.
  - **Opción B:** **No incluir tiempo en el relanzamiento** y centrar la Home exclusivamente en tarjetas de planes y filtros manuales.

- **D6 · Audio-guías actuales mediante TTS del dispositivo:**
  - **Opción A `(Recomendada)`:** **Mantenerlas como botón secundario discreto** dentro de la ficha de rutas/monumentos y noticias largas ("Escúchalo mientras caminas"), sin ocupar protagonismo en la Home.
  - **Opción B:** **Eliminar las audio-guías TTS** de las pantallas de rutas para simplificar la interfaz y centrarse solo en texto visual breve.

- **D7 · Servicios locales en la pestaña de apoyo (`Actualidad y Servicios`):**
  - **Opción A `(Recomendada)`:** **Tarjeta compacta de "Utilidades Talavera"** con accesos directos verificados (farmacias de guardia, autobuses urbanos/estación, agenda municipal oficial, teléfonos de interés y Buzón para proponer planes).
  - **Opción B:** **Solo noticias RSS + Buzón de sugerencias**, dejando fuera enlaces externos de servicios ciudadanos.
