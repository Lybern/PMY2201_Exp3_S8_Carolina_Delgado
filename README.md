# AppVeterinaria — Evaluación Sumativa Semana 8 (PMY2201)
**Actividad:** Aplicando Android UI y conceptos fundamentales de Android  
**Estudiante:** Carolina Delgado  
**Asignatura:** Desarrollo de Aplicaciones Móviles I (PMY2201) — Duoc UC Online

Aplicación Android para la gestión de una **Clínica Veterinaria** desarrollada en **Kotlin**, **Jetpack Compose** y **Material Theme 3**, integrando los cuatro componentes fundamentales de Android (**Activities**, **Service**, **Content Provider** y **Broadcast Receiver**), **Intents explícitos/implícitos e Intent Filters**, y consolidando las mejoras arquitectónicas de MVVM + SOLID retroalimentadas en la Semana 7.

---

## 1. Mejoras aplicadas según retroalimentación de Semana 7

| Observación docente (Semana 7) | Mejora implementada (Semana 8) |
|---|---|
| La vista creaba ViewModels pasando `ClienteRepositoryLocal` y `PedidoRepositoryLocal` directamente. | Se creó `VeterinariaApplication` + `AppContainer` + `VeterinariaViewModelFactory` (`di/AppContainer.kt`). Ninguna pantalla ni `Activity` importa repositorios concretos. |
| La vista llamaba a `mainVm.refrescarDatos()` y `registroVm.refrescarDatos()` manualmente. | Los repositorios (`ClienteRepository`, `PedidoRepository`, `ProductoRepository`) exponen `StateFlow`. Los ViewModels combinan flujos reactivos y las pantallas se actualizan automáticamente con `collectAsState()`. Se eliminó `refrescarDatos()`. |
| `RegistroViewModel` tenía 466 líneas y mezclaba clientes, mascotas, carrito, pedidos y filtros. | Se dividió según SRP en `ClientesViewModel`, `NuevoPedidoViewModel` y `PedidosViewModel`, manteniendo `MainViewModel` y `ConsultaViewModel` enfocados. |
| `delayMs` estaba en la interfaz `ClienteRepository` (la simulación de espera es de presentación). | Se eliminó `delayMs` de `ClienteRepository` y `PedidoRepository`. Toda demora simulada de carga reside exclusivamente en los ViewModels (`demoraSimuladaMs`). |
| Las pantallas eran muy largas (`MainScreen.kt` tenía ~700 líneas). | Se modularizaron tarjetas y formularios en `view/components/` (`MainCards.kt`, `BannerSistemaCard.kt`, `PedidoExpandibleCard.kt`, `FormularioClienteCards.kt`, `SelectorClienteMascotaCard.kt`, `ProductoItemCard.kt`). Todas las pantallas quedaron entre 199 y 330 líneas. |

---

## 2. Componentes fundamentales de Android implementados

1. **Activities (3 actividades independientes declaradas en `AndroidManifest.xml`):**
   - `MainActivity` (`LAUNCHER`): Panel principal con logotipo vectorial (`Image`), resumen reactivo, alertas en vivo del sistema, menú superior/barra inferior y navegación explícita hacia las actividades secundarias. Registra trazas del ciclo de vida en Logcat (`CicloVida`).
   - `NuevoPedidoActivity`: Formulario independiente de creación de pedido con `OutlinedTextField`, validaciones en tiempo real (dirección, cantidad 1–10 y observaciones), cálculo de IVA 19%, confirmación y compartición del comprobante.
   - `SeguimientoPedidosActivity`: Listado dinámico de pedidos (`LazyColumn`), filtros por estado, botones para avanzar etapa o cancelar pedido, consulta/exportación vía `ContentProvider` y monitor en vivo del `Service` y `BroadcastReceiver`.
2. **Service (`service/PedidoNotificacionService.kt`):**
   - Servicio en segundo plano (`foregroundServiceType="dataSync"`, corrutinas `Dispatchers.IO`) que envía notificaciones automáticas del sistema (`NotificationChannel`) cuando un pedido se registra, pasa a *En camino*, se completa o se cancela, y ejecuta sincronización en segundo plano incluso al minimizar la app.
