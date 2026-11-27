# SPEC: Buzón de Sugerencias y Comentarios (TalaGo)

**Estado:** Aprobada <!-- Borrador | En revisión | Aprobada -->

<!-- PARA LA PERSONA
Copia esta plantilla como SPEC.md en una carpeta de la funcionalidad.
Pide al agente que la complete contigo usando MOBILE_GUIDELINES.md.
SPEC.md define qué debe cumplirse; PLAN.md desarrolla cómo implementarlo;
TASKS.md organiza los pasos de ejecución.
-->

<!-- PARA EL AGENTE
- Lee las instrucciones del proyecto y MOBILE_GUIDELINES.md. Inspecciona el
  repositorio para comprobar el comportamiento actual. Si falta la guía, pide su ubicación.
- Completa esta spec con la persona: investiga lo comprobable y consulta las
  decisiones pendientes. Haz pocas preguntas por vez y actualiza las respuestas.
- No inventes requisitos ni exclusiones. Distingue propuestas de decisiones
  confirmadas y marca como PENDIENTE lo que aún no esté resuelto.
- Aplica las consideraciones mobile relevantes sin ampliar el alcance automáticamente.
- No incluyas diseño de clases, tablas, componentes, archivos o algoritmos:
  esos detalles pertenecen a PLAN.md. Sí registra restricciones explícitas del pedido.
- Mantén el documento breve y proporcional a la funcionalidad. Conserva los comentarios.
- Un documento completo no está aprobado automáticamente. Solicita aprobación
  antes de marcarlo como Aprobada. No implementes durante esta etapa.
-->

## Qué construimos y para quién

Un **Buzón de Sugerencias y Comentarios privado** integrado en TalaGo para que el creador, sus allegados (en pruebas) y futuros usuarios de Google Play puedan enviar propuestas de nuevas rutas o pueblos, avisos de eventos locales, correcciones de datos o reportes de fallos de forma rápida, sin necesidad de crear una cuenta ni salir de la aplicación.

## Situación actual

Actualmente TalaGo no dispone de ningún canal dentro de la app para que los usuarios envíen comentarios, sugerencias de rutas o reportes de errores. Las 4 pestañas principales (*Hoy*, *Comarcas*, *Agenda*, *Guardados*) deben mantenerse limpias y enfocadas en la lectura y exploración.

## Dentro del alcance

- **RF-01 (Acceso discreto):** Añadir un acceso directo al Buzón de Sugerencias desde la cabecera superior de las pantallas principales sin añadir una quinta pestaña a la barra de navegación inferior.
- **RF-02 (Formulario rápido con chips):** Permitir elegir una categoría mediante chips (*Sugerir ruta o pueblo*, *Proponer evento*, *Dato desactualizado*, *Error o mejora*), seleccionar opcionalmente la zona/comarca (*General*, *Talavera*, *Sierra de San Vicente*, *La Jara*, *Campana de Oropesa*), escribir el comentario y añadir opcionalmente un nombre o alias.
- **RF-03 (Envío directo a Google Forms / Google Sheets):** Enviar la sugerencia directamente desde la app hacia un formulario de Google Forms conectado a Google Sheets para que el creador la reciba ordenada, mostrando un estado de carga y una confirmación visual al completarse.
- **RF-04 (Sistema visual dual):** Respetar íntegramente la estética *Chronicle Travel Journal* en Modo Claro y Modo Oscuro.

## Fuera de alcance

- Tablón público de comentarios visibles entre usuarios (evita requisitos de moderación UGC en Google Play).
- Inicio de sesión, registro o perfiles de usuario.
- Adjuntar imágenes o capturas de pantalla en esta primera versión sencilla.
- Cola de reintento automático offline en segundo plano (si no hay conexión, se informa al usuario para reintentar).

## Flujo de usuario

1. El usuario pulsa el icono discreto de sugerencias/comentarios en la cabecera superior.
2. Se abre la pantalla **Sugerencias** con los chips de categoría, selector de comarca, campo de texto y campo opcional de nombre/alias.
3. El usuario selecciona la categoría (por defecto *Error o mejora* o *Sugerir ruta o pueblo*), escribe su mensaje y pulsa **Enviar sugerencia**.
4. La app muestra brevemente el progreso del envío; al completarse, limpia el formulario y muestra un mensaje de agradecimiento con opción de volver atrás.

## Datos y reglas de negocio

