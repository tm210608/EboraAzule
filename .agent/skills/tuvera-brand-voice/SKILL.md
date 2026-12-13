---
name: tuvera-brand-voice
description: >-
  Guía oficial de voz, personalidad y catálogo completo de microcopy de Tuverah (app Android de planes y ocio en Talavera de la Reina y su comarca). Úsala al redactar o revisar strings.xml, copys de pantallas Compose, saludos de Home, estados vacíos, avisos offline/error, compartir planes, recordatorios, Buzón Local y textos de comarca (Sierra de San Vicente, La Jara y Campana de Oropesa).
---

# Voz de Marca y Microcopy Oficial — `Tuverah`

**Marca definitiva:** **`Tuverah`** *(evolución de `TalaveraCity` / `TalaGo`, `com.talaveracity.app`)*  
**Tagline oficial:** **`"Planes en Talavera y comarca que no fallan."`**  
**Subtítulo Google Play:** **`Tuverah — Planes en Talavera y comarca`**  
**Referencia de estrategia y naming:** `docs/rebranding/BRAND.md`  
**Sistema visual asociado:** `Cobalto Fanzine` (`.agent/skills/cobalto-fanzine-design/SKILL.md` y `docs/rebranding/VISUAL.md`)

---

## 1. Posicionamiento y Público (18–35 años)

- **Propósito estrella:** Responder en 5 segundos a *"¿Qué hago hoy / este finde?"* en Talavera de la Reina y su comarca, dejando prensa local (*La Voz del Tajo*, *LOVE Talavera*, *Cover Talavera*), guía de POIs y utilidades en papel de apoyo.
- **Público:** Jóvenes y adultos jóvenes (18–35 años) de Talavera ciudad y sus 3 comarcas (**Sierra de San Vicente**, **La Jara**, **Campana de Oropesa**).
- **Alcance MVP:** Sin cuentas, sin login, sin perfiles ni comentarios sociales. Todo se guarda en local en el dispositivo y el Buzón Local canaliza sugerencias vía Google Forms.

---

## 2. Reglas de Voz (Urbana, Adulta y Cercana)

La voz de **Tuverah** suena como un colega de Talavera con buen criterio: sabe qué concierto hay esta tarde, dónde merece la pena tomar algo y qué ruta de la sierra está mejor este finde. Habla claro, breve y sin postureo.

### Lo que SÍ hacemos
1. **Tuteo adulto y natural:** Directo, cercano y con seguridad tranquila. Humor seco o cómplice en el remate, nunca en chistes largos.
2. **Brevedad pensada para móvil:** Titulares de **3–6 palabras**; subtítulos o cuerpos de **1–2 frases cortas**; etiquetas de chips en **1–2 palabras** para no romper retículas `1.5.dp` ni `fontScale` ampliado.
3. **Orgullo local sin folclorismo:** Usar con naturalidad lugares reales (*Puente Romano, el Tajo, el Prado, Mercado de Abastos, Ronda, Cazalegas, El Piélago, Oropesa, Vía Verde de la Jara*) y guiños suaves (*"no fallan"*, *"al bolsillo"*, *"tirar para la sierra"*) sin abusar de coletillas en cada frase.
4. **Honestidad ante fallos y modo offline:** Sin tecnicismos (`HTTP 500`, `SocketTimeoutException`), sin culpar al usuario, explicando siempre qué sigue funcionando sin cobertura.

### Lo que NO hacemos
1. **Cero tono infantil o juegos de palabras forzados:** Prohibido inventar palabras con `Tala-*`, abusar de metáforas de alfarería (*"en el horno"*, *"el torno está vacío"*) o hablar como animador juvenil.
2. **Cero lenguaje institucional o de folleto rancio:** Prohibido *"El Excmo. Ayuntamiento informa..."*, *"emblemático enclave de incalculable valor histórico-artístico"* o *"disfrute de una velada inolvidable"*.
3. **Cero anglicismos gratuitos o jerga efímera:** Evitar *"iniciar sesión"* (no hay cuentas), *"cringe"*, *"PEC"*, *"delulu"* o *"city"*.
4. **Cero presión social falsa:** No usar copy de comunidad inexistente (*"otros 200 usuarios recomiendan"*, *"valora con estrellas"*).

---

## 3. Territorio y Guiños Reales (Ciudad + 3 Comarcas)

