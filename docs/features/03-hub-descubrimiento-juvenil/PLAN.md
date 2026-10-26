# PLAN: Motor de Noticias Diarias y Hub Informativo de Talavera de la Reina y su Comarca

**SPEC de referencia:** [`docs/features/03-hub-descubrimiento-juvenil/SPEC.md`](SPEC.md)  
**Versión de la spec revisada:** 2026-10-16 (v2 — Noticias Diarias Ciudad y Comarca)  
**Estado:** Aprobado

## Contexto técnico verificado

| Componente o archivo existente | Ruta verificada | Responsabilidad y uso previsto |
| --- | --- | --- |
| `TalaveraRssParser.kt` | `app/src/main/java/com/talaveracity/app/data/remote/TalaveraRssParser.kt` | Parser XML actual que se ampliará para soportar `<media:content>`, `<content:encoded>`, `<category>`, `<link>`, decodificación HTML y fechas en español. |
| `CulturalRepositoryImpl.kt` | `app/src/main/java/com/talaveracity/app/data/repository/CulturalRepositoryImpl.kt` | Repositorio que consultará en paralelo los feeds reales de *La Voz del Tajo (Talavera y Comarcas)*, *LOVE Talavera* y *Cover Talavera*. |
| `CulturalEvent.kt`, `CachedEventEntity.kt`, `SavedEventEntity.kt` | `domain/model/` y `data/local/` | Modelos a los que se añadirán campos con valores por defecto (`sourceUrl`, `sourceName`, `scopeCategory`, `publishedAtMillis`) para ordenar y abrir artículos originales. |
| `EventsViewModel.kt` | `app/src/main/java/com/talaveracity/app/ui/viewmodel/EventsViewModel.kt` | ViewModel que gestionará el filtrado reactivo (*Todo*, *Talavera*, *Comarca*, *Agenda y Cultura*, *Gastro y Ocio*, *Guardados*), búsqueda y sincronización diaria. |
| `CulturalEventsScreen.kt` | `app/src/main/java/com/talaveracity/app/ui/screens/CulturalEventsScreen.kt` | Se dividirá en `CulturalEventsScreen.kt` (< 350 líneas) y `CulturalEventsComponents.kt` (< 350 líneas). |

## Solución propuesta

1. **Enriquecimiento del Modelo `CulturalEvent` y Entidades Room:**
   - Añadir propiedades con valor por defecto para compatibilidad total:
     - `sourceName: String = "Actualidad Talavera"` (ej. `"La Voz del Tajo"`, `"LOVE Talavera"`, `"Cover Talavera"`)
     - `sourceUrl: String = ""` (URL al artículo completo para abrir en navegador/compartir)
     - `categoryTag: String = "CIUDAD"` (`CIUDAD`, `COMARCA`, `CULTURA`, `OCIO_GASTRO`, `DEPORTES`)
     - `publishedTimestamp: Long = 0L` (para ordenar cronológicamente todas las noticias del día)
2. **Motor Multi-Fuente RSS Paralelo (`CulturalRepositoryImpl` + `TalaveraRssParser`):**
   - Definir las fuentes oficiales verificadas en vivo:
     - `La Voz del Tajo (Talavera)` -> `https://www.lavozdeltajo.com/rss/seccion/53/`
     - `La Voz del Tajo (Comarcas)` -> `https://www.lavozdeltajo.com/rss/seccion/12/`
     - `LOVE Talavera` -> `https://www.lovetalavera.com/feed/`
     - `Cover Talavera` -> `https://www.covertalavera.com/feed/`
   - Ejecutar la descarga en paralelo con `coroutineScope { feeds.map { async { ... } }.awaitAll() }`, deduplicar por título/enlace, ordenar por `publishedTimestamp` descendente y persistir en `cached_events` de Room.
   - En `TalaveraRssParser`:
     - Extraer imagen de `<media:content url="...">`, `<enclosure url="...">` o del primer `<img[^>]+src=["']([^"']+)["']>` dentro de `<content:encoded>` / `<description>`.
     - Limpiar el sufijo de WordPress `"La entrada ... aparece primero en ..."` y decodificar entidades HTML (`&#8230;`, `&nbsp;`, `&#8216;`, etc.).
     - Clasificar automáticamente como `COMARCA` si proviene del feed de Comarcas o menciona municipios comarcales (*Cazalegas, Pepino, Mejorada, Segurilla, Oropesa, Lagartera, Calera, Chozas, Velada, Cebolla, Castillo de Bayuela, Real de San Vicente, Hinojosa, Navamorcuende, Belvís, La Jara, Sierra de San Vicente...*).
