# PLAN: Sistema de Diseño Material 3 Expressive y Barra Flotante de Navegación (3 Secciones)

**SPEC de referencia:** [`docs/features/02-sistema-diseno-m3-expressive/SPEC.md`](SPEC.md)  
**Versión de la spec revisada:** 2026-10-16 (v2 — 3 Secciones Informativas)  
**Estado:** Aprobado

## Contexto técnico verificado

| Componente o archivo existente | Ruta verificada | Responsabilidad y uso previsto |
| --- | --- | --- |
| `Color.kt`, `Theme.kt`, `Typography.kt` | `app/src/main/java/com/talaveracity/app/ui/theme/` | Archivos de tema base que se actualizarán a Material 3 Expressive. |
| `NavGraph.kt` y `Routes.kt` | `app/src/main/java/com/talaveracity/app/navigation/` | Grafo de Navigation 3 donde se integrará el shell de la barra flotante. |

## Solución propuesta

1. **Paleta "Cobalto & Tajo" (`Color.kt` y `Theme.kt`):**
   - Definir tonos expresivos (`CobaltoElectrico`, `AmarilloAlfarero`, `TerracotaCoral`, `VerdeTajoMenta`) y contenedores tonales (`surfaceContainerLowest` a `surfaceContainerHighest`), con `dynamicColor: Boolean = false` por defecto.
2. **Formas Expresivas (`Shapes.kt`) y Movimiento (`ExpressiveMotion.kt`):**
   - Crear `Shapes.kt` (`extraSmall = 8.dp` a `extraLarge = 32.dp` + `ExpressiveCardShape`) y `ExpressiveMotion.kt` con resortes `spring`.
3. **Barra Flotante de 3 Secciones (`FloatingExpressiveNavBar.kt`):**
   - Crear el componente en `ui/components/FloatingExpressiveNavBar.kt` con 3 destinos:
     - `HOY` (`Route.CulturalEvents` — Noticias y Agenda)
     - `MAPA` (`Route.Exploration` — Mapa de Talavera y Comarca)
     - `GUARDADOS` (`Route.SavedNews` o filtro directo de guardados)

## Módulos y componentes afectados

| Componente o ruta (`com.talaveracity.app.*`) | Acción | Cambio y responsabilidad | Requisito relacionado |
| --- | --- | --- | --- |
| `ui/theme/Color.kt`, `Theme.kt`, `Typography.kt` | Modificar | Paleta vibrante, `dynamicColor = false` y 15 estilos tipográficos. | RF-01, RF-02 |
| `ui/theme/Shapes.kt` y `ui/theme/ExpressiveMotion.kt` | Crear | Formas expresivas y físicas `spring`. | RF-02, RF-03 |
| `ui/components/FloatingExpressiveNavBar.kt` | Crear | Barra flotante M3 Expressive de 3 pestañas con `@Preview`. | RF-04 |
| `navigation/NavGraph.kt` | Modificar | Integrar barra flotante compartida. | RF-04 |

## Estrategia de validación

| Criterio | Método y test existente o propuesto | Entorno y datos necesarios | Evidencia prevista |
| --- | --- | --- | --- |
| **CA-01** | Compilación y `@Preview` de `TalaveraCityTheme` | Previews Light/Dark | `dynamicColor = false` activo |
| **CA-02** | `.\gradlew.bat :app:compileDebugKotlin` | Compilador Kotlin | `Shapes`, `Typography` y `ExpressiveMotion` compilados |
| **CA-03** | Compilación y Preview de `FloatingExpressiveNavBar` | 3 pestañas (*Hoy*, *Mapa*, *Guardados*) | Sin referencias a escáner ni colección |

## Orden de implementación

1. **Etapa 1:** Crear `Shapes.kt`, `ExpressiveMotion.kt` y actualizar `Color.kt`, `Typography.kt` y `Theme.kt`.
2. **Etapa 2:** Crear `FloatingExpressiveNavBar.kt` con las 3 secciones informativas y conectarlo en `NavGraph.kt`.
3. **Etapa 3:** Verificar con `.\gradlew.bat :app:compileDebugKotlin`.

## Riesgos y decisiones pendientes

- **Decisiones pendientes:** Ninguna.
