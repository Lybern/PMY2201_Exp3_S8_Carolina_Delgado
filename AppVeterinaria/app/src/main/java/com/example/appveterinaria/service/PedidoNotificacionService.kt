package com.example.appveterinaria.service

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.appveterinaria.R
import com.example.appveterinaria.intent.IntentExtras
import com.example.appveterinaria.model.Pedido
import com.example.appveterinaria.provider.PedidosContract
import com.example.appveterinaria.provider.PedidosDatabaseHelper
import com.example.appveterinaria.receiver.MonitorSistema
import com.example.appveterinaria.repository.PedidoRepositoryLocal
import com.example.appveterinaria.util.clp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Servicio en segundo plano (Started / Foreground DataSync Service) encargado de:
 * 1. Enviar notificaciones automáticas a clientes cuando su pedido es registrado, está en camino,
 *    completado o cancelado (incluso si la app pasa a segundo plano).
 * 2. Sincronizar los pedidos locales con el ContentProvider SQLite cuando el BroadcastReceiver
 *    detecta conexión Wi-Fi o cuando el usuario solicita sincronización manual.
 */
class PedidoNotificacionService : Service() {

    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(serviceJob + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        asegurarCanalNotificaciones(this)
        Log.d(TAG, "onCreate: PedidoNotificacionService creado")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val accion = intent?.action ?: IntentExtras.ACCION_SINCRONIZAR_PEDIDOS
        Log.d(TAG, "onStartCommand: accion=$accion, startId=$startId")

        when (accion) {
            IntentExtras.ACCION_NOTIFICAR_PEDIDO -> {
                val codigo = intent?.getStringExtra(IntentExtras.EXTRA_PEDIDO_CODIGO) ?: "N/A"
                val cliente = intent?.getStringExtra(IntentExtras.EXTRA_PEDIDO_CLIENTE) ?: "Cliente"
                val estado = intent?.getStringExtra(IntentExtras.EXTRA_PEDIDO_ESTADO) ?: "Actualizado"
                val total = intent?.getStringExtra(IntentExtras.EXTRA_PEDIDO_TOTAL) ?: ""

                promoverAForegroundSeguro(
                    titulo = "Procesando notificación de pedido #$codigo",
                    contenido = "Preparando aviso de estado ($estado) para $cliente..."
                )

                serviceScope.launch {
                    try {
                        MonitorSistema.registrarEstadoServicio(
                            enEjecucion = true,
                            mensaje = "Enviando notificación en segundo plano para pedido #$codigo ($estado)..."
                        )
                        // Simula procesamiento en segundo plano (sigue corriendo aunque la app se minimice)
                        delay(1400L)

                        val titulo = "Pedido #$codigo · $estado"
                        val detalle = buildString {
                            append("Hola $cliente, tu pedido veterinario ahora está: $estado.")
                            if (total.isNotBlank()) append(" Total: $total.")
                        }

                        publicarNotificacionPedido(
                            notificationId = codigo.hashCode(),
                            titulo = titulo,
                            contenido = detalle,
                            codigoPedido = codigo
                        )

                        // Emite broadcast interno para que el BroadcastReceiver confirme la recepción
                        val broadcast = Intent(IntentExtras.ACCION_BROADCAST_PEDIDO_ACTUALIZADO).apply {
                            setPackage(packageName)
                            putExtra(IntentExtras.EXTRA_PEDIDO_CODIGO, codigo)
                            putExtra(IntentExtras.EXTRA_PEDIDO_ESTADO, estado)
                        }
                        sendBroadcast(broadcast)

                        Log.d(TAG, "Notificación enviada -> $titulo | $detalle")
                        MonitorSistema.registrarEstadoServicio(
                            enEjecucion = false,
                            mensaje = "Notificación enviada: Pedido #$codigo ($estado) a $cliente."
                        )
                    } finally {
                        finalizarForegroundYDetener(startId)
                    }
                }
            }

            else -> {
                val origen = intent?.getStringExtra(IntentExtras.EXTRA_ORIGEN_SYNC) ?: "Manual"
                promoverAForegroundSeguro(
                    titulo = "Sincronizando pedidos veterinarios",
                    contenido = "Origen: $origen · Actualizando respaldo local..."
                )

                serviceScope.launch {
                    try {
                        MonitorSistema.registrarEstadoServicio(
                            enEjecucion = true,
                            mensaje = "Sincronizando pedidos en segundo plano ($origen)..."
                        )
                        delay(1500L)

                        val pedidosActuales = PedidoRepositoryLocal.obtenerTodos()
                        PedidosDatabaseHelper(applicationContext).sincronizarDesdeLista(pedidosActuales)
                        contentResolver.notifyChange(PedidosContract.CONTENT_URI, null)

                        val mensaje =
                            "Sincronización completada ($origen): ${pedidosActuales.size} pedido(s) actualizados."
                        publicarNotificacionPedido(
                            notificationId = NOTIF_ID_SYNC,
                            titulo = "AppVeterinaria sincronizada",
                            contenido = mensaje,
                            codigoPedido = pedidosActuales.lastOrNull()?.codigoCorto
                        )
                        Log.d(TAG, mensaje)
                        MonitorSistema.registrarEstadoServicio(
                            enEjecucion = false,
                            mensaje = mensaje
                        )
                    } finally {
                        finalizarForegroundYDetener(startId)
                    }
                }
            }
        }

        return START_NOT_STICKY
    }

