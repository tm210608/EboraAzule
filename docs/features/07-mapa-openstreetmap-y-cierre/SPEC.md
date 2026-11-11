# SPEC: Mapa Real Abierto (Sin API Key) y Documentación de Estado y Cierre de TalaGo

**Estado:** Aprobada

## Qué construimos y para quién

Para los ciudadanos y visitantes que consultan lugares de interés en **Talavera de la Reina y su Comarca** (*Sierra de San Vicente, La Jara y Campana de Oropesa*), resolvemos el lienzo de mapa en blanco detectado en dispositivo real y actualizamos la documentación de estado global de **TalaGo**:

1. **Cartografía Real Gratuita sin Clave Comercial:** Reemplazar la vista actual del mapa sin relieve ni calles visibles por cartografía abierta gratuita con trazado real de calles, puentes del Tajo, carreteras comarcales y relieve local, sin depender de claves de pago ni configuraciones externas.
2. **Experiencia de Guía Interactiva Íntegra:** Conservar todas las funciones actuales de exploración —los 13 puntos de interés, marcadores interactivos, filtros por zona, animación suave de cámara al cambiar de rincón o comarca, carrusel inferior de tarjetas, *"Cómo llegar"* y Mini-Player de audio-guía— adaptadas al nuevo visor de mapa.
3. **Documentación Maestra de Estado y Cierre:** Actualizar la documentación de estado del proyecto reflejando todo el recorrido real completado hasta **TalaGo** (`Fases 01 a 07`), exclusiones acordadas y evidencias reales de prueba.

## Situación actual

- Al abrir la pestaña *Mapa* en el teléfono real sin configurar manualmente una clave comercial privada de mapas, la pantalla muestra únicamente un fondo liso de color crema sin calles, río Tajo ni referencias geográficas visibles.
- El documento maestro de estado del proyecto sigue reflejando la antigua marca provisional y únicamente hasta la Fase 04, quedando desactualizado respecto a las Fases 05, 06 y 07 reales.

## Dentro del alcance

- **RF-01: Cartografía Real Gratuita y Caché Automática:** Mostrar mapas detallados de Talavera Ciudad y toda la comarca mediante cartografía abierta estándar, permitiendo gestos fluidos de desplazamiento y zoom táctil y reutilizando automáticamente en caché local las zonas ya visualizadas.
- **RF-02: Marcadores, Encuadre Animado y Audio-Guía Conservados:** Mantener los 13 puntos patrimoniales y naturales sobre las coordenadas exactas con marcadores interactivos (destacando el punto activo), animar suavemente el centrado del mapa al cambiar de filtro zonal o elegir un punto desde el carrusel inferior, y preservar intactos el panel de detalle, botón *"Cómo llegar"* y Mini-Player de locución.
- **RF-03: Actualización de Estado y Documentación de Cierre:** Poner al día la documentación de estado global del proyecto recogiendo el nombre oficial **TalaGo**, la tabla completa de fases (`01` a `07`) y el resumen final de verificación.

## Fuera de alcance

- Cambios visuales en portada (*Hoy*), *Guardados*, *Bienvenida* o *Detalle de noticias*.
- Nuevas funciones meteorológicas, de clima o widget fuera de lo ya implementado.
- Navegación GPS giro a giro integrada o descarga manual previa de regiones completas.
- Solicitud obligatoria de permiso de ubicación para consultar el mapa.

## Flujo de usuario

1. **Apertura del mapa:** El usuario entra en la pestaña **Mapa** desde la barra inferior o desde la bienvenida. Visualiza de inmediato el mapa real con las calles de Talavera, el río Tajo y los marcadores visibles sobre el terreno.
2. **Filtrado por zona comarcal:** Toca un chip (*Talavera*, *Sierra de San Vicente*, *La Jara* o *Campana de Oropesa*). El mapa desplaza suavemente el encuadre hacia esa comarca y muestra únicamente sus puntos.
3. **Selección desde marcador o carrusel:** Toca una chincheta sobre el mapa o una tarjeta del carrusel inferior. El mapa centra y acerca la cámara al punto elegido y abre su ficha inferior con opción de **Audio-Guía** y **Cómo llegar**, pudiendo minimizar la ficha para seguir explorando mientras continúa la locución.

## Datos y reglas de negocio

- Se conservan las coordenadas geográficas exactas, descripciones, municipios y zonas de los 13 puntos de interés actuales.
- Cada punto filtrado aparece en el mapa con su marcador en su coordenada exacta; al tocar el marcador se selecciona el punto correspondiente, se centra la cámara y se sincroniza el panel inferior.
- Se mantiene la atribución visible requerida por la cartografía abierta de forma discreta y legible sin estorbar a la barra flotante ni a las tarjetas.

