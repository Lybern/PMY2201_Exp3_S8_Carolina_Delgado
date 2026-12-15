package com.example.appveterinaria.viewmodel

import com.example.appveterinaria.model.CategoriaProducto
import com.example.appveterinaria.model.Cliente
import com.example.appveterinaria.model.Consulta
import com.example.appveterinaria.model.EstadoPedido
import com.example.appveterinaria.model.Mascota
import com.example.appveterinaria.model.Pedido
import com.example.appveterinaria.model.Producto
import com.example.appveterinaria.repository.ClienteRepository
import com.example.appveterinaria.repository.PedidoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Repositorios falsos reactivos (StateFlow) compartidos para pruebas unitarias e integración
 * sin depender de Android ni emulador.
 */
internal class ClienteRepositoryFalso : ClienteRepository {
    private val _clientes = MutableStateFlow<List<Cliente>>(emptyList())
    override val clientes: StateFlow<List<Cliente>> = _clientes.asStateFlow()

    private val _mascotas = MutableStateFlow<List<Mascota>>(emptyList())
    override val mascotas: StateFlow<List<Mascota>> = _mascotas.asStateFlow()

    init {
        val c1 = Cliente("c1", "Ana Pérez", "+56911112222", "ana@vet.cl", "Av. Providencia 100")
        val m1 = Mascota("m1", "Luna", "Perro", "Poodle", 3, c1)
        _clientes.value = listOf(c1)
        _mascotas.value = listOf(m1)
    }

    override fun obtenerTodos(): List<Cliente> = _clientes.value
    override fun obtenerMascotas(): List<Mascota> = _mascotas.value
    override fun obtenerMascotasPorCliente(clienteId: String): List<Mascota> =
        _mascotas.value.filter { it.dueno.id == clienteId }

    override fun buscarPorId(clienteId: String): Cliente? =
        _clientes.value.find { it.id == clienteId }

    override suspend fun registrarClienteYMascota(
        nombreDueno: String,
        correo: String,
        telefono: String,
        direccion: String,
        contraseniaPlana: String,
        nombreMascota: String,
        especie: String,
        raza: String,
        edad: Int
    ): Pair<Cliente, Mascota> {
        if (_clientes.value.any { it.correo.equals(correo.trim(), ignoreCase = true) }) {
            throw IllegalArgumentException("Ya existe un cliente registrado con el correo $correo.")
        }
        val nuevoCliente = Cliente("c${_clientes.value.size + 1}", nombreDueno.trim(), telefono.trim(), correo.trim(), direccion)
        val nuevaMascota = Mascota("m${_mascotas.value.size + 1}", nombreMascota.trim(), especie, raza, edad, nuevoCliente)
        _clientes.update { it + nuevoCliente }
        _mascotas.update { it + nuevaMascota }
        return Pair(nuevoCliente, nuevaMascota)
    }

    override suspend fun agregarMascotaACliente(
        clienteId: String,
        nombreMascota: String,
        especie: String,
        raza: String,
        edad: Int
    ): Mascota {
        val dueno = buscarPorId(clienteId) ?: throw IllegalArgumentException("Cliente no encontrado")
        val nuevaMascota = Mascota("m${_mascotas.value.size + 1}", nombreMascota.trim(), especie, raza, edad, dueno)
        _mascotas.update { it + nuevaMascota }
        return nuevaMascota
    }
}

internal class PedidoRepositoryFalso(clienteRepo: ClienteRepositoryFalso) : PedidoRepository {
    private val _pedidos = MutableStateFlow<List<Pedido>>(emptyList())
    override val pedidos: StateFlow<List<Pedido>> = _pedidos.asStateFlow()

    private val _consultas = MutableStateFlow<List<Consulta>>(emptyList())
    override val consultas: StateFlow<List<Consulta>> = _consultas.asStateFlow()

