# PizzeriaApp - Aplicando Android UI (PMY2201)

**Alumno:** Antonio Muñoz

**Asignatura:** Desarrollo App Móviles I (PMY2201) - Duoc UC

**Evaluación:** Actividad sumativa Experiencia 3, Semana 8 ("Aplicando Android UI")

**Repositorio:** https://github.com/AntonioMunozDuoc/Exp3_S8_Desarrollo_App_I

Continuación de la app de la Semana 6. Ahora la pizzería se divide en **varias Activities** conectadas con **Intents**, y suma un **Service** que avisa a los clientes, un **Content Provider** que comparte los pedidos y un **Broadcast Receiver** que sincroniza al conectarse a Wi-Fi. La interfaz usa **Jetpack Compose y Material Theme 3**.

## Tecnologías

| Tecnología | Uso en el proyecto |
| --- | --- |
| Kotlin 2.1 | Lenguaje de toda la aplicación. |
| Jetpack Compose + Material 3 | Interfaz: `Scaffold`, `TopAppBar`, `Card`, `LazyColumn`, `OutlinedTextField`, `AlertDialog`, botones y `Image`. |
| ViewModel + LiveData | Estado de cada pantalla (`observeAsState`). |
| Kotlin Coroutines | Tareas asíncronas con demora simulada y trabajo del servicio y del receptor. |
| Componentes Android | Activity, Service (foreground), ContentProvider, BroadcastReceiver, Intents e Intent Filters. |
| Gradle (Kotlin DSL + version catalog) | Construcción y modularización. |

## Estructura

```
PizzeriaApp/
├── app/                              MÓDULO UI y componentes Android
│   └── src/main/kotlin/cl/pizzeria/app/
│       ├── PizzeriaApplication.kt    (crea canales de notificación y registra el receiver de Wi-Fi)
│       ├── Dependencias.kt           (repositorio único compartido por todos los componentes)
│       ├── ActividadBase.kt          (tema, ViewModel y refresco en onResume)
│       ├── MainActivity.kt           (pantalla principal)
│       ├── PedidosActivity.kt        (listado de pedidos + Intent Filter de enlace externo)
│       ├── NuevoPedidoActivity.kt    (formulario de pedido)
│       ├── ClientesActivity.kt, ProductosActivity.kt, RepartidoresActivity.kt
│       ├── Compartir.kt              (intents implícitos: compartir, exportar, llamar)
│       ├── servicio/SeguimientoPedidosService.kt
│       ├── proveedor/PedidosProvider.kt
│       ├── receptor/ConexionWifiReceiver.kt
│       ├── notificaciones/Notificaciones.kt
│       ├── viewmodel/PizzeriaViewModel.kt
│       └── ui/                       (MarcoPantalla, Pantalla*, Componentes, theme)
├── data/                             MÓDULO DE DATOS (Kotlin puro)
│   └── Cliente, Producto, Pedido (+EstadoPedido), Repartidor, ResumenPizzeria, PizzeriaRepository
├── utilidades/                       MÓDULO DE UTILIDADES (validaciones, precios, texto, registro)
└── docs/PRUEBAS.md                   (plan y registro de pruebas)
```

Dependencias entre módulos: `:app` → `:data` y `:utilidades`; `:data` → `:utilidades`.

## Cumplimiento de los requerimientos

### Paso 1: integración de conceptos Android

