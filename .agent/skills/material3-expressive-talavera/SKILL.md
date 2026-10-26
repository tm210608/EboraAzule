---
name: material3-expressive-talavera
description: >-
  Sistema de diseño Material 3 Expressive para TalaveraCity ("Neo-Cerámica Juvenil").
  Úsala al diseñar o refactorizar pantallas Compose, temas, colores, tipografías, formas,
  animaciones spring, barras de navegación flotantes o tarjetas de noticias y agenda.
---

# Material 3 Expressive — Estética Juvenil e Informativa (TalaveraCity)

Esta skill define las reglas de diseño visual e interacción para lograr una aplicación **moderna, juvenil, vibrante e intuitiva** de uso diario basada en **Material 3 Expressive** de Android.

## 1. Los 5 Pilares de Material 3 Expressive en TalaveraCity

### A. Paleta Vibrante y Juvenil ("Cobalto & Tajo")
- **Cobalto Eléctrico (Primary):** Identidad moderna de Talavera (`#0052CC` en claro / `#82B1FF` en oscuro) con contenedores vibrantes (`primaryContainer`).
- **Amarillo Alfarero Solar (Secondary / Accent):** Toque energético para badges de última hora, titulares destacados y filtros activos (`#FFB300` / `#FFD54F`).
- **Terracota Coral (Tertiary):** Calidez para noticias de Comarca, gastronomía y eventos en vivo (`#FF6E40` / `#FF9E80`).
- **Verde Tajo Menta:** Para escapadas por la comarca, naturaleza y estados de sincronización al día (`#00BFA5`).
- **Superficies con Tinte Dinámico:** Uso de `surfaceContainerLowest` a `surfaceContainerHighest` para diferenciar tarjetas editoriales sin bordes pesados.

### B. Sistema de Formas Expresivas (Shape Morphing & Asimetría)
- **Tarjetas Hero y Bento Grid:** Esquinas super-redondeadas (`RoundedCornerShape(28.dp)` y `32.dp`) combinadas con recortes asimétricos (`RoundedCornerShape(topStart = 28.dp, topEnd = 12.dp, bottomEnd = 28.dp, bottomStart = 12.dp)`).
- **Píldoras y Chips de Filtro:** `RoundedCornerShape(50)` para cambiar de sección en 1 toque (*🔥 Todo*, *🏙️ Talavera*, *🌄 Comarca*, *🎭 Agenda*, *🍻 Ocio*, *🔖 Guardados*).

### C. Tipografía Editorial de Lectura Cómoda
- **Titulares de Impacto (`displaySmall`, `headlineLarge`, `titleLarge`):** Pesos `ExtraBold`/`Bold` que permiten escanear las noticias del día en segundos.
- **Metadatos Claros (`labelMedium`, `labelSmall`):** Píldora con el medio de origen (*La Voz del Tajo*, *LOVE Talavera*, *Cover Talavera*), ámbito (*Ciudad* vs *Comarca*) y fecha/hora legible ("Hoy, 11:30").

### D. Física de Movimiento (Spring Physics)
- Animaciones con física de resortes (`spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)`) al cambiar de filtro, guardar una noticia o cambiar de pestaña en la barra flotante.

### E. Componentes Clave M3 Expressive
1. **Floating Expressive Navigation Bar (3 Secciones Directas):**
   - **🗞️ Hoy (Noticias y Agenda)**
   - **🗺️ Mapa (Ciudad y Comarca)**
   - **🔖 Guardados (Lectura Personal)**
2. **Bento Grid de Resumen Diario:** Mosaico superior en la portada con: *Noticia Principal en Portada*, *Última Hora Comarca*, *Planes y Agenda* y *Acceso Rápido a Guardados*.
3. **Tarjetas Editoriales con Fuente y Apertura Web / Lectura Completa:** Imagen de alta calidad extraída del RSS, etiqueta de fuente y botón directo para leer dentro de la app o abrir el artículo original en el navegador.