3. **Content Provider (`provider/PedidosContentProvider.kt`):**
   - Respaldado por SQLite (`PedidosDatabaseHelper`, `PedidosContract`) en `content://com.example.appveterinaria.provider/pedidos`.
   - Implementa CRUD completo (`query`, `insert`, `update`, `delete`, `getType`, `UriMatcher` y `notifyChange`).
   - Protegido en `AndroidManifest.xml` con permisos personalizados `com.example.appveterinaria.permission.READ_PEDIDOS` y `com.example.appveterinaria.permission.WRITE_PEDIDOS`.
4. **Broadcast Receiver (`receiver/SistemaEventosReceiver.kt`):**
   - Escucha eventos del sistema (`ACTION_AIRPLANE_MODE_CHANGED`, `CONNECTIVITY_CHANGE` para Wi-Fi, `ACTION_BATTERY_LOW`) y el broadcast interno `ACTION_PEDIDO_ACTUALIZADO`.
   - Declarado con `<intent-filter>` en `AndroidManifest.xml` y registrado dinámicamente en el ciclo de vida (`ContextCompat.registerReceiver` / `unregisterReceiver`) para compatibilidad con Android 12–16. Cuando detecta conexión Wi-Fi o reconexión tras modo avión, dispara automáticamente `PedidoNotificacionService`.

---

## 3. Intents explícitos, implícitos e Intent Filters

- **Intents explícitos:** navegación desde `MainActivity` hacia `NuevoPedidoActivity` (enviando `EXTRA_CLIENTE_ID` y `EXTRA_PRODUCTO_ID`) y hacia `SeguimientoPedidosActivity` (enviando `EXTRA_FILTRO_INICIAL` o `EXTRA_PEDIDO_ID`), centralizados en `intent/IntentExtras.kt`.
- **Intents implícitos:**
  - `Intent.ACTION_SEND` (`text/plain`) con `Intent.createChooser(...)` para compartir el comprobante del pedido o la exportación obtenida desde `PedidosContentProvider` (correo, WhatsApp, mensajería).
  - `Intent.ACTION_DIAL` (`tel:...`) para abrir el marcador telefónico con el número del cliente.
- **Intent Filters configurados (`AndroidManifest.xml`):**
  - `NuevoPedidoActivity` (`ACTION_SEND`, `CATEGORY_DEFAULT`, `text/plain`): permite recibir texto compartido desde otras apps para precargar un nuevo pedido.
  - `SeguimientoPedidosActivity` (`ACTION_VIEW`, `CATEGORY_DEFAULT`, `CATEGORY_BROWSABLE`, `appveterinaria://pedido`): abre la app directamente desde un enlace externo de confirmación de pedido.

---

## 4. Estructura modular del proyecto

```text
AppVeterinaria/
├── core/                              # Utilidades puras (Formato, Seguridad SHA-256, Validaciones en tiempo real)
├── datos/                             # Capa Model (Kotlin puro + StateFlow reactivo, sin delayMs)
│   ├── model/                         # Cliente, Mascota, Consulta, Producto, Pedido (+ CANCELADO y comprobante), ResumenVeterinaria
│   └── repository/                    # Interfaces + implementaciones reactivas locales
└── app/                               # Capa Android, ViewModel y View (Jetpack Compose + Material Theme 3)
    ├── VeterinariaApplication.kt      # Inicialización DI, canal notificaciones y sync SQLite del ContentProvider
    ├── di/AppContainer.kt             # AppContainer + VeterinariaViewModelFactory
    ├── intent/IntentExtras.kt         # Claves de Intents explícitos y helpers de Intents implícitos
    ├── service/PedidoNotificacionService.kt
    ├── provider/                      # PedidosContract, PedidosDatabaseHelper, PedidosContentProvider
    ├── receiver/                      # SistemaEventosReceiver, MonitorSistema
    ├── MainActivity.kt
    ├── NuevoPedidoActivity.kt
    ├── SeguimientoPedidosActivity.kt
    ├── viewmodel/                     # MainViewModel, ClientesViewModel, ConsultaViewModel, NuevoPedidoViewModel, PedidosViewModel
    └── view/                          # Pantallas cortas + view/components/ + view/theme/ + view/navigation/
```