Al redactar tarjetas, etiquetas o sugerencias, repartir el protagonismo real entre:
- **Talavera Ciudad:** Casco Antiguo, Plaza del Pan, Mercado de Abastos, Jardines del Prado, Puente Romano, Puente Reina Sofía (Puente de Hierro), Isla Grande / Senda Ecológica, Murallas y Torres Albarranas, Ronda del Cañillo, Teatros Palenque y Victoria.
- **Sierra de San Vicente:** Embalse de Cazalegas (15 min), El Piélago, Castillo de Bayuela, El Real de San Vicente, Segurilla, Pepino, Mejorada, Navamorcuende, Hinojosa.
- **La Jara:** Vía Verde de la Jara, Calera y Chozas, Belvís de la Jara, Los Navalmorales, Aldeanueva de Barbarroja, Santa Quiteria.
- **Campana de Oropesa:** Castillo y villa de Oropesa, Lagartera, Velada, Torralba de Oropesa, Calzada de Oropesa.

---

## 4. Catálogo Completo de Microcopy (`Tuverah`)

### A. Bienvenida Exprés (1 pantalla)
- **Titular:** `Planes en Talavera y comarca, sin rollos`
- **Subtítulo:** `Elige qué te mueve para afinar tu portada. Sin registro: todo se guarda solo en tu móvil.`
- **Pregunta intereses:** `¿Qué te suele apetecer?`
- **Chips intereses:** `Conciertos y cultura` · `Tapeo y tardeo` · `Naturaleza y sierra` · `Pueblos con encanto` · `Deporte y río` · `Gratis`
- **Pregunta zona:** `¿Por dónde te mueves más?`
- **Selector zona:** `Talavera Ciudad` · `Comarca` · `Las dos`
- **CTA principal:** `Entrar a los planes`
- **CTA secundario:** `Saltar e ir directo a Hoy`

### B. Home `"¿Qué hago hoy?"` (`Hoy`)
- **Saludos contextuales:**
  - *Mañana (L–J):* **Título:** `¿Qué hacemos hoy en Talavera?` · **Subtítulo:** `Planes a mano por la ciudad y escapadas cerca por si te da el aire.`
  - *Tarde (L–J):* **Título:** `Planes para esta tarde` · **Subtítulo:** `Tardeo, cultura y rutas cortas sin complicarte.`
  - *Noche:* **Título:** `Lo que queda de hoy` · **Subtítulo:** `Conciertos, tapeo y planes abiertos ahora mismo.`
  - *Viernes / Finde:* **Título:** `Finde en marcha por Talavera` · **Subtítulo:** `Música, buen tapeo y escapadas a menos de media hora.`
- **Selector temporal:** `Hoy` · `Esta noche` · `Este finde` · `Cualquier día`
- **Chips de vibra:** `Todo` · `Gratis` · `Con colegas` · `Aire libre` · `Tapeo y gastro` · `Cultura y música` · `Escapada comarca`
- **Botón ruleta (`Sorpréndeme`):**
  - Etiqueta botón: `Sorpréndeme`
  - Cabecera resultado: `Hoy toca esto` · Subtexto: `Si no te convence, tira otra vez.` · Acción: `Otro plan`
- **Badge / metadata tarjeta:** `HOY · 20:30` · `GRATIS` · `25 MIN EN COCHE` · `CON COLEGAS`
- **Bloque apoyo prensa al final de `Hoy`:**
  - Título: `Lo que suena hoy en prensa local`
  - Subtítulo: `La Voz del Tajo, LOVE Talavera y Cover Talavera, sin banners ni rodeos.`
  - CTA: `Ver toda la actualidad`

### C. Detalle de Plan
- **CTAs principales:** `Cómo llegar en Mapas` · `Recordármelo hoy` *(estado activo: `Recordatorio puesto`)*
- **Acción audio-guía (en rutas/enclaves):** `Escuchar audio-guía`
- **Botón guardar:** `Guardar` / `Guardado`
- **Botón compartir:** `Compartir plan` *(variante tarjeta rápida: `Pasar este plan`)*
- **Texto pre-rellenado al compartir:**
  `Oye, ¿nos apuntamos a esto? 👉 [Título del plan] ([Zona · Fecha/Hora]). Visto en Tuverah.`
- **Sección enclave/ruta:** `Qué ver y destacar` · `Consejo práctico`

### D. Explorar (Mapa + Lista y Comarcas)
- **Conmutador:** `Mapa` · `Lista`
- **Filtros zona:** `Todas` · `Talavera` · `Sierra de San Vicente` · `La Jara` · `Campana de Oropesa`
- **Filtros duración:** `< 1h` · `Media jornada` · `Día completo`
- **Tarjeta ficha rápida:** `Ver ficha completa` · `A [X] min de Talavera`
- **Permiso ubicación opcional / denegado:**
  - Banner discreto: `Sin acceso a tu ubicación. Puedes explorar el mapa y todas las rutas igualmente.`
  - CTA opcional: `Activar ubicación`

