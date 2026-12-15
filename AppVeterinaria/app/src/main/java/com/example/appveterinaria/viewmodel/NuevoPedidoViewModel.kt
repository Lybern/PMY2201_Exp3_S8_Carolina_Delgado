package com.example.appveterinaria.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appveterinaria.model.Cliente
import com.example.appveterinaria.model.Mascota
import com.example.appveterinaria.model.Pedido
import com.example.appveterinaria.model.Producto
import com.example.appveterinaria.repository.ClienteRepository
import com.example.appveterinaria.repository.PedidoRepository
import com.example.appveterinaria.repository.ProductoRepository
import com.example.appveterinaria.util.Validaciones
import com.example.appveterinaria.util.clp
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel dedicado a la creación de pedidos y gestión del carrito (SRP).
 * Soporta validaciones en tiempo real para el formulario de NuevoPedidoActivity
 * y precarga de datos provenientes de Intents explícitos o Intent Filters (ACTION_SEND).
 */
class NuevoPedidoViewModel(
    private val clienteRepository: ClienteRepository,
    private val pedidoRepository: PedidoRepository,
    private val productoRepository: ProductoRepository,
    private val demoraSimuladaMs: Long = 550L,
    flowDispatcher: CoroutineDispatcher = Dispatchers.Unconfined
) : ViewModel() {

    private val flujoScope = CoroutineScope(SupervisorJob() + flowDispatcher)

    val clientes: StateFlow<List<Cliente>> = clienteRepository.clientes
    val mascotas: StateFlow<List<Mascota>> = clienteRepository.mascotas
    val catalogoProductos: StateFlow<List<Producto>> = productoRepository.productos

    val mascotasPorCliente: StateFlow<Map<String, List<Mascota>>> = mascotas
        .map { lista -> lista.groupBy { it.dueno.id } }
        .stateIn(
            scope = flujoScope,
            started = SharingStarted.Eagerly,
            initialValue = mascotas.value.groupBy { it.dueno.id }
        )

    var clienteSeleccionadoId by mutableStateOf<String?>(clientes.value.firstOrNull()?.id)
        private set

    var mascotaSeleccionadaId by mutableStateOf<String?>(
        clientes.value.firstOrNull()?.let { c ->
            mascotas.value.firstOrNull { it.dueno.id == c.id }?.id
        }
    )
        private set

    var direccionDespacho by mutableStateOf(clientes.value.firstOrNull()?.direccion.orEmpty())
        private set

    var cantidadRapida by mutableStateOf("1")
        private set

    var observaciones by mutableStateOf("")
        private set

    var carrito by mutableStateOf<Map<Producto, Int>>(emptyMap())
        private set

    var totalCarrito by mutableStateOf(0.0)
        private set

    var cantidadCarrito by mutableStateOf(0)
        private set

    var ultimoPedidoConfirmado by mutableStateOf<Pedido?>(null)
        private set

    var cargando by mutableStateOf(false)
        private set

    var mensajeCarga by mutableStateOf("")
        private set

    var mensajeEstado by mutableStateOf("")
        private set

    var esErrorMensaje by mutableStateOf(false)
        private set

    // Validaciones en tiempo real del formulario de pedido
    val errorDireccion: String?
        get() = Validaciones.validarDireccionDespacho(direccionDespacho)

    val errorCantidadRapida: String?
        get() = Validaciones.validarCantidadPedido(cantidadRapida)

    val errorObservaciones: String?
        get() = Validaciones.validarObservaciones(observaciones)

    val formularioPedidoValido: Boolean
        get() = clienteSeleccionadoPedido != null &&
            carrito.isNotEmpty() &&
            errorDireccion == null &&
            errorObservaciones == null

    val clienteSeleccionadoPedido: Cliente?
        get() = clientes.value.find { it.id == clienteSeleccionadoId } ?: clientes.value.firstOrNull()

    val mascotasDelClientePedido: List<Mascota>
        get() = clienteSeleccionadoPedido?.let { mascotasPorCliente.value[it.id].orEmpty() }.orEmpty()

    val mascotaSeleccionadaPedido: Mascota?
        get() = mascotasDelClientePedido.find { it.id == mascotaSeleccionadaId }
            ?: mascotasDelClientePedido.firstOrNull()

    /**
     * Precarga datos recibidos desde un Intent explícito (producto/cliente) o implícito (ACTION_SEND).
     */
    fun precargarDesdeIntent(
        clienteId: String? = null,
        productoId: Int = -1,
        textoCompartido: String? = null
    ) {
        if (!clienteId.isNullOrBlank()) {
            seleccionarClienteParaPedido(clienteId)
        }
        if (productoId > 0) {
            productoRepository.buscarPorId(productoId)?.let { producto ->
                if ((carrito[producto] ?: 0) == 0) {
                    agregarProducto(producto)
                }
            }
        }
        if (!textoCompartido.isNullOrBlank()) {
            observaciones = textoCompartido.trim().take(200)
            // Si el texto compartido coincide con un producto del catálogo, lo precargamos
            val coincidencia = productoRepository.buscar(texto = textoCompartido).firstOrNull()
            if (coincidencia != null && carrito.isEmpty()) {
                agregarProducto(coincidencia)
            }
            esErrorMensaje = false
            mensajeEstado = "Referencia externa recibida mediante Intent Filter."
        }
    }

    fun seleccionarClienteParaPedido(clienteId: String) {
        clienteSeleccionadoId = clienteId
        mascotaSeleccionadaId = mascotasPorCliente.value[clienteId]?.firstOrNull()?.id
        val cliente = clientes.value.find { it.id == clienteId }
        if (cliente != null) {
            direccionDespacho = cliente.direccion
        }
    }

    fun seleccionarMascotaParaPedido(mascotaId: String) {
        mascotaSeleccionadaId = mascotaId
    }

    fun onDireccionDespachoChange(valor: String) {
        direccionDespacho = valor
    }

    fun onCantidadRapidaChange(valor: String) {
        cantidadRapida = valor
    }

    fun onObservacionesChange(valor: String) {
        observaciones = valor
    }

    fun agregarProductoConCantidadRapida(producto: Producto) {
        val errorCant = errorCantidadRapida
        if (errorCant != null) {
            esErrorMensaje = true
            mensajeEstado = errorCant
            return
        }
        val cantidad = cantidadRapida.trim().toInt()
        val nuevoMapa = carrito + (producto to (carrito[producto] ?: 0) + cantidad)
        actualizarCarrito(nuevoMapa)
    }

    fun agregarProducto(producto: Producto) {
        val nuevoMapa = carrito + (producto to (carrito[producto] ?: 0) + 1)
        actualizarCarrito(nuevoMapa)
    }

    fun quitarProducto(producto: Producto) {
        val actual = carrito.toMutableMap()
        val cantidad = actual[producto] ?: return
        if (cantidad <= 1) {
            actual.remove(producto)
        } else {
            actual[producto] = cantidad - 1
        }
        actualizarCarrito(actual)
    }

    fun vaciarCarrito() {
        actualizarCarrito(emptyMap())
    }

    private fun actualizarCarrito(nuevoMapa: Map<Producto, Int>) {
        carrito = nuevoMapa
        cantidadCarrito = nuevoMapa.values.sum()
        totalCarrito = Pedido.calcularTotalConIva(nuevoMapa)
    }

    fun confirmarPedido(onPedidoConfirmado: (Pedido) -> Unit = {}) {
        if (carrito.isEmpty()) {
            esErrorMensaje = true
            mensajeEstado = "Agrega al menos un servicio o producto antes de confirmar."
            return
        }
        if (clienteSeleccionadoPedido == null) {
            esErrorMensaje = true
            mensajeEstado = "Selecciona un cliente antes de confirmar el pedido."
            return
        }
        errorDireccion?.let {
            esErrorMensaje = true
            mensajeEstado = it
            return
        }
        errorObservaciones?.let {
            esErrorMensaje = true
            mensajeEstado = it
            return
        }
        viewModelScope.launch {
            val pedido = ejecutarConfirmarPedido()
            if (pedido != null) {
                onPedidoConfirmado(pedido)
            }
        }
    }

    internal suspend fun ejecutarConfirmarPedido(): Pedido? {
        val cliente = clienteSeleccionadoPedido ?: run {
            esErrorMensaje = true
            mensajeEstado = "Selecciona un cliente antes de confirmar el pedido."
            return null
        }
        val productosSeleccionados = carrito.flatMap { (producto, cantidad) ->
            List(cantidad) { producto }
        }
        if (productosSeleccionados.isEmpty()) {
            esErrorMensaje = true
            mensajeEstado = "Agrega al menos un servicio o producto antes de confirmar."
            return null
        }
        errorDireccion?.let {
            esErrorMensaje = true
            mensajeEstado = it
            return null
        }

        cargando = true
        mensajeCarga = "Confirmando pedido y generando consulta..."
        return try {
            if (demoraSimuladaMs > 0L) delay(demoraSimuladaMs)
            val (nuevoPedido, _) = pedidoRepository.registrarPedido(
                cliente = cliente,
                mascota = mascotaSeleccionadaPedido,
                productos = productosSeleccionados,
                direccionDespacho = direccionDespacho,
                observaciones = observaciones
            )
            ultimoPedidoConfirmado = nuevoPedido
            actualizarCarrito(emptyMap())
            observaciones = ""
            cantidadRapida = "1"
            esErrorMensaje = false
            val detalleMascota = nuevoPedido.mascota?.let { " (Mascota: ${it.nombre})" } ?: ""
            mensajeEstado =
                "Pedido #${nuevoPedido.codigoCorto} confirmado para ${nuevoPedido.cliente.nombre}$detalleMascota. Total: ${nuevoPedido.total.clp()}"
            nuevoPedido
        } catch (e: Exception) {
            esErrorMensaje = true
            mensajeEstado = e.message ?: "Error al confirmar el pedido."
            null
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
}
