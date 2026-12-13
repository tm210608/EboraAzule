---
name: cobalto-fanzine-design
description: >-
  Sistema de diseño oficial del rebranding ("Cobalto Fanzine" — Dirección 2 elegida por el cliente) para la app Android de planes y ocio en Talavera de la Reina y su comarca. Úsala al diseñar o refactorizar temas Compose, tokens de color, tipografías Google Fonts, formas, bordes manganeso 1.5.dp, barra flotante de 4 pestañas y pantallas Jetpack Compose Material 3 Expressive. Sustituye a `material3-expressive-talavera` para el rebranding.
---

# Sistema de Diseño `Cobalto Fanzine` (Material 3 Expressive + Cerámica Gráfica)

> **Sustitución oficial:** Esta skill **sustituye a `material3-expressive-talavera`** para todo el trabajo del rebranding (`docs/rebranding/VISUAL.md`, Dirección 2 elegida por el cliente). La skill anterior (`material3-expressive-talavera`) se conserva intacta únicamente como referencia histórica y **no debe borrarse ni editarse**.

**Referencia visual autoritativa:**
- Especificación de dirección elegida y notas técnicas: `docs/rebranding/VISUAL.md`
- Icono oficial elegido: `docs/rebranding/assets/logo_dir2_cobalto_fanzine.jpg`
- Captura de referencia Home (StitchMCP `612a1571a3b44ac3a0ae536016168e3a`): `docs/rebranding/assets/home_dir2_cobalto_fanzine.png`

---

## 1. Esencia Visual y Público Objetivo

- **Público:** Jóvenes y adultos jóvenes (18–35 años) de Talavera de la Reina y sus tres comarcas (*Sierra de San Vicente*, *La Jara*, *Campana de Oropesa*).
- **Personalidad híbrida:** Fanzine cultural urbano + cartel de ocio joven + cerámica talaverana contemporánea (papel piedra mate, cobalto ultramar, amarillo esmalte, verde cobre y juntas nítidas en tinta manganeso de `1.5.dp`).
- **Marca oficial:** Usar **`Tuverah`** centralizado en recursos de texto (`strings.xml`), junto con el monograma cerámico `T` basado en `logo_dir2_cobalto_fanzine.jpg`. (En los mockups de Stitch previos al cierre de naming figuraba el marcador provisional `TALAVERA HOY`).

---

## 2. Tokens de Color Exactos (Light & Dark)

### Modo Claro — *Papel Piedra & Junta Manganeso*
- `primary`: `#163CE0` (*Cobalto Ultramar*) · `onPrimary`: `#FFFFFF`
- `primaryContainer`: `#DBE4FF` (*Azul Cartel*) · `onPrimaryContainer`: `#071654`
- `secondary`: `#141414` (*Tinta Manganeso*) · `onSecondary`: `#F4F1EA`
- `secondaryContainer`: `#E4DDD0` (*Piedra Arena*) · `onSecondaryContainer`: `#141414`
- `tertiary`: `#0F766E` (*Verde Cobre Fanzine*) · `onTertiary`: `#FFFFFF`
- `tertiaryContainer`: `#CCFBF1` (*Menta Vidriada*) · `onTertiaryContainer`: `#042F2E`
- `background` / `surface`: `#F4F1EA` (*Papel Piedra*)
- `surfaceContainerLowest`: `#FFFFFF` (*Blanco Cartel* — tarjetas principales)
- `surfaceContainerLow`: `#ECE7DC` (*Yeso Suave* — bloques secundarios)
- `surfaceContainer`: `#E4DDD0` (*Piedra Arena* — buscadores/contenedores)
- `onSurface` / `onBackground`: `#141414` (*Tinta Manganeso*)
- `onSurfaceVariant`: `#4B4740` (*Grafito Urbano*)
- `outline`: `#141414` (*Junta Azulejo* `1.5.dp`) · `outlineVariant`: `#C9C0B0`
- **Token semántico extra (`Amarillo Esmalte`):** `#FACC15` con tinta obligatoria `#141414` (badges `"HOY"`, `"GRATIS"`, sellos de hora).

