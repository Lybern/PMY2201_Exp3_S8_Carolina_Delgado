package com.example.appveterinaria.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.util.Log
import com.example.appveterinaria.intent.IntentExtras
import com.example.appveterinaria.service.PedidoNotificacionService

/**
 * Broadcast Receiver que responde a eventos del sistema Android:
 * - Cambios de conectividad Wi-Fi (`CONNECTIVITY_CHANGE`): dispara la sincronización automática de pedidos.
 * - Modo avión (`ACTION_AIRPLANE_MODE_CHANGED`): avisa pérdida/recuperación de conexión.
 * - Batería baja (`ACTION_BATTERY_LOW`): alerta pausa de sincronización automática.
 * - Broadcast interno (`ACTION_PEDIDO_ACTUALIZADO`): confirma notificaciones emitidas por el Service.
 */
class SistemaEventosReceiver : BroadcastReceiver() {

    @Suppress("DEPRECATION")
    override fun onReceive(context: Context, intent: Intent?) {
        val accion = intent?.action ?: return
        Log.d(TAG, "onReceive: accion=$accion")

        when (accion) {
            Intent.ACTION_AIRPLANE_MODE_CHANGED -> {
                val modoAvion = intent.getBooleanExtra("state", false)
                MonitorSistema.registrarModoAvion(modoAvion)
                Log.d(TAG, "Modo avión cambiado -> activo=$modoAvion")
                if (!modoAvion && MonitorSistema.tieneWifiActivo(context)) {
                    PedidoNotificacionService.iniciarSincronizacion(
                        context = context,
                        origen = "Reconexión tras modo avión"
                    )
                }
            }

            ConnectivityManager.CONNECTIVITY_ACTION -> {
                val wifiActivo = MonitorSistema.tieneWifiActivo(context)
                MonitorSistema.registrarCambioWifi(wifiActivo)
                Log.d(TAG, "Cambio de conectividad -> wifiActivo=$wifiActivo")
                if (wifiActivo && !MonitorSistema.estado.value.modoAvionActivo) {
                    PedidoNotificacionService.iniciarSincronizacion(
                        context = context,
                        origen = "Wi-Fi conectado (BroadcastReceiver)"
                    )
                }
            }

            Intent.ACTION_BATTERY_LOW -> {
                MonitorSistema.registrarBateriaBaja()
                Log.d(TAG, "Alerta de batería baja recibida")
            }

            IntentExtras.ACCION_BROADCAST_PEDIDO_ACTUALIZADO -> {
                val codigo = intent.getStringExtra(IntentExtras.EXTRA_PEDIDO_CODIGO) ?: "N/A"
                val estado = intent.getStringExtra(IntentExtras.EXTRA_PEDIDO_ESTADO) ?: "Actualizado"
                val texto = "Confirmación recibida: Pedido #$codigo -> $estado."
                MonitorSistema.registrarBroadcastPedido(texto)
                Log.d(TAG, texto)
            }
        }
    }

    companion object {
        const val TAG = "EventosSistema"

        @Suppress("DEPRECATION")
        fun crearIntentFilter(): IntentFilter = IntentFilter().apply {
            addAction(Intent.ACTION_AIRPLANE_MODE_CHANGED)
            addAction(ConnectivityManager.CONNECTIVITY_ACTION)
            addAction(Intent.ACTION_BATTERY_LOW)
            addAction(IntentExtras.ACCION_BROADCAST_PEDIDO_ACTUALIZADO)
        }
    }
}