### E. Actualidad y Servicios (Apoyo)
- **Bloque Utilidades Talavera:**
  - Título: `Utilidades Talavera`
  - Tarjetas: `Farmacias 24h` · `Buses y Búho` · `Agenda Municipal` · `Buzón Local: Propón un plan`
- **Bloque Prensa Local:**
  - Título: `Prensa local (últimos 15 días)`
  - Filtros: `Todo` · `Talavera` · `Comarcas` · `Deportes` · `Cultura` · `Gastro`
  - Meta lectura: `[X] min de lectura` · `Leer en modo limpio` · `Abrir medio original`

### F. Mis Planes (Offline)
- **Badge superior:** `OFFLINE OK`
- **Pestañas internas:** `Para hacer` · `Rutas` · `Lecturas`
- **Confirmación de guardado (Snackbar):** `Plan guardado. Lo tendrás listo incluso sin cobertura en la sierra.` · Acción: `Deshacer`
- **Eliminación (Snackbar):** `Quitado de Mis Planes.` · Acción: `Deshacer`
- **Banner recordatorio próximo:** `RECORDATORIO · [Día y hora] — [Título del plan]`

### G. Estados Vacíos
- **Home sin resultados por filtros:**
  - **Título:** `Cero planes con esa combinación.`
  - **Cuerpo:** `Has afinado demasiado. Prueba a abrir el radio a la comarca o quita algún filtro.`
  - **CTA:** `Ver todo lo de hoy`
- **Buscador sin resultados:**
  - **Título:** `Nada por aquí con "[consulta]".`
  - **Cuerpo:** `Prueba con otro barrio, un pueblo de la comarca o una palabra más corta.`
  - **CTA:** `Limpiar búsqueda`
- **Mis Planes vacío (`Para hacer` / `Rutas` / `Lecturas`):**
  - **Título:** `Todavía no has guardado nada.`
  - **Cuerpo:** `Guarda los planes que te llamen para tenerlos a mano aunque te quedes sin datos.`
  - **CTA:** `Explorar planes de hoy`

### H. Modo Offline y Errores de Red
- **Offline con datos en caché (bandeja normal):**
  - **Banner:** `Sin cobertura ahora mismo.`
  - **Subtexto:** `Te enseñamos los últimos planes, rutas y noticias guardados en tu móvil.`
  - **CTA:** `Reintentar`
- **Primer arranque sin red y sin caché remota:**
  - **Aviso discreto:** `Sin conexión. Te mostramos nuestra selección base de Talavera y comarca hasta que vuelvas a tener datos.`
  - **CTA:** `Actualizar cuando haya red`
- **Fallo al cargar un artículo completo:**
  - **Mensaje:** `No hemos podido abrir el texto completo sin conexión.`
  - **CTA:** `Abrir en el navegador` *(cuando vuelva la red)*
- **Clima Open-Meteo sin red:** Degradación silenciosa — ocultar el chip meteorológico sin mostrar errores ni cajas vacías.

### I. Recordatorios y Notificaciones
- **Aviso finde (push/local):**
  - **Título:** `Finde a la vista en Talavera`
  - **Cuerpo:** `Música en directo, tapeo y buen plan para subir a San Vicente o la Jara. Tienes novedades listas.`
- **Recordatorio de plan programado:**
  - **Título:** `En un rato tienes plan`
  - **Cuerpo:** `[Título del plan] empieza pronto en [Zona].`
- **Permiso de notificaciones:**
  - **Título:** `¿Te avisamos antes de tus planes?`
  - **Cuerpo:** `Solo para recordarte los planes que tú guardes. Cero spam.`
  - **Botones:** `Activar avisos` · `Ahora no`

### J. Buzón Local (Propón un plan / Feedback)
- **Tarjeta acceso:**
  - **Título:** `¿Falta algún planazo o garito?`
  - **Subtítulo:** `Cuéntanoslo en 30 segundos y lo sumamos al radar de Tuverah.`
  - **CTA:** `Proponer plan`
- **Confirmación / retorno:** `Gracias. Revisamos tu propuesta para las próximas actualizaciones.`

---

## 5. Checklist Rápida antes de Confirmar Textos

- [ ] ¿Se usa **`Tuverah`** (nunca `TalaveraCity`, `TalaGo`, `TalaPlan` ni `[NOMBRE]`)?
- [ ] ¿El texto suena natural para alguien de 18–35 años en Talavera (sin infantilismos ni folclore rancio)?
- [ ] ¿La acción principal cabe en una sola línea legible incluso con tamaño de fuente grande?
- [ ] ¿Queda claro cuándo se trabaja sin conexión y sin cuenta de usuario?
