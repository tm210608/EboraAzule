# Progreso TalaveraCity (actualizado 2026-11-24)

## Hecho hasta ahora
- **user-feedback** (Buzón de Sugerencias): completo y operativo (Google Forms + Google Sheets + aviso por correo).
- **Rediseño Talavera + /teamwork (R1–R5):**
  - Audio-cápsula sin cortes y retirada de "Topografía y puntos próximos" del detalle de noticias.
  - Paleta oficial Azul Cobalto (`#0052CC`) y Blanco Vidriado Cerámico.
  - Límite de 15 días en noticias (RSS + Room + ViewModel).
  - Fotos reales locales de la comarca (`res/drawable-nodpi/`) y `PoiDetailScreen`.
- **Mejoras implementadas hoy (2026-11-24):**
  - **Noticias con contenido real + lectura integrada:**
    - `TalaveraRssParser.kt`: filtrado de textos relleno (`"Leer"`, `"Leer más"`, etc.).
    - `ArticleContentExtractor.kt` + `CulturalRepositoryImpl.enrichEventContent` + `EventDetailViewModel`: descarga automática del artículo completo para noticias cortas y guardado en caché Room.
    - `IntentUtils.openInAppBrowser`: Chrome Custom Tabs (`androidx.browser:browser:1.8.0`) en Azul Cobalto.
    - `EventDetailBody.kt`: ocultado `"Abrir en Mapas Externos"` en noticias generales (`shouldShowMapAction` solo para `AGENDA`).
    - Tests: `ArticleContentExtractorTest.kt` y `EventDetailViewModelTest.kt`.
  - **Guías ricas en Sendas y POIs (`PoiDetailScreen`):**
    - `PuntoInteres.kt`: `highlights` ("Qué ver y destacar") y `practicalTip` ("Consejo práctico") específicos para los 18 enclaves.
    - `PoiDetailComponents.kt` + `PoiDetailScreen.kt`: tarjetas `PoiHighlightsCard` y `PoiTipCard`.
- **Verificación Gradle:** `compileDebugKotlin`, `testDebugUnitTest` y `assembleRelease` (`lintVitalRelease`) en verde (`BUILD SUCCESSFUL`).
- **APK Release listo para instalar:** `app/build/outputs/apk/release/app-release.apk`.

## Pendiente para la próxima sesión
1. **Instalar `app-release.apk` en el móvil físico** (conectar por USB o re-emparejar ADB Wi-Fi con código).
2. **Hacer `git commit`** limpio de todo el trabajo acumulado.
3. **Siguientes mejoras opcionales (si el usuario quiere seguir enriqueciendo la app):**
   - Vista Lista/Mapa en `Comarcas` (`ExplorationScreen`).
   - Widget del tiempo actual en Talavera en `Hoy` (Open-Meteo sin API key).
   - Planes/rutas temáticas paso a paso + mejora de `Agenda`.
   - Preparación final para Play Store (keystore propio de producción, R8 `isMinifyEnabled = true`, `.aab`).
