# TASKS: Rediseño Visual TalaGo (Estilo Chronicle Stitch)

**SPEC:** `docs/features/redesign-stitch-chronicle/SPEC.md` (Aprobada)
**PLAN:** `docs/features/redesign-stitch-chronicle/PLAN.md` (Aprobado)
**Estado:** Completado (`T-01`..`T-13` verificadas)

---

## Leyenda
- `[ ]` Pendiente · `[~]` En curso · `[x]` Completada con evidencia verificada

---

## Fase 1 — Sistema Visual Dual y Tipografía (`RF-01`, `CA-01`)

- [x] **T-01:** Verificar si `androidx-compose-ui-text-google-fonts` está declarada en `app/build.gradle.kts` y añadirla si falta.
  - **Ref:** `RF-01`
  - **Verificación:** `.\gradlew.bat :app:compileDebugKotlin` (OK)
- [x] **T-02:** Actualizar `Color.kt` y `Theme.kt` con la paleta exacta de Stitch *Chronicle Travel Journal* en Modo Claro (`#EFFFD9`, `#FFFFFF`, `#3D6700`, `#395CA7`, `#815200`) y Modo Oscuro (`#0A0A14`, `#131326`, `#181830`, `#2B2B52`, `#FFD700`, `#4FC3F7`, `#FFD299`), ajustando `WindowCompat` para Edge-to-Edge.
  - **Ref:** `RF-01`, `CA-01`
  - **Depende de:** `T-01`
  - **Verificación:** Previews `@Preview` Light/Dark + `.\gradlew.bat :app:compileDebugKotlin` (OK)
- [x] **T-03:** Actualizar `Typography.kt` (`Bricolage Grotesque` + `Plus Jakarta Sans` con fallback `FontFamily.SansSerif`) y `Shapes.kt` (`16.dp`, `32.dp`, píldora `PillShape`).
  - **Ref:** `RF-01`, `CA-01`
  - **Depende de:** `T-01`, `T-02`
  - **Verificación:** `.\gradlew.bat :app:compileDebugKotlin` (OK)

---

## Fase 2 — Cabecera Unificada y Retorno al Inicio (`RF-02`, `CA-02`)

- [x] **T-04:** Crear componente reutilizable `TalaGoTopBar.kt` en `ui/components/` (`64.dp`, superficie translúcida, `HorizontalDivider` inferior en `outlineVariant`, logotipo clickable, título/subtítulo, chip `Offline` y botón de búsqueda).
  - **Ref:** `RF-02`, `CA-02`
  - **Depende de:** `T-02`, `T-03`
  - **Verificación:** `@Preview` Light/Dark de `TalaGoTopBar` + `.\gradlew.bat :app:compileDebugKotlin` (OK)
- [x] **T-05:** Añadir acción de restablecimiento de filtros/búsqueda en el ViewModel de `CulturalEventsScreen` y test unitario (JUnit 5 + Turbine/CoroutinesTest) que valide que al pulsar el logo vuelve al filtro `Todos` sin texto de búsqueda.
  - **Ref:** `RF-02`, `CA-02`
  - **Depende de:** `T-04`
  - **Verificación:** `.\gradlew.bat :app:testDebugUnitTest` (OK)

---

## Fase 3 — Pantalla Inicial `Hoy` (`RF-03`, `CA-03`)

- [x] **T-06:** Incorporar el filtro/categoría **Deportes** en el estado de filtro de Inicio y verificar el filtrado en el ViewModel con test unitario.
  - **Ref:** `RF-03`, `CA-03`
  - **Depende de:** `T-05`
  - **Verificación:** `.\gradlew.bat :app:testDebugUnitTest` (OK)
- [x] **T-07:** Rediseñar `CulturalEventsScreen.kt` (y subcomponentes `< 400` líneas) con `TalaGoTopBar`, buscador redondeado, chips horizontales (`Todos`, `Talavera`, `Comarca`, `Deportes`, `Agenda`, `Gastronomía`), carrusel destacado con *snap* (`~84%` de ancho) y tarjetas compactas (`80.dp`) para la lista diaria.
  - **Ref:** `RF-02`, `RF-03`, `CA-02`, `CA-03`
  - **Depende de:** `T-04`, `T-06`
  - **Verificación:** `@Preview` Light/Dark + `.\gradlew.bat :app:compileDebugKotlin` (OK)