### Modo Oscuro — *Asfalto Nocturno & Cobalto Eléctrico*
- `primary`: `#7CA1FF` (*Cobalto Eléctrico*) · `onPrimary`: `#081952`
- `primaryContainer`: `#10286E` · `onPrimaryContainer`: `#DBE4FF`
- `secondary`: `#FACC15` (*Amarillo Esmalte*) · `onSecondary`: `#141414`
- `secondaryContainer`: `#2A2A37` · `onSecondaryContainer`: `#F4F1EA`
- `tertiary`: `#34D399` (*Verde Cobre Vivo*) · `onTertiary`: `#03261B`
- `tertiaryContainer`: `#0C3B2E` · `onTertiaryContainer`: `#CCFBF1`
- `background` / `surface`: `#101014` (*Asfalto Manganeso*)
- `surfaceContainerLowest`: `#09090C`
- `surfaceContainerLow`: `#18181F` (*Bloque Oscuro* — tarjetas)
- `surfaceContainer`: `#20202A` (*Pizarra Azulejo*)
- `surfaceContainerHigh`: `#2A2A37` (*Azulejo Grafito* — barra inferior y sheets)
- `onSurface` / `onBackground`: `#F4F1EA` (*Papel Piedra*)
- `onSurfaceVariant`: `#B3AEA5` (*Ceniza Clara*)
- `outline`: `#4A4A5E` (*Junta Grafito* `1.5.dp`) · `outlineVariant`: `#343444`

> **Regla:** `dynamicColor = false` por defecto para preservar la identidad `Cobalto Fanzine`. Prohibido usar hexadecimales dispersos en pantallas; todo pasa por `MaterialTheme.colorScheme` o tokens semánticos dedicados en `ui/theme/Color.kt`.

---

## 3. Tipografía (Google Fonts + Fallback Offline)

1. **Display y Titulares (`display*`, `headline*`):** **`Space Grotesk`** (`700 Bold`, tracking `-0.03em`).
2. **Cuerpo, UI y Controles (`title*`, `body*`, `label*`):** **`DM Sans`** (`400 Regular`, `500 Medium`, `700 Bold`).
3. **Sellos, Horarios y Etiquetas Ticket (`MonoTagStyle`):** **`Space Mono`** (`700 Bold`, mayúsculas, tracking `0.06em`, p. ej. `[VIERNES · 22:00]`, `25 MIN EN COCHE`).
4. **Respaldo offline:** Configurar mediante `androidx.compose.ui.text.googlefonts` con fallback explícito a `FontFamily.SansSerif` (`Space Grotesk` / `DM Sans`) y `FontFamily.Monospace` (`Space Mono`) en caso de primer arranque sin red.

---

## 4. Sistema de Formas y Bordes Cerámicos (`1.5.dp`)

- **Escala `Shapes` (`Shapes.kt`):**
  - `extraSmall`: `RoundedCornerShape(6.dp)`
  - `small`: `RoundedCornerShape(8.dp)` — etiquetas sello y badges tipo ticket
  - `medium`: `RoundedCornerShape(16.dp)` — tarjetas Bento, tarjetas de planes, fichas compactas
  - `large`: `RoundedCornerShape(24.dp)` — bottom sheets y barra de navegación flotante
  - `extraLarge`: `RoundedCornerShape(28.dp)` — diálogos/contenedores hero ampliados
  - `PillShape`: `RoundedCornerShape(9999.dp)` — chips de filtro, selector temporal, CTAs principales
- **Juntas de azulejo (`1.5.dp`):**
  - Las tarjetas destacadas, chips seleccionados/delimitados y badges clave usan `BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)` con elevación plana (`0.dp`–`2.dp`), sustituyendo sombras grises difusas.
- **Trama cerámica de fondo:**
  - Retícula modular muy sutil en `outlineVariant` al `18%–25%` de opacidad únicamente sobre el lienzo `background` (opcional en cabecera/portada, nunca sobre fotografías ni compitiendo con texto).

---

## 5. Patrones de Componentes Clave

