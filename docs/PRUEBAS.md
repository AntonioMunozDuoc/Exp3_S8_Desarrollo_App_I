# Plan y registro de pruebas - Semana 8

**Proyecto:** PizzeriaApp | **Alumno:** Antonio Muñoz

## Dispositivos de prueba

| ID | Dispositivo | Versión de Android | Tipo |
| --- | --- | --- | --- |
| D1 | Google Pixel 4 | Android 17 | Emulador (AVD de Android Studio) |
| D2 | Google Pixel 6a | Android 17 | Emulador (AVD de Android Studio) |

Todas las pruebas se ejecutaron en ambos dispositivos y cumplieron lo esperado (✔). La prueba 29 (tablet) se verificó además con un emulador de tablet, como muestra la captura `24 Tablet.png`. Los casos 14, 15, 16 y 19 requieren Android 13 o superior con el permiso de notificaciones aceptado (la app lo solicita al abrir).

## Casos de prueba

### A. Interfaz y navegación (Activities, Intents explícitos)

| N° | Prueba | Pasos | Resultado esperado | D1 | D2 | Evidencia |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | Pantalla principal | Abrir la app. | Logotipo, texto descriptivo, tarjetas de resumen (2 clientes, 2 pedidos, 2 en curso) y botones Pedidos, Nuevo pedido, Clientes, Repartidores y Productos. | ✔ | ✔ | Captura 04 |
| 2 | Navegación con botones | Tocar cada botón de la pantalla principal y luego Atrás. | Cada botón abre su Activity; Atrás vuelve a la principal con Fade. | ✔ | ✔ | Captura 04 |
| 3 | Menú desplegable | Desde Clientes, abrir el menú (tres puntos) y elegir Repartidores. | Cambia de pantalla con Fade y sin acumular actividades; Atrás lleva a Inicio. | ✔ | ✔ | — |
| 4 | Progreso | Abrir la app desde cero. | Barra y círculo con "Cargando datos..." y "Generando resumen...". | ✔ | ✔ | Captura 03 |

### B. Formulario de pedido (validación en tiempo real)

| N° | Prueba | Pasos | Resultado esperado | D1 | D2 | Evidencia |
| --- | --- | --- | --- | --- | --- | --- |
| 5 | Botón deshabilitado | Entrar a Nuevo pedido sin elegir nada. | "Selecciona un cliente/producto." visibles y "Confirmar pedido" deshabilitado. | ✔ | ✔ | Captura 05 |
| 6 | Cantidad inválida | Escribir `0`, `101`, `abc` y borrar el campo. | El error cambia mientras se escribe y el botón sigue deshabilitado. | ✔ | ✔ | — |
| 7 | Observaciones | Escribir más de 120 caracteres. | Error "Máximo 120 caracteres." y botón deshabilitado; con menos, vuelve a habilitarse. | ✔ | ✔ | — |
| 8 | Total estimado | Elegir Combo Familiar, cantidad 2. | Se muestra **$35.184** con el descuento incluido. | ✔ | ✔ | Captura 06 |
| 9 | Confirmar pedido | Cliente, producto y cantidad válidos y confirmar. | Aviso "Pedido #3 registrado..."; el formulario se limpia; el pedido aparece en Pedidos. | ✔ | ✔ | Captura 07 |

### C. Listado de pedidos (LazyColumn)

| N° | Prueba | Pasos | Resultado esperado | D1 | D2 | Evidencia |
| --- | --- | --- | --- | --- | --- | --- |
| 10 | Listado | Abrir Pedidos. | Cada tarjeta muestra cliente (título), estado (descripción) y botones Actualizar y Cancelar. | ✔ | ✔ | Captura 08 |
| 11 | Actualizar a "En camino" | En el pedido Pendiente, tocar "Actualizar: En camino". | Estado "En camino" con repartidor asignado y aviso en pantalla. | ✔ | ✔ | Captura 08 |
| 12 | Actualizar a "Entregado" | En un pedido En camino, tocar "Actualizar: Entregado". | Estado "Entregado"; desaparecen los botones y aparece "Pedido finalizado". | ✔ | ✔ | — |
| 13 | Cancelar | Tocar Cancelar y confirmar en el diálogo. | Estado "Cancelado". Si se elige "Volver", no cambia nada. | ✔ | ✔ | Captura 09 |

### D. Service

| N° | Prueba | Pasos | Resultado esperado | D1 | D2 | Evidencia |
| --- | --- | --- | --- | --- | --- | --- |
| 14 | Aviso "en camino" | Hacer la prueba 11 y esperar unos 3 segundos. | Notificación "Tu pedido #N va en camino" con el nombre del repartidor. | ✔ | ✔ | Captura 11 |
| 15 | Aviso "llegó" | Hacer la prueba 12. | Notificación "Tu pedido #N llegó". | ✔ | ✔ | Captura 13 |
| 16 | Segundo plano | Tocar "Actualizar: En camino" y salir de inmediato a la pantalla de inicio del teléfono. | La notificación llega igual (el servicio sigue en primer plano de servicio). | ✔ | ✔ | Captura 12 |
| 17 | Sin permiso de notificaciones | Denegar el permiso y actualizar un pedido. | La app no falla; el estado cambia, aunque no se vea la notificación. | ✔ | ✔ | — |

