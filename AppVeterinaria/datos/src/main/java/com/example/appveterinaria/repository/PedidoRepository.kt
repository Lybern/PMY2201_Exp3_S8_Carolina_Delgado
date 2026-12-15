package com.example.appveterinaria.repository

import com.example.appveterinaria.model.Cliente
import com.example.appveterinaria.model.Consulta
import com.example.appveterinaria.model.EstadoPedido
import com.example.appveterinaria.model.Mascota
import com.example.appveterinaria.model.Pedido
import com.example.appveterinaria.model.Producto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Contrato de acceso y gestión de Pedidos y Consultas veterinarias (SRP / DIP).
 * Expone StateFlow reactivos y operaciones de dominio puras (sin retardos simulados de UI).
 */
interface PedidoRepository {
    val pedidos: StateFlow<List<Pedido>>
    val consultas: StateFlow<List<Consulta>>

    fun obtenerTodos(): List<Pedido>
    fun obtenerConsultas(): List<Consulta>
    fun buscarPorId(pedidoId: String): Pedido?

    suspend fun registrarPedido(
        cliente: Cliente,
        mascota: Mascota?,
        productos: List<Producto>,
        direccionDespacho: String = cliente.direccion,
        observaciones: String = ""
    ): Pair<Pedido, Consulta?>

    suspend fun avanzarEstado(pedidoId: String): Pedido

    suspend fun cancelarPedido(pedidoId: String): Pedido
}

/**
 * Implementación local en memoria de Pedidos y Consultas veterinarias con StateFlow reactivo.
 * Permite suscribirse a un observador externo (por ejemplo, para sincronizar el ContentProvider SQLite).
 */
object PedidoRepositoryLocal : PedidoRepository {

    private val _pedidos = MutableStateFlow<List<Pedido>>(emptyList())
    override val pedidos: StateFlow<List<Pedido>> = _pedidos.asStateFlow()

    private val _consultas = MutableStateFlow<List<Consulta>>(emptyList())
    override val consultas: StateFlow<List<Consulta>> = _consultas.asStateFlow()

    /** Hook opcional configurado por la capa Android para sincronizar la tabla SQLite del ContentProvider. */
    @Volatile
    var onPedidosActualizados: ((List<Pedido>) -> Unit)? = null

    init {
        reiniciarDatosBase()
    }

    fun reiniciarDatosBase() {
        val clientes = ClienteRepositoryLocal.obtenerTodos()
        val mascotas = ClienteRepositoryLocal.obtenerMascotas()
        val catalogo = ProductoRepositoryLocal.obtenerTodos()

        if (clientes.size >= 2 && mascotas.size >= 2 && catalogo.size >= 5) {
            val cliente1 = clientes[0]
            val cliente2 = clientes[1]
            val mascota1 = mascotas[0]
            val mascota2 = mascotas[1]

            _consultas.value = listOf(
                Consulta(
                    id = "con-001",
                    mascota = mascota1,
                    motivo = "Control sano anual y refuerzo de vacuna",
                    veterinario = "Dra. Camila Herrera",
                    costo = 34990.0,
                    estado = "En atención"
                ),
                Consulta(
                    id = "con-002",
                    mascota = mascota2,
                    motivo = "Chequeo general y control de peso",
                    veterinario = "Dra. Sofía Valdés",
                    costo = 25000.0,
                    estado = "Completado"
                )
            )

            _pedidos.value = listOf(
                Pedido(
                    id = "ped-101a2b",
                    cliente = cliente1,
                    mascota = mascota1,
                    productos = listOf(catalogo[2], catalogo[1]),
                    estado = EstadoPedido.EN_PREPARACION,
                    direccionDespacho = cliente1.direccion,
                    observaciones = "Entregar en conserjería si no responde."
                ),
                Pedido(
                    id = "ped-202c3d",
                    cliente = cliente2,
                    mascota = mascota2,
                    productos = listOf(catalogo[0], catalogo[4]),
                    estado = EstadoPedido.COMPLETADO,
                    direccionDespacho = cliente2.direccion,
                    observaciones = "Control preventivo finalizado."
                )
            )
            notificarObservador()
        } else {
            _consultas.value = emptyList()
            _pedidos.value = emptyList()
        }
    }

    override fun obtenerTodos(): List<Pedido> = _pedidos.value

    override fun obtenerConsultas(): List<Consulta> = _consultas.value

    override fun buscarPorId(pedidoId: String): Pedido? =
        _pedidos.value.find {
            it.id == pedidoId || it.codigoCorto.equals(pedidoId, ignoreCase = true)
        }

    override suspend fun registrarPedido(
        cliente: Cliente,
        mascota: Mascota?,
        productos: List<Producto>,
        direccionDespacho: String,
        observaciones: String
    ): Pair<Pedido, Consulta?> {
        if (productos.isEmpty()) {
            throw IllegalArgumentException("Agrega al menos un servicio o producto antes de confirmar.")
        }

        val nuevoPedido = Pedido(
            cliente = cliente,
            mascota = mascota,
            productos = productos.toList(),
            estado = EstadoPedido.REGISTRADO,
            direccionDespacho = direccionDespacho.ifBlank { cliente.direccion }.trim(),
            observaciones = observaciones.trim()
        )
        val nuevaConsulta = mascota?.let {
            Consulta(
                mascota = it,
                motivo = productos.joinToString(", ") { prod -> prod.nombre },
                veterinario = "Dra. Camila Herrera",
                costo = nuevoPedido.total,
                estado = "En atención"
            )
        }

        _pedidos.update { it + nuevoPedido }
        if (nuevaConsulta != null) {
            _consultas.update { it + nuevaConsulta }
        }
        notificarObservador()
        return Pair(nuevoPedido, nuevaConsulta)
    }

    override suspend fun avanzarEstado(pedidoId: String): Pedido {
        val actual = _pedidos.value.find { it.id == pedidoId }
            ?: throw IllegalArgumentException("No se encontró el pedido seleccionado.")
        if (!actual.estado.puedeAvanzar) {
            throw IllegalStateException("El pedido #${actual.codigoCorto} ya está en estado ${actual.estado.etiqueta}.")
        }

        val actualizado = actual.copy(estado = actual.estado.siguiente())
        _pedidos.update { lista ->
            lista.map { if (it.id == pedidoId) actualizado else it }
        }
        notificarObservador()
        return actualizado
    }

    override suspend fun cancelarPedido(pedidoId: String): Pedido {
        val actual = _pedidos.value.find { it.id == pedidoId }
            ?: throw IllegalArgumentException("No se encontró el pedido seleccionado.")
        if (!actual.estado.puedeCancelar) {
            throw IllegalStateException("No se puede cancelar un pedido en estado ${actual.estado.etiqueta}.")
        }

        val cancelado = actual.copy(estado = EstadoPedido.CANCELADO)
        _pedidos.update { lista ->
            lista.map { if (it.id == pedidoId) cancelado else it }
        }
        notificarObservador()
        return cancelado
    }

    private fun notificarObservador() {
        onPedidosActualizados?.invoke(_pedidos.value)
    }
}
