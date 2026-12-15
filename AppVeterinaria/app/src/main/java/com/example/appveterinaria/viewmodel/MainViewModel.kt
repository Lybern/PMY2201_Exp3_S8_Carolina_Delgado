package com.example.appveterinaria.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appveterinaria.model.Cliente
import com.example.appveterinaria.model.Consulta
import com.example.appveterinaria.model.EstadoPedido
import com.example.appveterinaria.model.Mascota
import com.example.appveterinaria.model.Pedido
import com.example.appveterinaria.model.ResumenVeterinaria
import com.example.appveterinaria.repository.ClienteRepository
import com.example.appveterinaria.repository.PedidoRepository
import com.example.appveterinaria.util.clp
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel de la pantalla principal (Inicio y Resumen).
 * Observa los StateFlow de los repositorios para actualizar métricas automáticamente sin refrescos manuales.
 * La demora visual de actualización vive en la presentación (`demoraSimuladaMs`), no en el modelo.
 */
class MainViewModel(
    private val clienteRepository: ClienteRepository,
    private val pedidoRepository: PedidoRepository,
    private val demoraSimuladaMs: Long = 700L,
    flowDispatcher: CoroutineDispatcher = Dispatchers.Unconfined
) : ViewModel() {

    private val flujoScope = CoroutineScope(SupervisorJob() + flowDispatcher)

    val clientes: StateFlow<List<Cliente>> = clienteRepository.clientes
    val mascotas: StateFlow<List<Mascota>> = clienteRepository.mascotas
    val pedidos: StateFlow<List<Pedido>> = pedidoRepository.pedidos
    val consultas: StateFlow<List<Consulta>> = pedidoRepository.consultas

    val mascotasPorCliente: StateFlow<Map<String, List<Mascota>>> = mascotas
        .map { lista -> lista.groupBy { it.dueno.id } }
        .stateIn(
            scope = flujoScope,
            started = SharingStarted.Eagerly,
            initialValue = mascotas.value.groupBy { it.dueno.id }
        )

    val resumen: StateFlow<ResumenVeterinaria> = combine(
        clientes,
        mascotas,
        pedidos,
        consultas
    ) { listaClientes, listaMascotas, listaPedidos, listaConsultas ->
        construirResumen(listaClientes, listaMascotas, listaPedidos, listaConsultas)
    }.stateIn(
        scope = flujoScope,
        started = SharingStarted.Eagerly,
        initialValue = construirResumen(
            clientes.value,
            mascotas.value,
            pedidos.value,
            consultas.value
        )
    )

    var seccionActiva by mutableStateOf("clientes")
        private set

    var cargando by mutableStateOf(false)
        private set

    var mensajeCarga by mutableStateOf("")
        private set

    var mensajeEstado by mutableStateOf("")
        private set

    var esErrorMensaje by mutableStateOf(false)
        private set

    fun onSeccionChange(nuevaSeccion: String) {
        seccionActiva = nuevaSeccion
    }

    fun generarResumen() {
        viewModelScope.launch {
            ejecutarGenerarResumen()
        }
    }

    internal suspend fun ejecutarGenerarResumen() {
        cargando = true
        mensajeCarga = "Actualizando resumen de clientes y pedidos..."
        mensajeEstado = ""
        try {
            if (demoraSimuladaMs > 0L) delay(demoraSimuladaMs)
            val actual = resumen.value
            esErrorMensaje = false
            mensajeEstado =
                "Resumen actualizado: ${actual.totalClientes} clientes, ${actual.totalMascotas} mascotas y ${actual.totalPedidos} pedidos (Total activo: ${actual.montoTotalPedidos.clp()})."
        } catch (e: Exception) {
            esErrorMensaje = true
            mensajeEstado = "No se pudo generar el resumen: ${e.message ?: "Error inesperado."}"
        } finally {
            cargando = false
            mensajeCarga = ""
        }
    }

    fun limpiarMensaje() {
        mensajeEstado = ""
        esErrorMensaje = false
    }

    override fun onCleared() {
        super.onCleared()
        flujoScope.cancel()
    }

    private fun construirResumen(
        listaClientes: List<Cliente>,
        listaMascotas: List<Mascota>,
        listaPedidos: List<Pedido>,
        listaConsultas: List<Consulta>
    ): ResumenVeterinaria = ResumenVeterinaria(
        totalClientes = listaClientes.size,
        totalMascotas = listaMascotas.size,
        totalPedidos = listaPedidos.size,
        totalConsultas = listaConsultas.size,
        ultimoCliente = listaClientes.lastOrNull()?.nombre ?: "Sin registros",
        montoTotalPedidos = listaPedidos
            .filter { it.estado != EstadoPedido.CANCELADO }
            .sumOf { it.total }
    )
}
