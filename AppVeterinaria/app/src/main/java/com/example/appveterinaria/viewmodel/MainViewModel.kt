package com.example.appveterinaria.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appveterinaria.model.Cliente
import com.example.appveterinaria.model.Consulta
import com.example.appveterinaria.model.Mascota
import com.example.appveterinaria.model.ResumenVeterinaria
import com.example.appveterinaria.repository.ClienteRepository
import com.example.appveterinaria.repository.PedidoRepository
import com.example.appveterinaria.util.clp
import kotlinx.coroutines.launch

/**
 * ViewModel de la pantalla principal (Inicio y Resumen).
 * Recibe las interfaces ClienteRepository y PedidoRepository por constructor (DIP),
 * y expone estado observable con `mutableStateOf` y `private set`.
 */
class MainViewModel(
    private val clienteRepository: ClienteRepository,
    private val pedidoRepository: PedidoRepository
) : ViewModel() {

    var clientes by mutableStateOf<List<Cliente>>(emptyList())
        private set

    var mascotas by mutableStateOf<List<Mascota>>(emptyList())
        private set

    var mascotasPorCliente by mutableStateOf<Map<String, List<Mascota>>>(emptyMap())
        private set

    var consultas by mutableStateOf<List<Consulta>>(emptyList())
        private set

    var totalClientes by mutableStateOf(0)
        private set

    var totalMascotas by mutableStateOf(0)
        private set

    var totalPedidos by mutableStateOf(0)
        private set

    var totalVentas by mutableStateOf(0.0)
        private set

    var ultimoCliente by mutableStateOf("Sin registros")
        private set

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

    init {
        refrescarDatos()
    }

    /**
     * Lee el estado actualizado desde los repositorios compartidos.
     * El total de cada pedido lo calcula el Model (`it.total`); el ViewModel solo suma.
     */
    fun refrescarDatos() {
        val listaClientes = clienteRepository.obtenerTodos()
        val listaMascotas = clienteRepository.obtenerMascotas()
        val listaPedidos = pedidoRepository.obtenerTodos()
        val listaConsultas = pedidoRepository.obtenerConsultas()

        clientes = listaClientes
        mascotas = listaMascotas
        mascotasPorCliente = listaMascotas.groupBy { it.dueno.id }
        consultas = listaConsultas

        totalClientes = listaClientes.size
        totalMascotas = listaMascotas.size
        totalPedidos = listaPedidos.size
        totalVentas = listaPedidos.sumOf { it.total }
        ultimoCliente = listaClientes.lastOrNull()?.nombre ?: "Sin registros"
    }

    fun onSeccionChange(nuevaSeccion: String) {
        seccionActiva = nuevaSeccion
    }

    fun generarResumen() {
        viewModelScope.launch {
            ejecutarGenerarResumen()
        }
    }

    internal suspend fun ejecutarGenerarResumen(delayMs: Long = 1500L) {
        cargando = true
        mensajeCarga = "Generando resumen de clientes y pedidos..."
        mensajeEstado = ""
        try {
            pedidoRepository.sincronizarResumen(delayMs)
            refrescarDatos()
            val resumen = ResumenVeterinaria(
                totalClientes = totalClientes,
                totalMascotas = totalMascotas,
                totalPedidos = totalPedidos,
                totalConsultas = consultas.size,
                ultimoCliente = ultimoCliente,
                montoTotalPedidos = totalVentas
            )
            esErrorMensaje = false
            mensajeEstado =
                "Resumen actualizado: ${resumen.totalClientes} clientes, ${resumen.totalMascotas} mascotas y ${resumen.totalPedidos} pedidos (Total acumulado: ${resumen.montoTotalPedidos.clp()})."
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
}