3. **Hub Informativo Material 3 Expressive (`CulturalEventsScreen.kt` + `CulturalEventsComponents.kt`):**
   - Cabecera con fecha actual, indicador de estado de actualización y botón de refresco rápido.
   - Buscador instantáneo M3 Expressive (`OutlinedTextField` / `SearchBar` estilizado en forma de píldora).
   - Fila de chips interactivos (`NewsCategoryFilter`: *🔥 Todo*, *🏙️ Talavera*, *🌄 Comarca*, *🎭 Agenda y Cultura*, *🍻 Gastro y Ocio*, *🔖 Guardados*).
   - **Bento Grid de Resumen Diario**: Muestra el titular principal de Talavera, el titular destacado de Comarca y el contador de noticias guardadas.

## Módulos y componentes afectados

| Componente o ruta (`com.talaveracity.app.*`) | Acción | Cambio y responsabilidad | Requisito relacionado |
| --- | --- | --- | --- |
| `domain/model/CulturalEvent.kt` | Modificar | Añadir `sourceName`, `sourceUrl`, `categoryTag`, `publishedTimestamp` y `NewsCategoryFilter`. | RF-01, RF-03 |
| `data/local/CachedEventEntity.kt` y `SavedEventEntity.kt` | Modificar | Persistir `sourceName`, `sourceUrl`, `categoryTag` y `publishedTimestamp` en Room. | RF-05 |
| `data/remote/TalaveraRssParser.kt` | Modificar | Soportar `media:content`, `content:encoded`, extracción de `<img>`, limpieza HTML, clasificación Ciudad/Comarca y parseo de fecha RFC-822. | RF-02, RF-03 |
| `data/repository/CulturalRepositoryImpl.kt` | Modificar | Descarga paralela de las 4 fuentes RSS de Talavera y Comarca + caché en Room. | RF-01, RF-05 |
| `ui/viewmodel/EventsViewModel.kt` | Modificar | Filtrado reactivo por `NewsCategoryFilter`, buscador sin tildes y sincronización con `saved_events`. | RF-03, RF-04 |
| `ui/screens/CulturalEventsScreen.kt` y `CulturalEventsComponents.kt` | Modificar / Crear | Dividir en 2 archivos < 400 líneas con Bento Diario, buscador, chips y tarjetas con botón `"Leer noticia"` funcional. | RF-04 |

## Estrategia de validación

| Criterio | Método y test existente o propuesto | Entorno y datos necesarios | Evidencia prevista |
| --- | --- | --- | --- |
| **CA-01** | Test unitario `TalaveraRssParserTest` | XML de ejemplo con `<media:content>`, `<content:encoded>` y entidades HTML | Imagen extraída, HTML limpio y categoría asignada |
| **CA-02** | Test unitario `EventsViewModelTest` | Mock de `CulturalRepository` con noticias de Ciudad y Comarca | Carga y combinación correcta |
| **CA-03** | Test unitario `EventsViewModelTest` | Filtrar por `COMARCA` y buscar `"Cazalegas"` | Devuelve solo las noticias de comarca / búsqueda |
| **CA-04** | Compilación y conteo de líneas | `CulturalEventsScreen.kt` y `CulturalEventsComponents.kt` | Ambos archivos < 400 líneas y `BUILD SUCCESSFUL` |

## Orden de implementación

1. **Etapa 1:** Ampliar `CulturalEvent`, `CachedEventEntity` y `SavedEventEntity` con los metadatos de noticia (`sourceName`, `sourceUrl`, `categoryTag`, `publishedTimestamp`).
2. **Etapa 2:** Mejorar `TalaveraRssParser.kt` y `CulturalRepositoryImpl.kt` con las fuentes reales de *La Voz del Tajo (Talavera + Comarcas)*, *LOVE Talavera* y *Cover Talavera*.
3. **Etapa 3:** Actualizar `EventsViewModel.kt` con filtros (*Todo*, *Talavera*, *Comarca*, *Agenda*, *Gastro/Ocio*, *Guardados*) y buscador.
4. **Etapa 4:** Crear `CulturalEventsComponents.kt` y refactorizar `CulturalEventsScreen.kt` (< 400 líneas).
5. **Etapa 5:** Ejecutar tests JUnit 5 (`TalaveraRssParserTest`, `EventsViewModelTest`).

## Riesgos y decisiones pendientes

- **Decisiones pendientes:** Ninguna.