    private fun promoverAForegroundSeguro(titulo: String, contenido: String) {
        val notif = construirNotificacion(titulo, contenido, codigoPedido = null)
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    NOTIF_ID_FOREGROUND,
                    notif,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
                )
            } else {
                startForeground(NOTIF_ID_FOREGROUND, notif)
            }
        }.onFailure { error ->
            Log.w(TAG, "Ejecutando como Started Service estándar: ${error.message}")
        }
    }

    private fun publicarNotificacionPedido(
        notificationId: Int,
        titulo: String,
        contenido: String,
        codigoPedido: String?
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permitido = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!permitido) {
                Log.w(TAG, "Sin permiso POST_NOTIFICATIONS; evento registrado solo en Logcat y UI.")
                return
            }
        }
        val notificacion = construirNotificacion(titulo, contenido, codigoPedido)
        runCatching {
            NotificationManagerCompat.from(this).notify(notificationId, notificacion)
        }.onFailure { error ->
            Log.w(TAG, "No se pudo publicar la notificación: ${error.message}")
        }
    }

    private fun construirNotificacion(
        titulo: String,
        contenido: String,
        codigoPedido: String?
    ): Notification {
        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(titulo)
            .setContentText(contenido)
            .setStyle(NotificationCompat.BigTextStyle().bigText(contenido))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        if (!codigoPedido.isNullOrBlank()) {
            val intentEnlace = Intent(
                Intent.ACTION_VIEW,
                IntentExtras.construirUriPedido(codigoPedido)
            ).apply {
                setPackage(packageName)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                this,
                codigoPedido.hashCode(),
                intentEnlace,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.setContentIntent(pendingIntent)
        }
        return builder.build()
    }

    private fun finalizarForegroundYDetener(startId: Int) {
        runCatching {
            stopForeground(STOP_FOREGROUND_REMOVE)
        }
        stopSelf(startId)
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceJob.cancel()
        Log.d(TAG, "onDestroy: PedidoNotificacionService detenido y recursos liberados")
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val TAG = "PedidoService"
        const val CHANNEL_ID = "canal_pedidos_veterinaria"
        private const val NOTIF_ID_FOREGROUND = 1001
        private const val NOTIF_ID_SYNC = 1002

        fun asegurarCanalNotificaciones(context: Context) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val canal = NotificationChannel(
                CHANNEL_ID,
                "Notificaciones de Pedidos Veterinarios",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alertas automáticas cuando un pedido se registra, está en camino o se completa."
            }
            manager.createNotificationChannel(canal)
        }

        fun iniciarNotificacionPedido(context: Context, pedido: Pedido) {
            val intent = Intent(context, PedidoNotificacionService::class.java).apply {
                action = IntentExtras.ACCION_NOTIFICAR_PEDIDO
                putExtra(IntentExtras.EXTRA_PEDIDO_CODIGO, pedido.codigoCorto)
                putExtra(IntentExtras.EXTRA_PEDIDO_CLIENTE, pedido.cliente.nombre)
                putExtra(IntentExtras.EXTRA_PEDIDO_ESTADO, pedido.estado.etiqueta)
                putExtra(IntentExtras.EXTRA_PEDIDO_TOTAL, pedido.total.clp())
            }
            iniciarServicioSeguro(context, intent)
        }

        fun iniciarSincronizacion(context: Context, origen: String = "Manual") {
            val intent = Intent(context, PedidoNotificacionService::class.java).apply {
                action = IntentExtras.ACCION_SINCRONIZAR_PEDIDOS
                putExtra(IntentExtras.EXTRA_ORIGEN_SYNC, origen)
            }
            iniciarServicioSeguro(context, intent)
        }

        private fun iniciarServicioSeguro(context: Context, intent: Intent) {
            runCatching {
                ContextCompat.startForegroundService(context, intent)
            }.onFailure {
                runCatching {
                    context.startService(intent)
                }.onFailure { error ->
                    Log.w(TAG, "No fue posible iniciar el servicio en segundo plano: ${error.message}")
                }
            }
        }
    }
}
