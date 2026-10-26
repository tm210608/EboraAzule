# PLAN: Guía Interactiva y Mapa de Talavera y su Comarca + Lectura Completa de Noticias

**SPEC de referencia:** [`docs/features/04-rutas-escaner-y-pasaporte-ceramico/SPEC.md`](SPEC.md)  
**Versión de la spec revisada:** 2026-10-16 (v2 — Guía Ciudad/Comarca y Lectura de Noticias)  
**Estado:** Aprobado

## Contexto técnico verificado

| Componente o archivo existente | Ruta verificada | Responsabilidad y uso previsto |
| --- | --- | --- |
| `PuntoInteres.kt` | `app/src/main/java/com/talaveracity/app/domain/model/PuntoInteres.kt` | Se ampliará con los destinos clave de la Comarca (*Embalse de Cazalegas*, *Castillo de Oropesa*, *Sierra de San Vicente - El Piélago*, *Vía Verde de la Jara*) y zona (`TALAVERA` vs `COMARCA`). |
| `ExplorationScreen.kt` y `ExplorationViewModel.kt` | `ui/screens/` y `ui/viewmodel/` | Se desbloqueará el mapa sin exigir `ACCESS_FINE_LOCATION`, se añadirán chips de filtro (*Todo*, *Talavera*, *Comarca*) y voz real con `TextToSpeech`. |
| `EventDetailScreen.kt` y `EventDetailViewModel.kt` | `ui/screens/` y `ui/viewmodel/` | Se enriquecerá para mostrar el medio de comunicación (`sourceName`), abrir el artículo original (`sourceUrl`) en el navegador y compartir la noticia. |

## Solución propuesta

1. **Ampliación de `PuntoInteres` a Talavera y Comarca:**
   - Añadir enum `ZonaGuia` (`TODAS`, `TALAVERA_CIUDAD`, `COMARCA_TIERRAS`) y los nuevos puntos de la comarca con sus coordenadas reales, municipio, descripción y guion para `TextToSpeech`.
2. **Desbloqueo de `ExplorationScreen` y Voz Real (`TextToSpeech`):**
   - Permitir ver siempre el mapa y las tarjetas de lugares tanto con ubicación aproximada/exacta como sin permiso GPS.
   - Integrar `android.speech.tts.TextToSpeech` en español con liberación en `DisposableEffect`.
3. **Mejora de `EventDetailScreen` para Lectura Diaria de Noticias:**
   - Mostrar chip con el nombre del diario (`sourceName`) y categoría (`Talavera` / `Comarca`).
   - Añadir botón principal **"Leer noticia completa en [Medio]"** que abra `sourceUrl` de forma segura en el navegador o Custom Tab, y botón **"Compartir"** (`Intent.ACTION_SEND`).

## Módulos y componentes afectados

| Componente o ruta (`com.talaveracity.app.*`) | Acción | Cambio y responsabilidad | Requisito relacionado |
| --- | --- | --- | --- |
| `domain/model/PuntoInteres.kt` | Modificar | Añadir enclaves de la Comarca, municipio y `ZonaGuia`. | RF-01 |
| `ui/viewmodel/ExplorationViewModel.kt` | Modificar | Añadir filtrado por `ZonaGuia` (*Todo*, *Talavera*, *Comarca*). | RF-01, RF-02 |
| `ui/screens/ExplorationScreen.kt` | Modificar | Eliminar bloqueo por permiso GPS, añadir filtros y `TextToSpeech`. | RF-01, RF-02 |
| `ui/screens/EventDetailScreen.kt` | Modificar | Añadir apertura de noticia original (`sourceUrl`) y botón de compartir. | RF-03 |

## Estrategia de validación

| Criterio | Método y test existente o propuesto | Entorno y datos necesarios | Evidencia prevista |
| --- | --- | --- | --- |
| **CA-01** | Test unitario `ExplorationViewModelTest` | Filtrar por `ZonaGuia.COMARCA_TIERRAS` | Lista filtrada con Cazalegas, Oropesa, Vía Verde de la Jara y Piélago |
| **CA-02** | Compilación y test de `EventDetailScreen` / `EventDetailViewModel` | Noticia con `sourceUrl` y `sourceName` | Botones de lectura web y compartir operativos |

## Orden de implementación

1. **Etapa 1:** Ampliar `PuntoInteres.kt` con los destinos de la Comarca y `ZonaGuia`.
2. **Etapa 2:** Actualizar `ExplorationViewModel.kt` y `ExplorationScreen.kt` (sin bloqueo GPS + filtros Ciudad/Comarca + `TextToSpeech`).
3. **Etapa 3:** Actualizar `EventDetailScreen.kt` con apertura del artículo original y acción de compartir.
4. **Etapa 4:** Verificar con `ExplorationViewModelTest` y `.\gradlew.bat :app:testDebugUnitTest`.

## Riesgos y decisiones pendientes

- **Decisiones pendientes:** Ninguna.
