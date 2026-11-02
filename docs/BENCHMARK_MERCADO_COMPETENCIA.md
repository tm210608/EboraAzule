# Estudio de Mercado y Benchmarking Competitivo — TalaveraCity

Documento de referencia estratégica con el análisis comparativo de aplicaciones móviles (Google Play, App Store) y Web Apps frente a **TalaveraCity** (`com.talaveracity.app`), junto con las mejoras implementadas en la **Fase 05 (`05-mejoras-competitivas-m3-expressive`)**.

---

## 1. Mapa Competitivo Analizado

### A. Apps Municipales, Comarcales y de Turismo
- **Línea Verde (Talavera de la Reina):** Útil para reportar incidencias urbanas con GPS y foto, pero con interfaz anticuada y nula cobertura de noticias, ocio o cultura.
- **Bando Móvil (EATIMs y pueblos de las Tierras de Talavera):** Ligera y directa para bandos municipales, pero aislada por pueblo (sin visión comarcal integrada) y dependiente de carteles JPG o archivos PDF difíciles de leer en móvil.
- **eAgora (SuperApp Municipal):** Exceso de módulos genéricos ("bloatware"), fricción de registro y falta de identidad visual local.
- **SmartGuide / Portales de Turismo CLM:** Buenas audioguías en grandes capitales, pero con escaso contenido en la comarca de Talavera, muros de pago para el modo offline o abandono tras subvenciones públicas.

### B. Agregadores de Noticias y Medios Locales de Talavera
- **La Voz del Tajo, LOVE Talavera y Cover Talavera (Web Móvil):** Excelente cobertura informativa local y comarcal, pero penalizada en navegador móvil por banners publicitarios intrusivos, saltos de maquetación (*CLS*), muros de cookies recurrentes y fragmentación en múltiples pestañas.
- **Feeeed (iOS) y Artifact:** Referentes mundiales en lectura limpia (*Reader Mode*), privacidad en el dispositivo sin cuentas y carga instantánea con esqueletos *Shimmer*.

### C. Apps Líderes de Planes, Ocio y Escapadas
- **Fever, Airbnb Experiences y Komoot:** Referentes en tarjetas visuales de alto impacto, filtros por intención/plan y **mapas interactivos sincronizados con carruseles inferiores de tarjetas**.

---

## 2. Mejoras Competitivas Incorporadas en TalaveraCity (Fase 05)

1. **Modo Lectura In-App Multipárrafo + Audio-Noticia TTS (`RF-01`):**
   - Extracción prioritaria de `<content:encoded>` conservando saltos de párrafo (`\n\n`) en [`TalaveraRssParser.kt`](../app/src/main/java/com/talaveracity/app/data/remote/TalaveraRssParser.kt).
   - Barra de Modo Lectura en [`EventDetailScreen.kt`](../app/src/main/java/com/talaveracity/app/ui/screens/EventDetailScreen.kt) con tiempo estimado (`⏱️ X min`), ajuste tipográfico (`A- / A+`), lectura en voz alta en español (`TextToSpeech`) y botón de recordatorio.
2. **Detección Exacta de Municipio Comarcal + 5º Canal RSS (`RF-01`):**
   - Etiquetado automático de más de 40 localidades de las Tierras de Talavera (*Cazalegas, Oropesa, Pepino, Cebolla, Mejorada, Segurilla, Velada, Calera y Chozas, Belvís de la Jara*, etc.) y agregación paralela de 5 feeds en [`CulturalRepositoryImpl.kt`](../app/src/main/java/com/talaveracity/app/data/repository/CulturalRepositoryImpl.kt).
3. **Portada M3 Expressive con Pull-to-Refresh, Shimmer y Pulso Diario (`RF-02`):**
   - Gesto nativo `PullToRefreshBox`, esqueletos animados `ExpressiveBentoShimmer` y barra `DailyPulseBar` con acceso directo a *🏥 Farmacias de Guardia*, *🌊 Rutas del Tajo y Comarca* y *🎭 Planes y Cultura Hoy*.
4. **Guía Comarcal 2.0 con Mapa Sincronizado, Carrusel Inferior y Mini-Player (`RF-03`):**
   - Ampliación a 13 POIs incluyendo *Ruta de los Murales Cerámicos*, *Puente Reina Sofía (Puente de Hierro) e Isla Grande* y *Teatros Victoria y Palenque*.
   - Animación automática de cámara al cambiar de zona o seleccionar tarjeta en `PoiMapCarousel`, y `FloatingAudioMiniPlayer` persistente al minimizar la ficha del monumento.
5. **Guardados con Opción Deshacer y Widget Conectado a Noticias Reales (`RF-04`):**
   - Confirmación con `Snackbar` (*"Deshacer"*) al eliminar guardados en [`SavedNewsScreen.kt`](../app/src/main/java/com/talaveracity/app/ui/screens/SavedNewsScreen.kt) y conexión de [`EventWidgetProvider.kt`](../app/src/main/java/com/talaveracity/app/ui/widget/EventWidgetProvider.kt) a los titulares reales de Talavera y su comarca.
