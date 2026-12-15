package com.example.appveterinaria.receiver

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.provider.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Estado observable en tiempo real de eventos del sistema (BroadcastReceiver) y del Service.
 */
data class EstadoSistemaUi(
    val modoAvionActivo: Boolean = false,
    val wifiConectado: Boolean = true,
    val bateriaBaja: Boolean = false,
    val servicioEnEjecucion: Boolean = false,
    val ultimoEventoSistema: String = "Escuchando eventos de red, modo avión y batería.",
    val ultimoEventoServicio: String = "Servicio de notificaciones listo.",
    val historialEventos: List<String> = emptyList()
)

/**
 * Puente reactivo (StateFlow) entre el BroadcastReceiver, el Service y las pantallas Compose.
 */
object MonitorSistema {

    private val _estado = MutableStateFlow(EstadoSistemaUi())
    val estado: StateFlow<EstadoSistemaUi> = _estado.asStateFlow()

    private fun horaActual(): String =
        SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())

    fun actualizarEstadoInicial(context: Context) {
        val modoAvion = runCatching {
            Settings.Global.getInt(
                context.contentResolver,
                Settings.Global.AIRPLANE_MODE_ON,
                0
            ) != 0
        }.getOrDefault(false)

        val wifi = tieneWifiActivo(context)
        val resumen = when {
            modoAvion -> "Modo avión activo: sin conexión, los pedidos se sincronizarán al reconectar."
            wifi -> "Conectado por Wi-Fi: sincronización de pedidos disponible."
            else -> "Sin Wi-Fi activo: los pedidos se guardan localmente."
        }

        _estado.update { actual ->
            actual.copy(
                modoAvionActivo = modoAvion,
                wifiConectado = wifi,
                ultimoEventoSistema = resumen
            )
        }
    }

    fun tieneWifiActivo(context: Context): Boolean {
        return runCatching {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
            val redActiva = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(redActiva) ?: return false
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
        }.getOrDefault(false)
    }

    fun registrarModoAvion(activo: Boolean) {
        val mensaje = if (activo) {
            "Modo avión activado: sin conexión, los pedidos pendientes se sincronizarán al reconectar."
        } else {
            "Modo avión desactivado: conexión restablecida para sincronizar pedidos."
        }
        _estado.update { actual ->
            actual.copy(
                modoAvionActivo = activo,
                wifiConectado = if (activo) false else actual.wifiConectado,
                ultimoEventoSistema = mensaje,
                historialEventos = agregarHistorial(actual.historialEventos, "[Receiver] $mensaje")
            )
        }
    }

    fun registrarCambioWifi(wifiConectado: Boolean) {
        val mensaje = if (wifiConectado) {
            "Wi-Fi conectado: iniciando sincronización automática de pedidos."
        } else {
            "Red Wi-Fi desconectada: modo de respaldo local activo."
        }
        _estado.update { actual ->
            actual.copy(
                wifiConectado = wifiConectado,
                ultimoEventoSistema = mensaje,
                historialEventos = agregarHistorial(actual.historialEventos, "[Receiver] $mensaje")
            )
        }
    }

    fun registrarBateriaBaja() {
        val mensaje = "Batería baja detectada: sincronización automática en pausa para ahorrar energía."
        _estado.update { actual ->
            actual.copy(
                bateriaBaja = true,
                ultimoEventoSistema = mensaje,
                historialEventos = agregarHistorial(actual.historialEventos, "[Receiver] $mensaje")
            )
        }
    }

    fun registrarBroadcastPedido(mensaje: String) {
        _estado.update { actual ->
            actual.copy(
                ultimoEventoSistema = mensaje,
                historialEventos = agregarHistorial(actual.historialEventos, "[Broadcast] $mensaje")
            )
        }
    }

    fun registrarEstadoServicio(enEjecucion: Boolean, mensaje: String) {
        _estado.update { actual ->
            actual.copy(
                servicioEnEjecucion = enEjecucion,
                ultimoEventoServicio = mensaje,
                historialEventos = agregarHistorial(actual.historialEventos, "[Service] $mensaje")
            )
        }
    }

    private fun agregarHistorial(actual: List<String>, evento: String): List<String> =
        (listOf("${horaActual()} · $evento") + actual).take(8)
}