| Requerimiento | Dónde se implementa |
| --- | --- |
| **Activity:** funcionalidades en distintas actividades. | Seis actividades: `MainActivity`, `PedidosActivity`, `NuevoPedidoActivity`, `ClientesActivity`, `ProductosActivity` y `RepartidoresActivity` (seguimiento de repartidores). Todas heredan de `ActividadBase`. |
| **Activity:** intents explícitos para navegar. | `abrirPantalla()` en `ui/Pantalla.kt` crea `Intent(context, destino.destino)` con la clase exacta; lo usan los botones de la pantalla principal, el botón "Nuevo pedido" y el menú desplegable. |
| **Service:** avisos automáticos cuando el pedido va en camino o llegó. | `SeguimientoPedidosService`. Al pulsar "Actualizar" en un pedido (pasa a *En camino* o *Entregado*), `PedidosActivity` lo inicia y a los 3 s publica la notificación al cliente con el nombre del repartidor y el total. |
| **Service:** funciona con la app en segundo plano. | Es un *foreground service* (`foregroundServiceType="dataSync"` y permisos `FOREGROUND_SERVICE` y `FOREGROUND_SERVICE_DATA_SYNC`): muestra una notificación discreta mientras trabaja, por lo que Android no lo detiene al salir de la app. Se detiene solo con `stopSelf(startId)`. |
| **Content Provider:** compartir pedidos con otras apps. | `PedidosProvider` (autoridad `cl.pizzeria.app.provider`), URIs `/pedidos` y `/pedidos/{id}`, solo lectura (`MatrixCursor`). La app lo usa en "Exportar" para generar un CSV. |
| **Content Provider:** permisos. | `<permission cl.pizzeria.app.permission.LEER_PEDIDOS>` con nivel `dangerous` y `android:readPermission` en el `<provider>`. |
| **Broadcast Receiver:** responder a eventos del sistema. | `ConexionWifiReceiver` atiende el aviso de conexión a una red Wi-Fi nueva y, sincroniza los pedidos, muestra un Toast y publica una notificación. |
| **Broadcast Receiver:** Intent Filter. | En el manifest, `<intent-filter>` con las acciones propias `cl.pizzeria.app.action.WIFI_CONECTADO` y `cl.pizzeria.app.action.SINCRONIZAR`. La primera la envía `vigilarWifi()` cuando el sistema avisa de una red Wi-Fi nueva (con `registerNetworkCallback`, la forma vigente; el broadcast `CONNECTIVITY_ACTION` está obsoleto); la segunda, el botón "Sincronizar ahora". |

### Paso 2: diseño de UI con Compose y Material 3

| Requerimiento | Dónde se implementa |
| --- | --- |
| **Pantalla principal:** botones, imagen y texto. | `PantallaInicio.kt`: `Image` con el logotipo (`res/drawable/logo_pizzeria.xml`), `Text` con el resumen de la app, tarjetas con totales y botones hacia Pedidos, Nuevo pedido, Clientes, Repartidores y Productos. Usa `Column`, `Row` y `Card`. |
| **Formulario de pedido:** `OutlinedTextField`, botón de confirmar y validaciones en tiempo real. | `PantallaNuevoPedido.kt`: los errores se calculan en cada cambio (`validarCantidad`, límite de 120 caracteres en observaciones); el botón "Confirmar pedido" solo se habilita si todo es válido y se muestra el total estimado con descuento. |
| **Listado de pedidos con `LazyColumn`:** título, descripción y botón actualizar/cancelar. | `PantallaPedidos.kt`: cada `Card` tiene el nombre del cliente (título), el estado (descripción), el botón "Actualizar: *siguiente estado*" y "Cancelar" (con diálogo de confirmación). |

### Paso 3: Intents

| Requerimiento | Dónde se implementa |
| --- | --- |
| **Explícitos:** navegar entre actividades. | `abrirPantalla()` / `navegarDesdeMenu()` y `SeguimientoPedidosService.iniciar()` (también explícito, nombra la clase del servicio). |
| **Implícitos:** compartir un pedido. | `compartirTexto()` en `Compartir.kt` (`ACTION_SEND` + `createChooser`): correo, mensajes, etc. También "Exportar" (CSV) y "Llamar" al repartidor (`ACTION_DIAL`). |
| **Intent Filter:** abrir la app desde una acción externa. | `PedidosActivity` declara `VIEW` + `BROWSABLE` para `pizzeria://pedido/{id}`; abre el listado con ese pedido resaltado. Las notificaciones del servicio usan el mismo enlace. |

### Pasos 4 y 5: pruebas y entrega

