package com.example.appveterinaria.repository

import com.example.appveterinaria.model.Cliente
import com.example.appveterinaria.model.Consulta
import com.example.appveterinaria.model.EstadoPedido
import com.example.appveterinaria.model.Mascota
import com.example.appveterinaria.model.Pedido
import com.example.appveterinaria.model.Producto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * Contrato de acceso y gestión de Pedidos y Consultas generadas (SRP / DIP).
 */
interface PedidoRepository {
    fun obtenerTodos(): List<Pedido>
    fun obtenerConsultas(): List<Consulta>

    suspend fun registrarPedido(
        cliente: Cliente,
        mascota: Mascota?,
        productos: List<Producto>,
        delayMs: Long = 1200L
    ): Pair<Pedido, Consulta?>

    suspend fun avanzarEstado(
        pedidoId: String,
        delayMs: Long = 1000L
    ): Pedido

    suspend fun sincronizarResumen(delayMs: Long = 1500L)
}

/**
 * Implementación local en memoria de Pedidos y Consultas veterinarias.
 * Al ser `object`, comparte los pedidos registrados entre RegistroViewModel y MainViewModel.
 */
object PedidoRepositoryLocal : PedidoRepository {

    private val pedidosMemoria = mutableListOf<Pedido>()
    private val consultasMemoria = mutableListOf<Consulta>()

    init {
        reiniciarDatosBase()
    }

    fun reiniciarDatosBase() {
        pedidosMemoria.clear()
        consultasMemoria.clear()

        val clientes = ClienteRepositoryLocal.obtenerTodos()
        val mascotas = ClienteRepositoryLocal.obtenerMascotas()
        val catalogo = ProductoRepositoryLocal.obtenerTodos()

        if (clientes.size >= 2 && mascotas.size >= 2 && catalogo.size >= 5) {
            val cliente1 = clientes[0]
            val cliente2 = clientes[1]
            val mascota1 = mascotas[0]
            val mascota2 = mascotas[1]

            consultasMemoria.addAll(
                listOf(
                    Consulta(
                        mascota = mascota1,
                        motivo = "Control sano anual y refuerzo de vacuna",
                        veterinario = "Dra. Camila Herrera",
                        costo = 34990.0,
                        estado = "En atención"
                    ),
                    Consulta(
                        mascota = mascota2,
                        motivo = "Chequeo general y control de peso",
                        veterinario = "Dra. Sofía Valdés",
                        costo = 25000.0,
                        estado = "Completado"
                    )
                )
            )

            pedidosMemoria.addAll(
                listOf(
                    Pedido(
                        cliente = cliente1,
                        mascota = mascota1,
                        productos = listOf(catalogo[2], catalogo[1]),
                        estado = EstadoPedido.EN_PREPARACION
                    ),
                    Pedido(
                        cliente = cliente2,
                        mascota = mascota2,
                        productos = listOf(catalogo[0], catalogo[4]),
                        estado = EstadoPedido.COMPLETADO
                    )
                )
            )
        }
    }

    override fun obtenerTodos(): List<Pedido> = pedidosMemoria.toList()

    override fun obtenerConsultas(): List<Consulta> = consultasMemoria.toList()

    override suspend fun registrarPedido(
        cliente: Cliente,
        mascota: Mascota?,
        productos: List<Producto>,
        delayMs: Long
    ): Pair<Pedido, Consulta?> = withContext(Dispatchers.IO) {
        if (delayMs > 0) delay(delayMs)

        if (productos.isEmpty()) {
            throw IllegalArgumentException("Agrega al menos un servicio o producto antes de confirmar.")
        }

        val nuevoPedido = Pedido(
            cliente = cliente,
            mascota = mascota,
            productos = productos.toList(),
            estado = EstadoPedido.REGISTRADO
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

        pedidosMemoria.add(nuevoPedido)
        if (nuevaConsulta != null) {
            consultasMemoria.add(nuevaConsulta)
        }
        Pair(nuevoPedido, nuevaConsulta)
    }

    override suspend fun avanzarEstado(
        pedidoId: String,
        delayMs: Long
    ): Pedido = withContext(Dispatchers.IO) {
        if (delayMs > 0) delay(delayMs)

        val indice = pedidosMemoria.indexOfFirst { it.id == pedidoId }
        if (indice == -1) {
            throw IllegalArgumentException("No se encontró el pedido seleccionado.")
        }

        val actual = pedidosMemoria[indice]
        val actualizado = actual.copy(estado = actual.estado.siguiente())
        pedidosMemoria[indice] = actualizado
        actualizado
    }

    override suspend fun sincronizarResumen(delayMs: Long) = withContext(Dispatchers.IO) {
        if (delayMs > 0) delay(delayMs)
    }
}