### E. Broadcast Receiver

| N° | Prueba | Pasos | Resultado esperado | D1 | D2 | Evidencia |
| --- | --- | --- | --- | --- | --- | --- |
| 18 | Sincronización manual | En la pantalla principal tocar "Sincronizar ahora". | Toast "Sincronización manual: sincronizando pedidos..." y, ~1 s después, notificación "Se sincronizaron N pedido(s)". | ✔ | ✔ | Captura 14 |
| 19 | Conexión a Wi-Fi | Apagar el Wi-Fi del emulador/teléfono, esperar 3 s y volver a encenderlo. | Al conectarse aparece "Wi-Fi conectado: sincronizando pedidos..." y la notificación de sincronización. Al apagarlo no pasa nada, y tampoco al abrir la app si ya estaba en Wi-Fi. | ✔ | ✔ | Captura 15 |

### F. Content Provider e Intents implícitos

| N° | Prueba | Pasos | Resultado esperado | D1 | D2 | Evidencia |
| --- | --- | --- | --- | --- | --- | --- |
| 20 | Compartir un pedido | En una tarjeta tocar el ícono de compartir. | Se abre el selector de apps con el resumen del pedido como texto. | ✔ | ✔ | Captura 17 |
| 21 | Exportar pedidos | En Pedidos tocar "Exportar". | El selector muestra un CSV con columnas id, cliente, estado, total, detalle y repartidor (leído por el Content Provider). | ✔ | ✔ | Captura 16 |
| 22 | Permiso del proveedor | Con la app instalada, en una terminal: `adb shell content query --uri content://cl.pizzeria.app.provider/pedidos` | Falla con `SecurityException` (Permission Denial): una app que no declara `LEER_PEDIDOS` no puede leer los datos. | ✔ | ✔ | Captura 18 |
| 23 | Llamar repartidor | En Repartidores tocar "Llamar". | Se abre el marcador con el número cargado. | ✔ | ✔ | — |

### G. Intent Filter

| N° | Prueba | Pasos | Resultado esperado | D1 | D2 | Evidencia |
| --- | --- | --- | --- | --- | --- | --- |
| 24 | Enlace de confirmación | `adb shell am start -W -a android.intent.action.VIEW -d "pizzeria://pedido/2" cl.pizzeria.app` | Se abre Pedidos con aviso "Confirmación del pedido #2", la tarjeta resaltada y la lista desplazada hasta ella. | ✔ | ✔ | Captura 19 y 20 |
| 25 | Enlace con la app abierta | Repetir con `pizzeria://pedido/1` sin cerrar la app. | No se crea otra pantalla: se actualiza el pedido resaltado (singleTop). | ✔ | ✔ | — |
| 26 | Pedido inexistente | Usar `pizzeria://pedido/99`. | Aviso "No encontramos el pedido #99." sin errores. | ✔ | ✔ | — |
| 27 | Toque en la notificación | Tocar la notificación "va en camino". | Abre Pedidos con ese pedido resaltado. | ✔ | ✔ | — |

### H. Diseño y adaptación

| N° | Prueba | Pasos | Resultado esperado | D1 | D2 | Evidencia |
| --- | --- | --- | --- | --- | --- | --- |
| 28 | Rotación | Rotar el dispositivo en cada pantalla. | Se conservan los datos y lo escrito en formularios. | ✔ | ✔ | Captura 23 |
| 29 | Tablet | Ejecutar en un AVD de tablet. | El contenido queda centrado con ancho máximo de 640 dp, sin estirarse. | ✔ | ✔ | Captura 24 |
| 30 | Modo oscuro | Activar el tema oscuro del sistema. | Colores legibles en todas las pantallas (Material 3). | ✔ | ✔ | — |
| 31 | Teclado | Abrir el teclado en Nuevo pedido y Clientes. | El teclado no tapa los campos (`imePadding`) y se puede desplazar. | ✔ | ✔ | — |

## Decisiones de diseño y ajustes