- Plan y registro de pruebas: `docs/PRUEBAS.md` (31 casos ejecutados en dos emuladores de Android Studio: **Google Pixel 4** y **Google Pixel 6a**, ambos con **Android 17**; todos cumplidos). Incluye los comandos `adb` usados para el enlace externo y el permiso del proveedor.
- Capturas de pantalla en la carpeta `capturas/` (24 imágenes, formato `NN Nombre.png`):

| Grupo de la pauta | Capturas |
| --- | --- |
| Estructura del proyecto | `01 Estructura`, `02 Manifest` |
| Actividades principales funcionando | `03 Principal Carga`, `04 Principal`, `05 Formulario Errores`, `06 Formulario Total`, `07 Pedido Registrado`, `08 Listado Pedidos`, `09 Cancelar Dialogo`, `10 Repartidores` |
| Servicio y Broadcast Receiver en acción | `11 Servicio En Camino`, `12 Servicio Segundo Plano`, `13 Servicio Llego`, `14 Receiver Manual`, `15 Receiver Wifi` |
| Content Provider e Intents | `16 Exportar CSV`, `17 Compartir Pedido`, `18 Provider Permiso`, `19 Enlace Terminal`, `20 Enlace Resultado` |
| UI limpia y adaptable | `21 Pixel4 Principal`, `22 Pixel6a Principal`, `23 Horizontal`, `24 Tablet` |

## Modelo y reglas de negocio

- **Estados del pedido:** Pendiente → En camino → Entregado. Se puede cancelar mientras no esté finalizado. Al pasar a *En camino* se asigna el repartidor con menos entregas en curso.
- **Clientes:** dos clientes son iguales si coinciden nombre y correo (sin distinguir mayúsculas ni espacios); el registro rechaza duplicados.
- **Productos:** `Producto` incluye `descuento` (0.15 en *Gourmet Trufa*, 0.20 en *Combo Familiar*). El total descuenta la promoción de cada producto.
- **Validaciones (módulo :utilidades):** nombre, correo, teléfono (`+XX (XXX) XXX-XXXX`), dirección y cantidad (1 a 100).
- **Datos iniciales:** 2 clientes, 3 repartidores y 2 pedidos (uno pendiente y uno en camino).

## Instalación y uso

Requisitos: Android Studio reciente, SDK 36, JDK 17 a 23 y un emulador o teléfono con depuración USB. Para ver las notificaciones se necesita **Android 13 o superior** (probado en Android 17) y aceptar el permiso que pide la app al abrir.

1. Clonar el repositorio en una ruta **sin tildes ni "ñ"** (por ejemplo `C:\Proyectos`):
   ```
   git clone https://github.com/AntonioMunozDuoc/Exp3_S8_Desarrollo_App_I.git
   ```
2. En Android Studio: **File > Open** y elegir la carpeta que contiene `settings.gradle.kts`. Esperar a que termine la sincronización de Gradle (sin cerrar el proyecto).
3. Seleccionar el emulador o el teléfono y presionar **Run**.

### Cómo probar los componentes

1. **Activities e intents:** en la pantalla principal tocar cada botón; con Atrás se vuelve.
2. **Formulario:** en *Nuevo pedido* elegir cliente y producto, y escribir `0`, `101` o `abc` en la cantidad para ver los errores al instante. Con *Combo Familiar* x2 el total es $35.184.
3. **Service:** en *Pedidos*, tocar "Actualizar: En camino" y, si se quiere, salir a la pantalla de inicio del teléfono; a los 3 s llega la notificación "Tu pedido #N va en camino".
4. **Broadcast Receiver:** tocar "Sincronizar ahora", o con la app abierta o en segundo plano (sin cerrarla desde recientes) apagar el Wi-Fi, esperar unos segundos y volver a encenderlo.
5. **Content Provider:** en *Pedidos* tocar "Exportar". Desde una terminal, `adb shell content query --uri content://cl.pizzeria.app.provider/pedidos` debe fallar con `SecurityException`, porque el permiso protege los datos.
6. **Intent Filter:** `adb shell am start -W -a android.intent.action.VIEW -d "pizzeria://pedido/2" cl.pizzeria.app`.

Más casos en `docs/PRUEBAS.md`.