    init {
        val cliente = clienteRepo.obtenerTodos().first()
        val mascota = clienteRepo.obtenerMascotas().first()
        val prod = Producto(1, "Consulta", CategoriaProducto.CONSULTA, 10000.0)
        _pedidos.value = listOf(Pedido("p100aa", cliente, mascota, listOf(prod), EstadoPedido.REGISTRADO))
        _consultas.value = listOf(Consulta("con1", mascota, "Control", "Dra. Test", 11900.0))
    }

    override fun obtenerTodos(): List<Pedido> = _pedidos.value
    override fun obtenerConsultas(): List<Consulta> = _consultas.value

    override fun buscarPorId(pedidoId: String): Pedido? =
        _pedidos.value.find { it.id == pedidoId || it.codigoCorto.equals(pedidoId, ignoreCase = true) }

    override suspend fun registrarPedido(
        cliente: Cliente,
        mascota: Mascota?,
        productos: List<Producto>,
        direccionDespacho: String,
        observaciones: String
    ): Pair<Pedido, Consulta?> {
        val pedido = Pedido(
            id = "p${_pedidos.value.size + 1}00bb",
            cliente = cliente,
            mascota = mascota,
            productos = productos,
            estado = EstadoPedido.REGISTRADO,
            direccionDespacho = direccionDespacho,
            observaciones = observaciones
        )
        val consulta = mascota?.let {
            Consulta("con${_consultas.value.size + 1}", it, productos.joinToString { p -> p.nombre }, "Dra. Test", pedido.total)
        }
        _pedidos.update { it + pedido }
        if (consulta != null) _consultas.update { it + consulta }
        return Pair(pedido, consulta)
    }

    override suspend fun avanzarEstado(pedidoId: String): Pedido {
        val actual = _pedidos.value.find { it.id == pedidoId } ?: throw IllegalArgumentException("No encontrado")
        val actualizado = actual.copy(estado = actual.estado.siguiente())
        _pedidos.update { lista -> lista.map { if (it.id == pedidoId) actualizado else it } }
        return actualizado
    }

    override suspend fun cancelarPedido(pedidoId: String): Pedido {
        val actual = _pedidos.value.find { it.id == pedidoId } ?: throw IllegalArgumentException("No encontrado")
        val cancelado = actual.copy(estado = EstadoPedido.CANCELADO)
        _pedidos.update { lista -> lista.map { if (it.id == pedidoId) cancelado else it } }
        return cancelado
    }
}

class MainViewModelTest {

    @Test
    fun estadoInicial_calculaTotalesYVentasReactivamenteDesdeStateFlow() {
        val clienteRepo = ClienteRepositoryFalso()
        val pedidoRepo = PedidoRepositoryFalso(clienteRepo)
        val vm = MainViewModel(clienteRepo, pedidoRepo, demoraSimuladaMs = 0L)

        val resumen = vm.resumen.value
        assertEquals(1, resumen.totalClientes)
        assertEquals(1, resumen.totalMascotas)
        assertEquals(1, resumen.totalPedidos)
        assertEquals("Ana Pérez", resumen.ultimoCliente)
        assertEquals(11900.0, resumen.montoTotalPedidos, 0.01)
        assertEquals(1, vm.mascotasPorCliente.value["c1"]?.size)
    }

    @Test
    fun cambiarSeccionYGenerarResumen_actualizaEstadoYMuestraConfirmacion() = runBlocking {
        val clienteRepo = ClienteRepositoryFalso()
        val pedidoRepo = PedidoRepositoryFalso(clienteRepo)
        val vm = MainViewModel(clienteRepo, pedidoRepo, demoraSimuladaMs = 0L)

        vm.onSeccionChange("mascotas")
        assertEquals("mascotas", vm.seccionActiva)

        vm.ejecutarGenerarResumen()

        assertFalse(vm.cargando)
        assertFalse(vm.esErrorMensaje)
        assertTrue(vm.mensajeEstado.contains("Resumen actualizado"))
    }
}