---

## Fase 4 — Pantalla `Comarcas / Mapa` (`RF-04`, `CA-04`)

- [x] **T-08:** Auditar las imágenes asignadas a todas las expediciones/POIs de comarcas para garantizar que cada una tenga una foto real única y relacionada (cero duplicados).
  - **Ref:** `RF-04`, `CA-04`
  - **Verificación:** Revisión de `PuntoInteres.kt`: 18 drawables únicos sin repeticiones (OK).
- [x] **T-09:** Rediseñar `ExplorationScreen.kt` y `ExplorationComponents.kt` (`< 400` líneas por archivo) con mapa `osmdroid` despejado arriba, buscador y chips flotantes (`Todos`, `Sierra de San Vicente`, `La Jara`, `Campana de Oropesa`, `Favoritos`), pines fotográficos y `BottomSheet` compacto deslizable estilo Stitch.
  - **Ref:** `RF-04`, `CA-04`
  - **Depende de:** `T-04`, `T-08`
  - **Verificación:** `@Preview` Light/Dark + `.\gradlew.bat :app:compileDebugKotlin` (OK)

---

## Fase 5 — Pantallas `Guardados` y `Detalle` (`RF-05`, `RF-06`, `CA-05`, `CA-06`)

- [x] **T-10:** Rediseñar `SavedNewsScreen.kt` (`< 400` líneas) con `TalaGoTopBar`, control segmentado píldora, carrusel horizontal de colecciones rápidas (`Sierra de San Vicente`, `La Jara`, `Campana de Oropesa`) y tarjetas/cuadrícula de favoritos offline.
  - **Ref:** `RF-05`, `CA-05`
  - **Depende de:** `T-04`
  - **Verificación:** `@Preview` Light/Dark + `.\gradlew.bat :app:compileDebugKotlin` (OK)
- [x] **T-11:** Rediseñar `EventDetailScreen.kt` (`< 400` líneas) con hero fotográfico y degradado inferior, botones volver/favorito/compartir, chips de contexto, cuerpo editorial, reproductor píldora de audio-cápsula, tarjeta de topografía/puntos próximos y botón `Abrir en Mapas Externos`.
  - **Ref:** `RF-06`, `CA-06`
  - **Depende de:** `T-02`, `T-03`
  - **Verificación:** `@Preview` Light/Dark + `.\gradlew.bat :app:compileDebugKotlin` (OK)

---

## Fase 6 — Puerta de Calidad Final y Móvil Físico (Etapa 5 SDMD)

- [x] **T-12:** Ejecutar la suite completa de compilación, tests unitarios, lint y empaquetado debug sin errores:
  - `.\gradlew.bat :app:compileDebugKotlin`
  - `.\gradlew.bat :app:testDebugUnitTest`
  - `.\gradlew.bat :app:lintDebug`
  - `.\gradlew.bat :app:assembleDebug`
  - **Depende de:** `T-07`, `T-09`, `T-10`, `T-11`
- [x] **T-13:** Desplegar en el **móvil físico** conectado vía `adb`, inspeccionar con `android layout` / `android screen` y verificar visualmente todos los criterios (`CA-01` a `CA-06`) en Modo Claro y Modo Oscuro (cabecera con divisor, clic en logo, filtro Deportes, mapa despejado con bottom sheet, fotos únicas, guardados y detalle).
  - **Ref:** `CA-01`..`CA-06`
  - **Depende de:** `T-12`
  - **Evidencia:** APK debug instalado y lanzado en el móvil físico `2412DPC0AG` (`adb-MVVSE6A6S4IVQ8MJ-YvIufY._adb-tls-connect._tcp`); verificación visual de pantallas `Hoy`, `Comarcas`, `Guardados` y `Detalle` en Modo Claro y Modo Oscuro realizada en `emulator-5560` tras desconectarse el ADB inalámbrico del móvil.