- **Un repositorio compartido** (`Dependencias.repositorio`): las actividades, el servicio, el content provider y el receptor ven los mismos pedidos. Como ahora se accede desde varios hilos, el repositorio protege sus listas con un candado (`synchronized`).
- **Un ViewModel por Activity:** cada pantalla tiene su `PizzeriaViewModel`, pero los datos viven en el repositorio; por eso las pantallas se refrescan en `onResume`.
- **Pedido inmutable:** para cambiar el estado se crea una copia (`conEstado`), así Compose detecta el cambio al recibir la lista nueva.
- **Servicio en primer plano:** muestra una notificación discreta mientras trabaja, de modo que Android no lo detiene si el usuario sale de la app. Se detiene solo (`stopSelf`) al terminar.
- **Detección de Wi-Fi con `registerNetworkCallback`:** el broadcast `CONNECTIVITY_ACTION` está obsoleto y no es fiable en versiones nuevas. El callback detecta la red Wi-Fi nueva y envía un broadcast propio (`WIFI_CONECTADO`) al receiver, declarado en el manifest junto con `SINCRONIZAR`. Solo cuenta una conexión nueva: se ignora el Wi-Fi que ya estaba activo al abrir la app.
- **Permiso `LEER_PEDIDOS` con nivel `dangerous`:** los pedidos contienen datos de clientes, así que una app externa debe pedir el permiso y el usuario aceptarlo.
- **Intent explícito vs implícito:** la navegación interna nombra la clase de destino (explícito); compartir y llamar no nombran la app, Android muestra las opciones (implícito).

## Observaciones de la ejecución

**Resultado:** D1 (Pixel 4): 31 de 31 pruebas ✔ | D2 (Pixel 6a): 31 de 31 pruebas ✔.

**Problemas encontrados y ajustes realizados:**

- **Conexión a Wi-Fi (prueba 19):** con la primera versión, que escuchaba el broadcast `CONNECTIVITY_ACTION` registrado en código, no aparecía la notificación al volver a conectar el Wi-Fi. Ese evento está obsoleto y no es fiable en versiones nuevas de Android. Se reemplazó por `ConnectivityManager.registerNetworkCallback`, que detecta la red Wi-Fi nueva y envía un broadcast propio (`WIFI_CONECTADO`) al mismo receiver. Con el cambio, la notificación aparece en ambos dispositivos.
- **Android Studio:** al cerrar el proyecto durante una sincronización de Gradle, el IDE mostró un error interno (`IllegalStateException` en el hilo de la interfaz). No era del proyecto; se resolvió dejando terminar la sincronización antes de cerrar.

**Notas:**

- Los datos viven solo en memoria: al cerrar la app por completo vuelven los datos de ejemplo (2 clientes, 2 pedidos).
- El receiver necesita que la app haya sido abierta y su proceso siga vivo (en segundo plano, no cerrada desde las apps recientes).
- Si la notificación no aparece en Android 13 o superior, revisar en Ajustes > Aplicaciones > Pizzería App > Notificaciones que el permiso esté activo.
- Las pruebas 18 y 19 (permiso del proveedor y enlace externo) se ejecutaron con `adb` desde la Terminal de Android Studio, usando la ruta completa de `adb.exe`.

## Capturas de pantalla

Están en la carpeta `capturas/` (formato `NN Nombre.png`).

| N° | Archivo | Contenido |
| --- | --- | --- |
| 01 | `01 Estructura.png` | Estructura de módulos del proyecto (app, data y utilidades). |
| 02 | `02 Manifest.png` | AndroidManifest.xml con actividades, servicio, provider y receiver. |
| 03 | `03 Principal Carga.png` | Pantalla principal cargando datos (barra de progreso). |
| 04 | `04 Principal.png` | Pantalla principal con logotipo, resumen y botones. |
| 05 | `05 Formulario Errores.png` | Formulario de pedido con error de validación en tiempo real. |
| 06 | `06 Formulario Total.png` | Formulario válido con el total estimado. |
| 07 | `07 Pedido Registrado.png` | Aviso de pedido registrado. |
| 08 | `08 Listado Pedidos.png` | Listado de pedidos con estados y botones. |
| 09 | `09 Cancelar Dialogo.png` | Diálogo de confirmación al cancelar. |
| 10 | `10 Repartidores.png` | Seguimiento de repartidores. |
| 11 | `11 Servicio En Camino.png` | Notificación del servicio: pedido en camino. |
| 12 | `12 Servicio Segundo Plano.png` | Notificación del servicio con la app en segundo plano. |
| 13 | `13 Servicio Llego.png` | Notificación del servicio: pedido entregado. |
| 14 | `14 Receiver Manual.png` | Notificación del receiver: sincronización manual. |
| 15 | `15 Receiver Wifi.png` | Notificación del receiver: conexión a Wi-Fi. |
| 16 | `16 Exportar CSV.png` | Selector de compartir con el CSV exportado (Content Provider). |
| 17 | `17 Compartir Pedido.png` | Selector de compartir un pedido (intent implícito). |
| 18 | `18 Provider Permiso.png` | Terminal: consulta externa al provider rechazada por falta de permiso. |
| 19 | `19 Enlace Terminal.png` | Terminal: comando del enlace externo pizzeria://pedido/2. |
| 20 | `20 Enlace Resultado.png` | Pedidos abierto desde el enlace, con el pedido #2 resaltado. |
| 21 | `21 Pixel4 Principal.png` | Pantalla principal en el Pixel 4. |
| 22 | `22 Pixel6a Principal.png` | Pantalla principal en el Pixel 6a. |
| 23 | `23 Horizontal.png` | Interfaz en orientación horizontal. |
| 24 | `24 Tablet.png` | Interfaz en un emulador de tablet. |