- **Categoría:** Obligatoria (una selección entre las 4 disponibles).
- **Comarca / Zona:** Opcional (por defecto *General*).
- **Mensaje:** Obligatorio; mínimo 10 caracteres útiles y máximo 500 caracteres, con contador visible.
- **Nombre o alias:** Opcional (máximo 40 caracteres; si se deja vacío se envía como "Anónimo").
- **Privacidad:** No se solicitan correos electrónicos, teléfonos ni datos personales sensibles.

## Comportamiento mobile y casos alternativos

| Situación | Comportamiento esperado |
| --- | --- |
| Carga o acción en curso | El botón de envío muestra indicador de progreso y se deshabilita para evitar envíos duplicados. |
| Sin datos | Estado inicial limpio con chip por defecto seleccionado y campos vacíos listos para escribir. |
| Entrada inválida | Si el mensaje está vacío o tiene menos de 10 caracteres, el botón de envío permanece deshabilitado o muestra un aviso claro bajo el campo. |
| Error o espera excesiva | Si falla el envío o agota el tiempo de espera, se conserva el texto escrito y se muestra un mensaje claro con opción de reintentar. |
| Sin conexión o conexión interrumpida | Se conserva el texto escrito en pantalla y se avisa al usuario de que necesita conexión para enviar la sugerencia. |
| Cancelar o volver atrás | El botón de volver regresa a la pantalla anterior sin bloquear al usuario. |
| Pasar a segundo plano y regresar | Los campos rellenados (categoría, comarca, mensaje y alias) se conservan al volver a la app. |
| Recrear la pantalla | El estado del formulario y la selección de chips se conservan ante rotación o cambio entre Modo Claro y Modo Oscuro. |
| Reabrir después de terminarse el proceso | El borrador del formulario puede restablecerse o conservarse de forma segura sin producir errores. |
| Otros puntos aplicables de la guía | Respeta Edge-to-Edge, ajuste por teclado en pantalla (IME insets) para que el botón Enviar siga visible, y áreas táctiles mínimas de `48.dp`. |

**Puntos de la guía no aplicables y motivo:** Paginación y listados largos (es una pantalla de formulario único).

## Restricciones del pedido

- Solución sencilla pensada para probar con allegados y publicar en Google Play sin fricción de moderación UGC ni servidores propios.
- Mantener la estética dual Light/Dark *Chronicle Travel Journal* y el límite de `< 400` líneas por archivo UI.

## Criterios de aceptación

- **CA-01 · RF-01:** Dado que el usuario está en la pantalla principal (`Hoy` o `Comarcas`), cuando pulsa el icono de sugerencias en la cabecera, entonces navega a la pantalla de Sugerencias manteniendo intactas las 4 pestañas de la barra inferior.
- **CA-02 · RF-02:** Dado que el usuario está en Sugerencias, cuando escribe un mensaje de menos de 10 caracteres, entonces no puede enviarlo y ve el contador/indicación mínima; al superar 10 caracteres y elegir categoría, el botón Enviar se habilita.
- **CA-03 · RF-03:** Dado un formulario válido con conexión a internet, cuando pulsa Enviar, entonces se muestra progreso, se realiza el envío al Google Form configurado y aparece confirmación visual limpiando el mensaje.
- **CA-04 · RF-03:** Dado un fallo de red al enviar, cuando el usuario pulsa Enviar, entonces no pierde el texto escrito y puede reintentar.

## Cómo se comprueba el comportamiento

| Criterio | Condiciones y pasos | Resultado esperado |
| --- | --- | --- |
| CA-01 | Abrir `Hoy`, pulsar icono de sugerencias en cabecera | Abre la pantalla de Sugerencias; barra inferior sigue con 4 pestañas. |
| CA-02 | Escribir `"Hola"` y comprobar botón Enviar; luego escribir >= 10 caracteres | Deshabilitado con < 10 caracteres; habilitado con >= 10 caracteres. |
| CA-03 | Enviar sugerencia válida con red disponible | Muestra progreso, confirma envío y limpia el campo de mensaje. |
| CA-04 | Simular error de envío/sin red en ViewModel y pantalla | Conserva el texto escrito y muestra mensaje de error reintentable. |

## Decisiones pendientes

- **Google Form destino:** Confirmar si creamos primero toda la pantalla con la URL/IDs configurables para que luego pegues los de tu Google Form (en 2 minutos te doy los pasos exactos para sacarlos de tu formulario).

<!-- ANTES DE SOLICITAR APROBACIÓN
Comprueba que el alcance está acordado, los flujos son coherentes, los puntos
mobile relevantes están cubiertos y cada requisito tiene criterios comprobables.
Resuelve las dudas y los marcadores pendientes. Mantén el diseño técnico en PLAN.md.
-->