---

## 5. Pruebas y verificación

### Suite de pruebas unitarias e integración (35 pruebas — 0 fallos)
> **Nota para Windows:** si el proyecto se encuentra en una carpeta con tildes (ej. `móviles`), ejecute Gradle desde Android Studio o una ruta sin tildes para evitar limitaciones del `@argfile` de JUnit en Windows.

```bash
cd AppVeterinaria
./gradlew :core:testDebugUnitTest :datos:testDebugUnitTest :app:testDebugUnitTest
```

### Pruebas instrumentadas en emulador (`ComponentesAndroidInstrumentedTest`)
```bash
./gradlew :app:connectedDebugAndroidTest
```

### Comandos ADB para validar componentes en el emulador
```bash
# 1. Probar Intent Filter ACTION_SEND (abre NuevoPedidoActivity con texto precargado)
adb shell am start -a android.intent.action.SEND -t text/plain --es android.intent.extra.TEXT "Vacuna para Luna a las 16:00"

# 2. Probar Intent Filter ACTION_VIEW (abre SeguimientoPedidosActivity desde enlace externo)
adb shell am start -a android.intent.action.VIEW -d "appveterinaria://pedido/PED-10"

# 3. Consultar el Content Provider real desde consola
adb shell content query --uri content://com.example.appveterinaria.provider/pedidos

# 4. Ver trazas en Logcat de Activities, Service, BroadcastReceiver y ContentProvider
adb logcat -s CicloVida PedidoService EventosSistema PedidosProvider
```

---

## 6. Evidencias visuales

Las 12 capturas de la ejecución en emulador (`Pixel 5 · API 35`) y Android Studio se encuentran en [`evidencias/`](evidencias/):

1. `01a_AndroidManifest_Activities_IntentFilters.jpg` — Declaración de las 3 Activities e Intent Filters (`MAIN/LAUNCHER`, `ACTION_SEND`, `ACTION_VIEW`).
2. `01b_AndroidManifest_Service_Provider_Receiver.jpg` — Declaración de `PedidoNotificacionService`, `PedidosContentProvider` (con permisos `READ_PEDIDOS`/`WRITE_PEDIDOS`) y `SistemaEventosReceiver`.
3. `02_MainActivity_UI_Material3.jpg` — Pantalla principal con logotipo vectorial, banner de `BroadcastReceiver`, resumen reactivo y estructura modular MVVM.
4. `03_NuevoPedidoActivity_Validaciones.png` — Formulario de `NuevoPedidoActivity` con validaciones en tiempo real en `OutlinedTextField` y botón deshabilitado ante errores.
5. `04a_NuevoPedido_Confirmado_Notificacion.png` — Confirmación de pedido con comprobante y notificación en segundo plano del `PedidoNotificacionService`.
6. `04b_IntentImplicito_Compartir_y_IntentFilter.png` — Intent implícito `ACTION_SEND` (`createChooser`) y presencia de `AppVeterinaria` como destino válido del Intent Filter.
7. `05a_Seguimiento_ContentProvider_y_Bitacora.jpg` — Consulta real de `PedidosContentProvider` vía `ContentResolver` y bitácora viva de `Service` + `BroadcastReceiver`.
8. `05b_Seguimiento_LazyColumn_Actualizar_Cancelar.png` — Listado dinámico `LazyColumn` con filtros, progreso y botones de avanzar estado, cancelar, compartir y llamar.
9. `06a_Service_Notificacion_SegundoPlano.png` — Notificación del sistema emitida por `PedidoNotificacionService` durante sincronización en segundo plano.
10. `06b_BroadcastReceiver_ModoAvion.png` — Reacción en tiempo real de `SistemaEventosReceiver` al activar Modo Avión y sincronización reactiva de métricas por `StateFlow`.
11. `07_Pruebas_Instrumentadas_Provider_IntentFilters.jpg` — Ejecución exitosa (`2/2 passed`, `BUILD SUCCESSFUL`) de `ComponentesAndroidInstrumentedTest` en `Pixel 5`.
12. `08_UI_Responsiva_Horizontal.jpg` — Validación de adaptabilidad y diseño responsivo Material Theme 3 en orientación horizontal.
