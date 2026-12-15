package com.example.appveterinaria.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appveterinaria.model.Cliente
import com.example.appveterinaria.model.EstadoPedido
import com.example.appveterinaria.model.Mascota
import com.example.appveterinaria.model.Pedido
import com.example.appveterinaria.model.Producto
import com.example.appveterinaria.repository.ClienteRepository
import com.example.appveterinaria.repository.PedidoRepository
import com.example.appveterinaria.util.Validaciones
import com.example.appveterinaria.util.clp
import kotlinx.coroutines.launch

/**
 * ViewModel que administra los formularios de registro de Clientes/Mascotas y la creación
 * y seguimiento de Pedidos.
 * Al guardar el estado aquí (y no en los Composables), los formularios sobreviven a la rotación.
 */
class RegistroViewModel(
    private val clienteRepository: ClienteRepository,
    private val pedidoRepository: PedidoRepository
) : ViewModel() {

    // Datos sincronizados desde los repositorios
    var clientes by mutableStateOf<List<Cliente>>(emptyList())
        private set

    var mascotas by mutableStateOf<List<Mascota>>(emptyList())
        private set

    var mascotasPorCliente by mutableStateOf<Map<String, List<Mascota>>>(emptyMap())
        private set

    var pedidos by mutableStateOf<List<Pedido>>(emptyList())
        private set

    var totalClientes by mutableStateOf(0)
        private set

    var totalMascotas by mutableStateOf(0)
        private set

    var totalPedidos by mutableStateOf(0)
        private set

    var ultimoCliente by mutableStateOf("Sin registros")
        private set

    // Estado del formulario de Clientes y Mascotas
    var modoRegistro by mutableStateOf("nuevo")
        private set

    var clienteExistenteId by mutableStateOf("")
        private set

    var nombreDueno by mutableStateOf("")
        private set

    var correo by mutableStateOf("")
        private set

    var telefono by mutableStateOf("")
        private set

    var direccion by mutableStateOf("")
        private set

    var contrasenia by mutableStateOf("")
        private set

    var nombreMascota by mutableStateOf("")
        private set

    var especie by mutableStateOf("Perro")
        private set

    var raza by mutableStateOf("")
        private set

    var edad by mutableStateOf("")
        private set

    // Estado del formulario/carrito de Pedidos
    var clienteSeleccionadoId by mutableStateOf<String?>(null)
        private set

    var mascotaSeleccionadaId by mutableStateOf<String?>(null)
        private set

    var carrito by mutableStateOf<Map<Producto, Int>>(emptyMap())
        private set

    var totalCarrito by mutableStateOf(0.0)
        private set

    var cantidadCarrito by mutableStateOf(0)
        private set

    // Estado de seguimiento y filtro de Pedidos
    var filtroPedidos by mutableStateOf("TODOS")
        private set

    var pedidosFiltrados by mutableStateOf<List<Pedido>>(emptyList())
        private set

    var cantidadPedidosEnCurso by mutableStateOf(0)
        private set

    var cantidadPedidosCompletados by mutableStateOf(0)
        private set

    // Estado de carga y retroalimentación
    var cargando by mutableStateOf(false)
        private set

    var mensajeCarga by mutableStateOf("")
        private set

    var mensajeEstado by mutableStateOf("")
        private set

    var esErrorMensaje by mutableStateOf(false)
        private set

    // Propiedades derivadas de presentación (evitan búsquedas en los Composables)
    val clienteExistenteActual: Cliente?
        get() = clientes.find { it.id == clienteExistenteId }

    val clienteSeleccionadoPedido: Cliente?
        get() = clientes.find { it.id == clienteSeleccionadoId } ?: clientes.firstOrNull()

    val mascotasDelClientePedido: List<Mascota>
        get() = clienteSeleccionadoPedido?.let { mascotasPorCliente[it.id].orEmpty() }.orEmpty()

    val mascotaSeleccionadaPedido: Mascota?
        get() = mascotasDelClientePedido.find { it.id == mascotaSeleccionadaId }
            ?: mascotasDelClientePedido.firstOrNull()

    init {
        refrescarDatos()
    }

    fun refrescarDatos() {
        val listaClientes = clienteRepository.obtenerTodos()
        val listaMascotas = clienteRepository.obtenerMascotas()
        val listaPedidos = pedidoRepository.obtenerTodos()

        clientes = listaClientes
        mascotas = listaMascotas
        mascotasPorCliente = listaMascotas.groupBy { it.dueno.id }
        pedidos = listaPedidos

        totalClientes = listaClientes.size
        totalMascotas = listaMascotas.size
        totalPedidos = listaPedidos.size
        ultimoCliente = listaClientes.lastOrNull()?.nombre ?: "Sin registros"

        if (listaClientes.none { it.id == clienteExistenteId }) {
            clienteExistenteId = listaClientes.firstOrNull()?.id.orEmpty()
        }

        asegurarSeleccionPedidoValida(listaClientes, listaMascotas)
        recalcularResumenPedidos()
    }

    private fun asegurarSeleccionPedidoValida(
        listaClientes: List<Cliente>,
        listaMascotas: List<Mascota>
    ) {
        val clienteValido = listaClientes.any { it.id == clienteSeleccionadoId }
        if (!clienteValido) {
            val primero = listaClientes.firstOrNull()
            clienteSeleccionadoId = primero?.id
            mascotaSeleccionadaId = primero?.let { c ->
                listaMascotas.firstOrNull { it.dueno.id == c.id }?.id
            }
        } else {
            val mascotasCliente = listaMascotas.filter { it.dueno.id == clienteSeleccionadoId }
            if (mascotasCliente.none { it.id == mascotaSeleccionadaId }) {
                mascotaSeleccionadaId = mascotasCliente.firstOrNull()?.id
            }
        }
    }

    private fun recalcularResumenPedidos() {
        cantidadPedidosEnCurso = pedidos.count { it.estado != EstadoPedido.COMPLETADO }
        cantidadPedidosCompletados = pedidos.count { it.estado == EstadoPedido.COMPLETADO }
        pedidosFiltrados = when (filtroPedidos) {
            "ACTIVOS" -> pedidos.filter { it.estado != EstadoPedido.COMPLETADO }
            "COMPLETADOS" -> pedidos.filter { it.estado == EstadoPedido.COMPLETADO }
            else -> pedidos
        }
    }

    // --- Eventos del formulario de Clientes y Mascotas ---

    fun onModoRegistroChange(nuevoModo: String) {
        modoRegistro = nuevoModo
        limpiarMensaje()
    }

    fun onClienteExistenteChange(clienteId: String) {
        clienteExistenteId = clienteId
    }

    fun onNombreDuenoChange(valor: String) { nombreDueno = valor }
    fun onCorreoChange(valor: String) { correo = valor }
    fun onTelefonoChange(valor: String) { telefono = valor }
    fun onDireccionChange(valor: String) { direccion = valor }
    fun onContraseniaChange(valor: String) { contrasenia = valor }
    fun onNombreMascotaChange(valor: String) { nombreMascota = valor }
    fun onEspecieChange(valor: String) { especie = valor }
    fun onRazaChange(valor: String) { raza = valor }
    fun onEdadChange(valor: String) { edad = valor }

    fun limpiarFormulario() {
        nombreDueno = ""
        correo = ""
        telefono = ""
        direccion = ""
        contrasenia = ""
        nombreMascota = ""
        raza = ""
        edad = ""
        limpiarMensaje()
    }

    fun guardarRegistro() {
        if (modoRegistro == "nuevo") {
            val error = Validaciones.validarRegistro(
                nombreDueno = nombreDueno,
                correo = correo,
                telefono = telefono,
                contrasenia = contrasenia,
                nombreMascota = nombreMascota,
                edadTexto = edad
            )
            if (error != null) {
                esErrorMensaje = true
                mensajeEstado = error
                return
            }
            viewModelScope.launch { ejecutarRegistrarNuevoCliente() }
        } else {
            if (clienteExistenteId.isBlank()) {
                esErrorMensaje = true
                mensajeEstado = "Selecciona un dueño registrado."
                return
            }
            val error = Validaciones.validarMascota(
                nombreMascota = nombreMascota,
                edadTexto = edad
            )
            if (error != null) {
                esErrorMensaje = true
                mensajeEstado = error
                return
            }
            viewModelScope.launch { ejecutarAgregarMascotaExistente() }
        }
    }

    internal suspend fun ejecutarRegistrarNuevoCliente(delayMs: Long = 1200L) {
        val edadNumero = edad.filter { it.isDigit() }.toInt()
        cargando = true
        mensajeCarga = "Registrando cliente y mascota..."
        try {
            val (nuevoCliente, nuevaMascota) = clienteRepository.registrarClienteYMascota(
                nombreDueno = nombreDueno,
                correo = correo,
                telefono = telefono,
                direccion = direccion,
                contraseniaPlana = contrasenia,
                nombreMascota = nombreMascota,
                especie = especie,
                raza = raza,
                edad = edadNumero,
                delayMs = delayMs
            )
            refrescarDatos()
            clienteSeleccionadoId = nuevoCliente.id
            mascotaSeleccionadaId = nuevaMascota.id
            limpiarCamposFormularioSinMensaje()
            esErrorMensaje = false
            mensajeEstado =
                "Registrado: ${nuevoCliente.nombre} con ${nuevaMascota.nombre} (${nuevaMascota.especie}). Total clientes: $totalClientes"
        } catch (e: Exception) {
            esErrorMensaje = true
            mensajeEstado = e.message ?: "Error al registrar cliente y mascota."
        } finally {
            cargando = false
            mensajeCarga = ""
        }
    }

    internal suspend fun ejecutarAgregarMascotaExistente(delayMs: Long = 1200L) {
        val edadNumero = edad.filter { it.isDigit() }.toInt()
        cargando = true
        mensajeCarga = "Asociando nueva mascota al dueño..."
        try {
            val nuevaMascota = clienteRepository.agregarMascotaACliente(
                clienteId = clienteExistenteId,
                nombreMascota = nombreMascota,
                especie = especie,
                raza = raza,
                edad = edadNumero,
                delayMs = delayMs
            )
            refrescarDatos()
            clienteSeleccionadoId = nuevaMascota.dueno.id
            mascotaSeleccionadaId = nuevaMascota.id
            nombreMascota = ""
            raza = ""
            edad = ""
            val cantidadMascotasDueno = mascotasPorCliente[clienteExistenteId]?.size ?: 0
            esErrorMensaje = false
            mensajeEstado =
                "Mascota ${nuevaMascota.nombre} agregada a ${nuevaMascota.dueno.nombre} (ahora tiene $cantidadMascotasDueno mascotas registradas)."
        } catch (e: Exception) {
            esErrorMensaje = true
            mensajeEstado = e.message ?: "Error al asociar mascota."
        } finally {
            cargando = false
            mensajeCarga = ""
        }
    }

    private fun limpiarCamposFormularioSinMensaje() {
        nombreDueno = ""
        correo = ""
        telefono = ""
        direccion = ""
        contrasenia = ""
        nombreMascota = ""
        raza = ""
        edad = ""
    }

    // --- Eventos de Pedidos y Carrito ---

    fun seleccionarClienteParaPedido(clienteId: String) {
        clienteSeleccionadoId = clienteId
        mascotaSeleccionadaId = mascotasPorCliente[clienteId]?.firstOrNull()?.id
    }

    fun seleccionarMascotaParaPedido(mascotaId: String) {
        mascotaSeleccionadaId = mascotaId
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
        // Regla de negocio delegada al Model (Pedido)
        totalCarrito = Pedido.calcularTotalConIva(nuevoMapa)
    }

    fun confirmarPedido() {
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
        viewModelScope.launch { ejecutarConfirmarPedido() }
    }

    internal suspend fun ejecutarConfirmarPedido(delayMs: Long = 1200L) {
        val cliente = clienteSeleccionadoPedido ?: run {
            esErrorMensaje = true
            mensajeEstado = "Selecciona un cliente antes de confirmar el pedido."
            return
        }
        val productosSeleccionados = carrito.flatMap { (producto, cantidad) ->
            List(cantidad) { producto }
        }
        if (productosSeleccionados.isEmpty()) {
            esErrorMensaje = true
            mensajeEstado = "Agrega al menos un servicio o producto antes de confirmar."
            return
        }

        cargando = true
        mensajeCarga = "Confirmando pedido y generando consulta..."
        try {
            val (nuevoPedido, _) = pedidoRepository.registrarPedido(
                cliente = cliente,
                mascota = mascotaSeleccionadaPedido,
                productos = productosSeleccionados,
                delayMs = delayMs
            )
            refrescarDatos()
            actualizarCarrito(emptyMap())
            esErrorMensaje = false
            val detalleMascota = nuevoPedido.mascota?.let { " (Mascota: ${it.nombre})" } ?: ""
            mensajeEstado =
                "Pedido #${nuevoPedido.id.take(5).uppercase()} confirmado para ${nuevoPedido.cliente.nombre}$detalleMascota. Total: ${nuevoPedido.total.clp()}"
        } catch (e: Exception) {
            esErrorMensaje = true
            mensajeEstado = e.message ?: "Error al confirmar el pedido."
        } finally {
            cargando = false
            mensajeCarga = ""
        }
    }

    fun onFiltroPedidosChange(nuevoFiltro: String) {
        filtroPedidos = nuevoFiltro
        recalcularResumenPedidos()
    }

    fun avanzarEstadoPedido(pedidoId: String) {
        viewModelScope.launch { ejecutarAvanzarEstadoPedido(pedidoId) }
    }

    internal suspend fun ejecutarAvanzarEstadoPedido(pedidoId: String, delayMs: Long = 1000L) {
        cargando = true
        mensajeCarga = "Actualizando progreso del pedido..."
        try {
            val actualizado = pedidoRepository.avanzarEstado(pedidoId, delayMs = delayMs)
            refrescarDatos()
            esErrorMensaje = false
            mensajeEstado =
                "Pedido #${actualizado.id.take(5).uppercase()} actualizado a: ${actualizado.estado.etiqueta} (${actualizado.estado.etapa}/${EstadoPedido.TOTAL_ETAPAS})."
        } catch (e: Exception) {
            esErrorMensaje = true
            mensajeEstado = e.message ?: "No se pudo actualizar el pedido."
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
