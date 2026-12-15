# Checklist de Evidencias Visuales (Semana 8)

Guarda en esta carpeta (`evidencias/`) las capturas tomadas en Android Studio y el emulador (`Pixel_5`) antes de comprimir el archivo ZIP final para AVA:

1. `01_AndroidManifest_Componentes.png` — Vista de `AndroidManifest.xml` mostrando las 3 Activities, Intent Filters, Service, Content Provider con permisos y Broadcast Receiver.
2. `02_MainActivity_UI_Material3.png` — Pantalla principal con el logotipo vectorial (`Image`), banner de BroadcastReceiver, resumen reactivo y botones de navegación.
3. `03_NuevoPedidoActivity_Validaciones.png` — Formulario de `NuevoPedidoActivity` mostrando `OutlinedTextField` con error de validación en tiempo real (ej. cantidad `25` o dirección corta) y botón deshabilitado.
4. `04_NuevoPedido_Confirmado_Compartir.png` — Pedido confirmado + hoja de compartir del Intent implícito (`ACTION_SEND` con `createChooser`).
5. `05_SeguimientoActivity_LazyColumn_Provider.png` — `SeguimientoPedidosActivity` mostrando la lista `LazyColumn` con botones Actualizar/Cancelar y la consulta al `PedidosContentProvider`.
6. `06_Service_Notificacion_y_BroadcastReceiver.png` — Notificación del `PedidoNotificacionService` en el emulador y/o banner del `SistemaEventosReceiver` al activar Modo Avión / Wi-Fi (junto con Logcat filtrado por `PedidoService` y `EventosSistema`).
7. `07_IntentFilter_EnlaceExterno_y_Pruebas.png` — Resultado de las 35 pruebas unitarias en verde en Android Studio y apertura por Intent Filter (`appveterinaria://pedido/PED-10` o `ACTION_SEND`).