## Comportamiento mobile y casos alternativos

| Situación | Comportamiento esperado |
| --- | --- |
| Carga o acción en curso | Las cuadrículas del mapa se descargan de forma progresiva y fluida manteniendo visibles los marcadores y controles superiores e inferiores. |
| Sin datos (estado vacío) | No aplica: los 13 puntos comarcales forman parte del catálogo integrado en el dispositivo. |
| Entrada inválida | No aplica (interacción exclusivamente táctil mediante gestos, marcadores, filtros y tarjetas). |
| Error o espera excesiva | Si una tesela cartográfica tarda o falla por red inestable, los marcadores, el encuadre por coordenadas, el carrusel inferior, *"Cómo llegar"* y la audio-guía siguen plenamente operativos sin bloqueos. |
| Sin conexión o conexión interrumpida | Las zonas ya consultadas permanecen visibles desde caché local y la guía completa sigue utilizable offline. |
| Cancelar o volver atrás | Al pulsar Atrás o cambiar a *Hoy* / *Guardados*, el visor libera correctamente sus recursos en segundo plano y detiene cualquier locución si se abandona la pantalla. |
| Pasar a segundo plano y regresar | El filtro de zona elegido y el punto seleccionado se conservan sin perder el estado de la pantalla. |
| Recrear la pantalla (rotación / tema) | El estado de exploración y la vista del mapa se adaptan sin perder la selección activa en modo claro y oscuro. |
| Reabrir después de terminarse el proceso | Al volver a entrar en la pestaña *Mapa*, la guía inicia lista en el encuadre general de Talavera y su comarca. |
| Permisos (Cámara / Ubicación / Notificaciones) | No se solicita permiso de ubicación ni de cámara al abrir el mapa. |
| Accesibilidad y Material 3 Expressive | Controles superiores, filtros y tarjetas mantienen áreas táctiles accesibles (`>= 48.dp`), contraste legible en modo claro/oscuro y jerarquía visual coherente con **TalaGo**. |

**Puntos de la guía no aplicables y motivo:** Entrada inválida (sin campos de entrada de texto en esta pantalla); Estado vacío (catálogo local fijo siempre disponible); Cámara e IA (excluidos del proyecto).

## Restricciones del pedido

- **Cero dependencia de claves comerciales:** El mapa debe renderizar cartografía real al instalar la aplicación tal como sale del repositorio, sin requerir variables secretas locales.
- **Límite de tamaño y arquitectura:** Mantener todos los archivos de UI por debajo de **400 líneas** y conservar estado UDF inmutable.
- **Respeto estricto al flujo SDMD:** No escribir código ni cambios técnicos hasta aprobar esta especificación y su posterior plan.

## Criterios de aceptación

- **CA-01 — RF-01 (Cartografía real sin API Key):** Dada la aplicación recién compilada sin clave externa configurada, cuando el usuario abre la pestaña *Mapa* con acceso a red, entonces visualiza calles, carreteras y el río Tajo reales de Talavera y su comarca en lugar de un lienzo en blanco.
- **CA-02 — RF-02 (Interacción y Audio-Guía íntegros):** Dado un usuario en la pestaña *Mapa*, cuando cambia de filtro zonal o selecciona cualquiera de los 13 puntos desde marcador o carrusel, entonces la cámara se anima al destino, la ficha muestra información y Audio-Guía TTS operativa, y al minimizar la ficha el Mini-Player permite seguir explorando el mapa.
- **CA-03 — RF-03 (Documentación de estado actualizada):** Revisada la documentación del repositorio al cierre de la fase, entonces el estado global refleja fielmente **TalaGo**, las Fases 01 a 07 completadas y las comprobaciones ejecutadas.

## Cómo se comprueba el comportamiento

| Criterio | Condiciones y pasos | Resultado esperado |
| --- | --- | --- |
| CA-01 | Instalación del APK sin claves externas en dispositivo físico y captura en vivo de la pestaña *Mapa*. | Mapa real con calles y topografía de Talavera visible en pantalla con marcadores situados en sus coordenadas. |
| CA-02 | Tests unitarios existentes/ampliados de exploración + verificación manual en dispositivo de filtros zonales, toque de marcador, carrusel, Audio-Guía y Mini-Player. | Tests unitarios en verde e interacción completa verificada en vivo sin cierres inesperados ni solapamientos de UI. |
| CA-03 | Revisión del documento maestro de estado y documentos de fase frente a los comandos ejecutados. | Información 100 % coherente con el estado y commits reales del proyecto. |

## Decisiones pendientes

- Ninguna.