1. **TopBar (`64.dp`, sin avatar ni login):**
   - Izquierda: icono/monograma `logo_dir2_cobalto_fanzine` + wordmark **`Tuverah`** (en `Hoy`, pulsar el logo restablece filtros y scroll).
   - Derecha: únicamente acciones locales sin cuenta (búsqueda, conmutador de tema o acceso directo al **Buzón Local**), con áreas táctiles de `48.dp` y divisor inferior `1.dp`–`1.5.dp`.
   - **Prohibido** incluir avatares de usuario, login o iconos de perfil (alcance MVP sin cuentas).
2. **Floating Expressive Bottom Bar (`Scaffold.bottomBar`, 4 pestañas):**
   - Etiquetas definitivas: **`Hoy`** · **`Explorar`** · **`Actualidad y Servicios`** · **`Mis Planes`**.
   - Contenedor oscuro flotante (`#141414` en claro / `#2A2A37` en oscuro con borde `1.5.dp`), cápsula activa en `primary` (`#163CE0` / `#7CA1FF`) y animación `spring`.
   - Siempre anclada en `Scaffold(bottomBar = ...)` respetando `innerPadding` y `WindowInsets.navigationBars` (corrigiendo el artefacto del render largo de Stitch donde salía a media altura).
3. **Selector Temporal + Vibra + Botón "Sorpréndeme":**
   - Píldoras de momento (`Hoy`, `Esta noche`, `Este finde`, `Cualquier día`) + chips de vibra (`Todo`, `Gratis`, `Con colegas`, `Aire libre`, `Tapeo y gastro`, `Cultura y música`, `Escapada comarca`) + botón píldora destacado en `#FACC15` (tinta `#141414`) para ruleta aleatoria.
4. **Tarjetas Bento 2x1 y Lista de Planes:**
   - Hero Bento `16.dp` con borde `1.5.dp`, fotografía limpia, pegatina superior en `Space Mono` (`#FACC15` o `#163CE0`) y acciones directas (`Guardar`, `Ver plan`).
   - Rejilla 2 columnas para escapadas comarcales (`25 MIN EN COCHE`) y planes rápidos.
5. **Sección de Apoyo (Prensa y Servicios):**
   - Compacta y claramente diferenciada (superficie `surfaceContainerLow` `#ECE7DC` / `#18181F` con borde `1.5.dp`), integrando prensa local (*La Voz del Tajo*, *LOVE Talavera*, *Cover Talavera*) y utilidades ciudadanas (*Farmacias 24h*, *Búho/Bus*, *Buzón Local*).

---

## 6. Reglas Compose, Motion, Edge-to-Edge y Do/Don't

- **Arquitectura Compose:** Archivos `< 400` líneas; separación `*Screen` (`hiltViewModel()`, `collectAsStateWithLifecycle()`) + `*Content` (stateless con `@Immutable UiState` y `@Preview` Light/Dark).
- **Edge-to-Edge:** `enableEdgeToEdge()`, uso correcto de `Scaffold` `innerPadding`, `consumeWindowInsets(innerPadding)` y `WindowInsets.safeDrawing` / `imePadding()` en el Buzón.
- **Física `spring`:** `spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)` al cambiar filtros, alternar Mapa/Lista o guardar planes.
- **Accesibilidad:** Áreas táctiles mínimas `48.dp`, contraste mínimo WCAG AA (4.5:1) y texto legible ante `fontScale` aumentado (sin alturas fijas que corten botones).

### Do / Don't
- **DO:** Usa juntas `1.5.dp` (`outline`), papel piedra `#F4F1EA` / asfalto `#101014`, amarillo `#FACC15` con texto `#141414` y jerarquía `Planes primero, prensa y servicios en apoyo`.
- **DO:** Incluye el icono de logo elegido (`logo_dir2_cobalto_fanzine.jpg`) en `Bienvenida`, `TopBar` y `Splash` manteniendo coherencia cromática.
- **DON'T:** No añadas avatares, botones de "Iniciar sesión", estrellas de valoración ni funciones sociales en el MVP.
- **DON'T:** No uses sombras pesadas difusas ni degradados corporativos azul-grisáceos; evita clichés turísticos antiguos o fuentes genéricas sin contraste tipográfico.
- **DON'T:** No superpongas la `bottomBar` dentro de un `LazyColumn` sin reservar `innerPadding`.
