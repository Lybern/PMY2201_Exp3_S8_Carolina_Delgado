package com.example.appveterinaria.repository

import com.example.appveterinaria.model.CategoriaProducto
import com.example.appveterinaria.model.EstadoPedido
import com.example.appveterinaria.util.Seguridad
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test

class RepositoriosLocalesTest {

    @Before
    fun setUp() {
        PedidoRepositoryLocal.onPedidosActualizados = null
        ClienteRepositoryLocal.reiniciarDatosBase()
        PedidoRepositoryLocal.reiniciarDatosBase()
    }

    @Test
    fun productoRepository_filtraPorTextoCategoriaYBuscaPorId() {
        val todos = ProductoRepositoryLocal.obtenerTodos()
        assertEquals(6, todos.size)
        assertEquals(6, ProductoRepositoryLocal.productos.value.size)

        val porTexto = ProductoRepositoryLocal.buscar(texto = "vacuna")
        assertEquals(1, porTexto.size)
        assertEquals(CategoriaProducto.VACUNA, porTexto.first().categoria)

        val porCategoria = ProductoRepositoryLocal.buscar(categoria = CategoriaProducto.CONSULTA)
        assertEquals(3, porCategoria.size)

        assertNotNull(ProductoRepositoryLocal.buscarPorId(1))
    }

    @Test
    fun clienteRepository_emiteStateFlowConHashYRechazaCorreoDuplicado() = runBlocking {
        val iniciales = ClienteRepositoryLocal.clientes.value.size

        val (cliente, mascota) = ClienteRepositoryLocal.registrarClienteYMascota(
            nombreDueno = "Fernanda Lagos",
            correo = "fernanda@vetcare.cl",
            telefono = "+56 9 5555 4444",
            direccion = "Ñuñoa",
            contraseniaPlana = "claveSegura",
            nombreMascota = "Toby",
            especie = "Perro",
            raza = "Beagle",
            edad = 4
        )

        assertEquals(iniciales + 1, ClienteRepositoryLocal.clientes.value.size)
        assertEquals("Toby", mascota.nombre)
        assertNotEquals("claveSegura", cliente.contraseniaHash)
        assertTrue(Seguridad.verificarContrasenia("claveSegura", cliente.contraseniaHash))

        try {
            ClienteRepositoryLocal.registrarClienteYMascota(
                nombreDueno = "Duplicado",
                correo = "fernanda@vetcare.cl",
                telefono = "+56 9 1111 2222",
                direccion = "Santiago",
                contraseniaPlana = "1234",
                nombreMascota = "Max",
                especie = "Perro",
                raza = "Poodle",
                edad = 2
            )
            fail("Debió lanzar IllegalArgumentException por correo duplicado")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("Ya existe un cliente"))
        }
    }

    @Test
    fun clienteRepository_agregarMascotaExistenteActualizaStateFlow() = runBlocking {
        val clienteExistente = ClienteRepositoryLocal.clientes.value.first()
        val clientesAntes = ClienteRepositoryLocal.clientes.value.size
        val mascotasAntes = ClienteRepositoryLocal.mascotas.value.size

        val nuevaMascota = ClienteRepositoryLocal.agregarMascotaACliente(
            clienteId = clienteExistente.id,
            nombreMascota = "Nala",
            especie = "Gato",
            raza = "Persa",
            edad = 1
        )

        assertEquals(clientesAntes, ClienteRepositoryLocal.clientes.value.size)
        assertEquals(mascotasAntes + 1, ClienteRepositoryLocal.mascotas.value.size)
        assertEquals(clienteExistente.id, nuevaMascota.dueno.id)
    }

    @Test
    fun pedidoRepository_registraAvanzaCancelaYNotificaObservador() = runBlocking {
        var invocacionesObservador = 0
        PedidoRepositoryLocal.onPedidosActualizados = { invocacionesObservador++ }

        val cliente = ClienteRepositoryLocal.clientes.value.first()
        val mascota = ClienteRepositoryLocal.obtenerMascotasPorCliente(cliente.id).first()
        val servicio = ProductoRepositoryLocal.obtenerTodos().first()

        val (pedido, consulta) = PedidoRepositoryLocal.registrarPedido(
            cliente = cliente,
            mascota = mascota,
            productos = listOf(servicio),
            direccionDespacho = "Av. Providencia 1420",
            observaciones = "Urgente"
        )

        assertEquals(EstadoPedido.REGISTRADO, pedido.estado)
        assertNotNull(consulta)
        assertNotNull(PedidoRepositoryLocal.buscarPorId(pedido.codigoCorto))

        val avanzado = PedidoRepositoryLocal.avanzarEstado(pedido.id)
        assertEquals(EstadoPedido.EN_PREPARACION, avanzado.estado)

        val cancelado = PedidoRepositoryLocal.cancelarPedido(pedido.id)
        assertEquals(EstadoPedido.CANCELADO, cancelado.estado)
        assertEquals(3, invocacionesObservador)
    }
}
