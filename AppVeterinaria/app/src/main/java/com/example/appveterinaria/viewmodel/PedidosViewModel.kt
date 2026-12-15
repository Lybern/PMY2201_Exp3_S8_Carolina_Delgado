package com.example.appveterinaria.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appveterinaria.model.EstadoPedido
import com.example.appveterinaria.model.Pedido
import com.example.appveterinaria.repository.PedidoRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel dedicado al seguimiento, filtrado, actualización y cancelación de pedidos (SRP).
 * Se sincroniza automáticamente mediante el StateFlow de PedidoRepository.
 */
class PedidosViewModel(
    private val pedidoRepository: PedidoRepository,
    private val demoraSimuladaMs: Long = 450L,
    flowDispatcher: CoroutineDispatcher = Dispatchers.Unconfined
) : ViewModel() {

    private val flujoScope = CoroutineScope(SupervisorJob() + flowDispatcher)

    val pedidos: StateFlow<List<Pedido>> = pedidoRepository.pedidos

    private val _filtroPedidos = MutableStateFlow("TODOS")
    val filtroPedidos: StateFlow<String> = _filtroPedidos.asStateFlow()

    val pedidosFiltrados: StateFlow<List<Pedido>> = combine(
        pedidos,
        filtroPedidos
    ) { lista, filtro ->
        filtrarPedidos(lista, filtro)
    }.stateIn(
        scope = flujoScope,
        started = SharingStarted.Eagerly,
        initialValue = pedidos.value
    )

    val cantidadEnCurso: StateFlow<Int> = pedidos
        .map { lista -> lista.count { it.estado.esActivo } }
        .stateIn(
            scope = flujoScope,
            started = SharingStarted.Eagerly,
            initialValue = pedidos.value.count { it.estado.esActivo }
        )

    val cantidadCompletados: StateFlow<Int> = pedidos
        .map { lista -> lista.count { it.estado == EstadoPedido.COMPLETADO } }
        .stateIn(
            scope = flujoScope,
            started = SharingStarted.Eagerly,
            initialValue = pedidos.value.count { it.estado == EstadoPedido.COMPLETADO }
        )

    val cantidadCancelados: StateFlow<Int> = pedidos
        .map { lista -> lista.count { it.estado == EstadoPedido.CANCELADO } }
        .stateIn(
            scope = flujoScope,
            started = SharingStarted.Eagerly,
            initialValue = pedidos.value.count { it.estado == EstadoPedido.CANCELADO }
        )

    var pedidoDestacadoId by mutableStateOf<String?>(null)
        private set

    var cargando by mutableStateOf(false)
        private set

    var mensajeCarga by mutableStateOf("")
        private set

    var mensajeEstado by mutableStateOf("")
        private set

    var esErrorMensaje by mutableStateOf(false)
        private set

    fun onFiltroPedidosChange(nuevoFiltro: String) {
        _filtroPedidos.value = nuevoFiltro
    }

    fun destacarPedidoDesdeDeepLink(codigoOPedidoId: String?) {
        if (codigoOPedidoId.isNullOrBlank()) return
        val encontrado = pedidoRepository.buscarPorId(codigoOPedidoId)
        if (encontrado != null) {
            pedidoDestacadoId = encontrado.id
            esErrorMensaje = false
            mensajeEstado =
                "Enlace externo abierto: Pedido #${encontrado.codigoCorto} de ${encontrado.cliente.nombre} (${encontrado.estado.etiqueta})."
        } else {
            esErrorMensaje = true
            mensajeEstado = "No se encontró el pedido '$codigoOPedidoId' del enlace externo."
        }
    }

    fun avanzarEstadoPedido(pedidoId: String, onActualizado: (Pedido) -> Unit = {}) {
        viewModelScope.launch {
            val actualizado = ejecutarAvanzarEstadoPedido(pedidoId)
            if (actualizado != null) {
                onActualizado(actualizado)
            }
        }
    }

    internal suspend fun ejecutarAvanzarEstadoPedido(pedidoId: String): Pedido? {
        cargando = true
        mensajeCarga = "Actualizando progreso del pedido..."
        return try {
            if (demoraSimuladaMs > 0L) delay(demoraSimuladaMs)
            val actualizado = pedidoRepository.avanzarEstado(pedidoId)
            esErrorMensaje = false
            mensajeEstado =
                "Pedido #${actualizado.codigoCorto} actualizado a: ${actualizado.estado.etiqueta} (${actualizado.estado.etapa}/${EstadoPedido.TOTAL_ETAPAS})."
            actualizado
        } catch (e: Exception) {
            esErrorMensaje = true
            mensajeEstado = e.message ?: "No se pudo actualizar el pedido."
            null
        } finally {
            cargando = false
            mensajeCarga = ""
        }
    }

    fun cancelarPedido(pedidoId: String, onCancelado: (Pedido) -> Unit = {}) {
        viewModelScope.launch {
            val cancelado = ejecutarCancelarPedido(pedidoId)
            if (cancelado != null) {
                onCancelado(cancelado)
            }
        }
    }

    internal suspend fun ejecutarCancelarPedido(pedidoId: String): Pedido? {
        cargando = true
        mensajeCarga = "Cancelando pedido..."
        return try {
            if (demoraSimuladaMs > 0L) delay(demoraSimuladaMs)
            val cancelado = pedidoRepository.cancelarPedido(pedidoId)
            esErrorMensaje = false
            mensajeEstado = "Pedido #${cancelado.codigoCorto} cancelado correctamente."
            cancelado
        } catch (e: Exception) {
            esErrorMensaje = true
            mensajeEstado = e.message ?: "No se pudo cancelar el pedido."
            null
        } finally {
            cargando = false
            mensajeCarga = ""
        }
    }

    fun mostrarAvisoExterno(mensaje: String, esError: Boolean = false) {
        esErrorMensaje = esError
        mensajeEstado = mensaje
    }

    fun limpiarMensaje() {
        mensajeEstado = ""
        esErrorMensaje = false
    }

    override fun onCleared() {
        super.onCleared()
        flujoScope.cancel()
    }

    private fun filtrarPedidos(lista: List<Pedido>, filtro: String): List<Pedido> = when (filtro) {
        "ACTIVOS" -> lista.filter { it.estado.esActivo }
        "COMPLETADOS" -> lista.filter { it.estado == EstadoPedido.COMPLETADO }
        "CANCELADOS" -> lista.filter { it.estado == EstadoPedido.CANCELADO }
        else -> lista
    }
}
