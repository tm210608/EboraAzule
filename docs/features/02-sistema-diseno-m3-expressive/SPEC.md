# SPEC: Sistema de Diseño Material 3 Expressive y Barra Flotante de Navegación (3 Secciones)

**Estado:** Aprobada

## Qué construimos y para quién

Para un uso personal diario ágil, moderno, juvenil e intuitivo en **TalaveraCity**, un sistema de diseño **Material 3 Expressive** con paleta vibrante inspirada en Talavera y el río Tajo, formas orgánicas/asimétricas, físicas de resorte (`spring`) y una **Barra de Navegación Flotante (`FloatingExpressiveNavBar`)** de 3 secciones directas (**🗞️ Hoy / Noticias**, **🗺️ Mapa y Comarca**, **🔖 Guardados**).

## Situación actual

1. **Identidad de color anulada:** `Theme.kt` tiene `dynamicColor = true` por defecto, lo que en Android 12+ ignora la paleta de Talavera.
2. **Sin sistema de formas (`Shapes`) ni movimiento (`Motion`):** `MaterialTheme` no define `shapes` personalizados ni tokens de física `spring(...)`.
3. **Barra inferior acoplada y con botones de cerámica obsoletos:** La `NavigationBar` actual vive solo dentro de `CulturalEventsScreen` e incluye botones de "Escanear" y "Colección" que ya no aplican al nuevo enfoque informativo de ciudad y comarca.

## Dentro del alcance

- **RF-01: Paleta "Cobalto & Tajo" M3 Expressive:** Definir esquemas de color claro y oscuro vibrantes (*Cobalto Eléctrico*, *Amarillo Alfarero Solar*, *Terracota Coral*, *Verde Tajo Menta* y contenedores tonales `surfaceContainer*`), desactivando `dynamicColor` por defecto.
- **RF-02: Sistema de Formas Expresivas (`Shapes.kt`) y Tipografía Editorial:** Incorporar escala de formas M3 Expressive (`28.dp` / `32.dp`, recortes asimétricos y píldoras) y completar los 15 estilos de `Typography` para facilitar la lectura diaria de noticias.
- **RF-03: Tokens de Física de Resortes (`ExpressiveMotion`):** Especificaciones `spring` para rebotes táctiles en tarjetas de noticias, chips de categoría y barra de navegación.
- **RF-04: Barra Flotante de 3 Secciones (`FloatingExpressiveNavBar`):** Crear una barra flotante tipo cápsula compartida entre:
  1. **🗞️ Hoy (Noticias y Agenda de Talavera y Comarca)**
  2. **🗺️ Mapa y Guía (Ciudad y Comarca)**
  3. **🔖 Guardados (Tus Noticias y Eventos guardados)**

## Fuera de alcance

- Cualquier acceso o icono relacionado con escáner de cámara o colección de azulejos.

## Flujo de usuario

1. Tras el Splash, el usuario entra directamente al Hub **🗞️ Hoy (Noticias y Agenda)** con la barra flotante visible en la parte inferior.
2. Al pulsar **🗺️ Mapa y Guía** o **🔖 Guardados**, la píldora activa se desplaza con física `spring` y cambia la vista instantáneamente sin duplicar entradas en la pila de navegación.

## Datos y reglas de negocio

- La navegación entre las 3 pestañas principales mantiene siempre **🗞️ Hoy** como raíz de la pila, evitando apilar copias repetidas.

## Comportamiento mobile y casos alternativos

| Situación | Comportamiento esperado |
| --- | --- |
| Carga o acción en curso | Transiciones fluidas con física `spring` a 60/120 fps. |
| Sin datos (estado vacío) | No aplica al sistema de tema base. |
| Entrada inválida | Pulsar repetidamente sobre la pestaña ya activa no recarga ni duplica la pantalla. |
| Error o espera excesiva | No aplica. |
| Sin conexión o conexión interrumpida | Tema, fuentes y navegación funcionan 100% offline. |
| Cancelar o volver atrás | Desde *Mapa* o *Guardados*, pulsar Atrás regresa a *Hoy*; desde *Hoy*, sale de la app. |
| Pasar a segundo plano y regresar | Conserva la sección activa. |
| Recrear la pantalla (rotación / tema) | Adapta colores claro/oscuro instantáneamente. |
| Reabrir después de terminarse el proceso | Inicia directamente en la portada de noticias del día. |
| Permisos | Ningún permiso requerido por el sistema de diseño o navegación. |
| Accesibilidad y Material 3 Expressive | Contraste AA/AAA, áreas táctiles >= `48.dp` y soporte de escalado tipográfico. |

**Puntos de la guía no aplicables y motivo:** Trabajo en segundo plano (No aplica al sistema de diseño).

## Restricciones del pedido

- Estética **Material 3 Expressive** moderna, juvenil e intuitiva sin elementos de escaneo de cerámica.

## Criterios de aceptación

- **CA-01 — RF-01:** Dado un dispositivo Android 12+, cuando se inicia la app con el tema por defecto, entonces se aplica la paleta vibrante de Talavera (`dynamicColor = false`) en modo claro y oscuro.
- **CA-02 — RF-02, RF-03:** Dado `TalaveraCityTheme`, cuando se inspeccionan `MaterialTheme.shapes` y `MaterialTheme.typography`, entonces todos los niveles tipográficos y de forma expresiva están definidos.
- **CA-03 — RF-04:** Dada la barra flotante `FloatingExpressiveNavBar`, cuando se muestra en pantalla, entonces presenta exactamente las 3 secciones (**Hoy**, **Mapa**, **Guardados**) y navega entre ellas sin errores.

## Cómo se comprueba el comportamiento

| Criterio | Condiciones y pasos | Resultado esperado |
| --- | --- | --- |
| CA-01 | Verificar `Theme.kt` y Previews | `dynamicColor = false` por defecto y paleta vibrante activa |
| CA-02 | Compilar `Shapes.kt`, `Typography.kt` y `ExpressiveMotion.kt` | Compilación limpia y aplicación en tarjetas |
| CA-03 | Navegar entre Hoy, Mapa y Guardados | Barra flotante sincronizada con las 3 secciones |

## Decisiones pendientes

- Ninguna.
