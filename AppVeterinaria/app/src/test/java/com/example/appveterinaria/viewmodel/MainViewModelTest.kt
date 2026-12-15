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
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Repositorios falsos compartidos para pruebas unitarias e integración entre
 * Model, MainViewModel y RegistroViewModel sin depender de Android ni emulador.
 */
internal class ClienteRepositoryFalso : ClienteRepository {
    val clientes = mutableListOf<Cliente>()
    val mascotas = mutableListOf<Mascota>()

    init {
        val c1 = Cliente("c1", "Ana Pérez", "+56911112222", "ana@vet.cl", "Santiago")
        val m1 = Mascota("m1", "Luna", "Perro", "Poodle", 3, c1)
        clientes.add(c1)
        mascotas.add(m1)
    }

    override fun obtenerTodos(): List<Cliente> = clientes.toList()
    override fun obtenerMascotas(): List<Mascota> = mascotas.toList()
    override fun obtenerMascotasPorCliente(clienteId: String): List<Mascota> =
        mascotas.filter { it.dueno.id == clienteId }

    override fun buscarPorId(clienteId: String): Cliente? = clientes.find { it.id == clienteId }

    override suspend fun registrarClienteYMascota(
        nombreDueno: String,
        correo: String,
        telefono: String,
        direccion: String,
        contraseniaPlana: String,
        nombreMascota: String,
        especie: String,
        raza: String,
        edad: Int,
        delayMs: Long
    ): Pair<Cliente, Mascota> {
        if (clientes.any { it.correo.equals(correo.trim(), ignoreCase = true) }) {
            throw IllegalArgumentException("Ya existe un cliente registrado con el correo $correo.")
        }
        val nuevoCliente = Cliente("c${clientes.size + 1}", nombreDueno.trim(), telefono.trim(), correo.trim(), direccion)
        val nuevaMascota = Mascota("m${mascotas.size + 1}", nombreMascota.trim(), especie, raza, edad, nuevoCliente)
        clientes.add(nuevoCliente)
        mascotas.add(nuevaMascota)
        return Pair(nuevoCliente, nuevaMascota)
    }

    override suspend fun agregarMascotaACliente(
        clienteId: String,
        nombreMascota: String,
        especie: String,
        raza: String,
        edad: Int,
        delayMs: Long
    ): Mascota {
        val dueno = buscarPorId(clienteId) ?: throw IllegalArgumentException("Cliente no encontrado")
        val nuevaMascota = Mascota("m${mascotas.size + 1}", nombreMascota.trim(), especie, raza, edad, dueno)
        mascotas.add(nuevaMascota)
        return nuevaMascota
    }
}

internal class PedidoRepositoryFalso(clienteRepo: ClienteRepositoryFalso) : PedidoRepository {
    val pedidos = mutableListOf<Pedido>()
    val consultas = mutableListOf<Consulta>()

    init {
        val cliente = clienteRepo.clientes.first()
        val mascota = clienteRepo.mascotas.first()
        val prod = Producto(1, "Consulta", CategoriaProducto.CONSULTA, 10000.0)
        pedidos.add(Pedido("p1", cliente, mascota, listOf(prod), EstadoPedido.REGISTRADO))
        consultas.add(Consulta("con1", mascota, "Control", "Dra. Test", 11900.0))
    }

    override fun obtenerTodos(): List<Pedido> = pedidos.toList()
    override fun obtenerConsultas(): List<Consulta> = consultas.toList()

    override suspend fun registrarPedido(
        cliente: Cliente,
        mascota: Mascota?,
        productos: List<Producto>,
        delayMs: Long
    ): Pair<Pedido, Consulta?> {
        val pedido = Pedido("p${pedidos.size + 1}", cliente, mascota, productos, EstadoPedido.REGISTRADO)
        val consulta = mascota?.let {
            Consulta("con${consultas.size + 1}", it, productos.joinToString { p -> p.nombre }, "Dra. Test", pedido.total)
        }
        pedidos.add(pedido)
        if (consulta != null) consultas.add(consulta)
        return Pair(pedido, consulta)
    }

    override suspend fun avanzarEstado(pedidoId: String, delayMs: Long): Pedido {
        val idx = pedidos.indexOfFirst { it.id == pedidoId }
        val actualizado = pedidos[idx].copy(estado = pedidos[idx].estado.siguiente())
        pedidos[idx] = actualizado
        return actualizado
    }

    override suspend fun sincronizarResumen(delayMs: Long) = Unit
}

class MainViewModelTest {

    @Test
    fun estadoInicial_calculaTotalesYVentasDesdeModel() {
        val clienteRepo = ClienteRepositoryFalso()
        val pedidoRepo = PedidoRepositoryFalso(clienteRepo)

        val vm = MainViewModel(clienteRepo, pedidoRepo)

        assertEquals(1, vm.totalClientes)
        assertEquals(1, vm.totalMascotas)
        assertEquals(1, vm.totalPedidos)
        assertEquals("Ana Pérez", vm.ultimoCliente)
        assertEquals(11900.0, vm.totalVentas, 0.01) // 10.000 + 19% IVA calculado en Pedido
        assertEquals(1, vm.mascotasPorCliente["c1"]?.size)
    }

    @Test
    fun cambiarSeccionYGenerarResumen_actualizaEstadoYMuestraConfirmacion() = runBlocking {
        val clienteRepo = ClienteRepositoryFalso()
        val pedidoRepo = PedidoRepositoryFalso(clienteRepo)
        val vm = MainViewModel(clienteRepo, pedidoRepo)

        vm.onSeccionChange("mascotas")
        assertEquals("mascotas", vm.seccionActiva)

        vm.ejecutarGenerarResumen(delayMs = 0L)

        assertFalse(vm.cargando)
        assertFalse(vm.esErrorMensaje)
        assertTrue(vm.mensajeEstado.contains("Resumen actualizado"))
    }
}
