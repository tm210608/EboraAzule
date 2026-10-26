# SPEC: Estabilización de Compilación, Eliminación del Escáner de Cerámica y Arquitectura Google MAD

**Estado:** Aprobada

## Qué construimos y para quién

Para el uso personal diario en **TalaveraCity**, una base técnica limpia, ligera, rápida y 100% compilable bajo **Google Modern Android Development (MAD)** y **SDMD**, eliminando por completo el módulo de escaneo y colección de cerámica para centrar la aplicación exclusivamente en **noticias diarias, agenda cultural y guía de Talavera de la Reina y su comarca**.

## Situación actual

1. **El proyecto no compila actualmente (4 Build Blockers):**
   - `CommonComponents.kt` referencia colores eliminados (`AmarilloCeramica`, `VerdeCobre`).
   - Declaración duplicada de `val Typography` entre `Type.kt` y `Typography.kt`, más referencia al recurso inexistente `R.array.com_google_android_gms_fonts_certs`.
   - `EventWidgetProvider.kt` intenta acceder a `.container.repository`, eliminado al migrar a Dagger Hilt.
2. **Código y dependencias innecesarias del Escáner de Cerámica:**
   - Existen pantallas (`EscaneoScreen`, `EscaneoComponents`, `CollectionScreen`, `CeramicAccessScreen`, `LandscapeCeramicScreen`), ViewModels (`EscaneoViewModel`, `CollectionViewModel`), entidades Room (`CeramicPieceEntity`) y pesadas librerías de cámara e IA (`CameraX`, `ML Kit Object Detection`, `ML Kit GenAI Prompt`) que ya no forman parte del objetivo de la app.
3. **Riesgos en tiempo de ejecución y tests desactualizados:**
   - `Intent`s externos a Google Maps sin protección `try/catch` (`ActivityNotFoundException`).
   - Tests unitarios ubicados en carpetas antiguas (`com/example/eboraazule`) y mezcla de JUnit 4 con JUnit 5.

## Dentro del alcance

- **RF-01: Eliminación completa del módulo de Escaneo y Colección de Cerámica:** Borrar pantallas, ViewModels, modelos, tablas de base de datos, rutas de navegación y dependencias Gradle de cámara/MLKit/Gemini Nano asociadas al escáner de cerámica.
- **RF-02: Compilación limpia del proyecto:** Resolver las referencias de color en `Color.kt`, unificar la tipografía en `Typography.kt` sin recursos inexistentes y reparar la inyección Hilt en `EventWidgetProvider.kt`.
- **RF-03: Manejo seguro de Intents externos y Notificaciones:** Proteger la apertura de ubicaciones en mapas externos y la apertura de enlaces de noticias en el navegador con `try/catch`, y verificar el permiso `POST_NOTIFICATIONS` antes de emitir notificaciones.
- **RF-04: Gestión de ciclo de vida y pila de navegación segura:** Usar `collectAsStateWithLifecycle()` en todas las pantallas activas y proteger el retroceso en `NavGraph.kt` comprobando `backStack.size > 1`.
- **RF-05: Suite de pruebas unitarias verificable (JUnit 5):** Migrar los tests al paquete `com.talaveracity.app` y validar con JUnit 5, MockK y Turbine el parser RSS, el caso de uso y los ViewModels.

## Fuera de alcance

- Cualquier funcionalidad de cámara, reconocimiento de imágenes o pasaporte de azulejos.

## Flujo de usuario

1. El usuario instala y abre la aplicación sin que se le soliciten permisos de cámara ni se descarguen modelos pesados de IA.
2. El usuario añade el widget de actualidad a su pantalla de inicio de Android y consulta el titular destacado sin sufrir cierres inesperados.
3. El usuario pulsa "Ver en el mapa" o "Leer noticia original" y el sistema abre la app correspondiente o el navegador web de forma segura.

## Datos y reglas de negocio

- `TalaveraCityDatabase` gestiona únicamente las tablas `cached_events` (caché offline de noticias y eventos diarios) y `saved_events` (noticias y eventos guardados por el usuario).
- `CulturalRepository` expone únicamente operaciones de noticias diarias, eventos, caché local y favoritos.

## Comportamiento mobile y casos alternativos

| Situación | Comportamiento esperado |
| --- | --- |
| Carga o acción en curso | Recolección consciente del ciclo de vida (`collectAsStateWithLifecycle`) que pausa flujos en segundo plano. |
| Sin datos (estado vacío) | Lectura desde caché local en Room o respaldo informativo claro. |
| Entrada inválida | Si un nodo XML del RSS está incompleto, el parser lo omite sin detener la carga del resto de noticias. |
| Error o espera excesiva | `EventWidgetProvider` usa `goAsync()` y mantiene el último titular válido si no hay red. |
| Sin conexión o conexión interrumpida | Consulta inmediata de las noticias cacheadas en `cached_events` y los guardados en `saved_events`. |
| Cancelar o volver atrás | Retroceso seguro en la pila de `Navigation 3` sin riesgo de `IndexOutOfBoundsException`. |
| Pasar a segundo plano y regresar | Conservación íntegra del estado en los ViewModels. |
| Recrear la pantalla (rotación / tema) | El estado UDF inmutable se mantiene sin parpadeos. |
| Reabrir después de terminarse el proceso | Las noticias en caché y los favoritos persisten en Room. |
| Permisos | No se solicita permiso de cámara. Ubicación y notificaciones son 100% opcionales. |
| Accesibilidad y Material 3 Expressive | Iconos con `contentDescription` y contraste adecuado. |

**Puntos de la guía no aplicables y motivo:** Cámara y sensores de visión (No aplica: funcionalidad eliminada por decisión del usuario).

## Restricciones del pedido

- Uso de Dagger Hilt (`@HiltViewModel`, `@EntryPoint` para el widget).
- Cumplimiento estricto de Google MAD y pruebas en JUnit 5.

## Criterios de aceptación

- **CA-01 — RF-01:** Dado el código fuente y `app/build.gradle.kts`, cuando se inspecciona el proyecto, entonces no existen pantallas, rutas ni dependencias de `CameraX`, `mlkit-object-detection` ni `mlkit-genai-prompt`.
- **CA-02 — RF-02:** Dado el proyecto limpio de código de escáner, cuando se ejecuta `./gradlew :app:compileDebugKotlin`, entonces la compilación finaliza con `BUILD SUCCESSFUL` y 0 errores.
- **CA-03 — RF-03:** Dado un dispositivo sin Google Maps instalado, cuando el usuario pulsa abrir ubicación, entonces se realiza fallback al navegador web sin producir `ActivityNotFoundException`.
- **CA-04 — RF-05:** Dada la suite de pruebas en `src/test/java/com/talaveracity/app/`, cuando se ejecuta `./gradlew :app:testDebugUnitTest`, entonces todos los tests unitarios pasan en verde bajo JUnit 5.

## Cómo se comprueba el comportamiento

| Criterio | Condiciones y pasos | Resultado esperado |
| --- | --- | --- |
| CA-01 | Revisar `Routes.kt`, `NavGraph.kt`, `CulturalRepository.kt` y `build.gradle.kts` | Ausencia total de clases y librerías de escaneo de cerámica |
| CA-02 | Ejecutar `.\gradlew.bat :app:compileDebugKotlin` | `BUILD SUCCESSFUL` |
| CA-03 | Verificar helper `openMapLocation` y `openWebUrl` | Uso de `runCatching` con fallback seguro |
| CA-04 | Ejecutar `.\gradlew.bat :app:testDebugUnitTest` | Tests en verde bajo JUnit 5 |

## Decisiones pendientes

- Ninguna.
