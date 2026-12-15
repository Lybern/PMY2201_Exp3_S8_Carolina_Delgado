package com.example.appveterinaria.repository

import com.example.appveterinaria.model.CategoriaProducto
import com.example.appveterinaria.model.EstadoPedido
import com.example.appveterinaria.util.Seguridad
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test

class RepositoriosLocalesTest {

    @Before
    fun setUp() {
        ClienteRepositoryLocal.reiniciarDatosBase()
        PedidoRepositoryLocal.reiniciarDatosBase()
    }

    @Test
    fun productoRepository_filtraPorTextoYCategoria() {
        val todos = ProductoRepositoryLocal.obtenerTodos()
        assertEquals(6, todos.size)

        val porTexto = ProductoRepositoryLocal.buscar(texto = "vacuna")
        assertEquals(1, porTexto.size)
        assertEquals(CategoriaProducto.VACUNA, porTexto.first().categoria)

        val porCategoria = ProductoRepositoryLocal.buscar(categoria = CategoriaProducto.CONSULTA)
        assertEquals(3, porCategoria.size)
        assertTrue(porCategoria.all { it.categoria == CategoriaProducto.CONSULTA })
    }

    @Test
    fun clienteRepository_registraConHashYRechazaCorreoDuplicado() = runBlocking {
        val iniciales = ClienteRepositoryLocal.obtenerTodos().size

        val (cliente, mascota) = ClienteRepositoryLocal.registrarClienteYMascota(
            nombreDueno = "Fernanda Lagos",
            correo = "fernanda@vetcare.cl",
            telefono = "+56 9 5555 4444",
            direccion = "Ñuñoa",
            contraseniaPlana = "claveSegura",
            nombreMascota = "Toby",
            especie = "Perro",
            raza = "Beagle",
            edad = 4,
            delayMs = 0L
        )

        assertEquals(iniciales + 1, ClienteRepositoryLocal.obtenerTodos().size)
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
                edad = 2,
                delayMs = 0L
            )
            fail("Debió lanzar IllegalArgumentException por correo duplicado")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("Ya existe un cliente"))
        }
    }

    @Test
    fun clienteRepository_agregarMascotaExistenteNoDuplicaDueno() = runBlocking {
        val clienteExistente = ClienteRepositoryLocal.obtenerTodos().first()
        val clientesAntes = ClienteRepositoryLocal.obtenerTodos().size
        val mascotasAntes = ClienteRepositoryLocal.obtenerMascotas().size

        val nuevaMascota = ClienteRepositoryLocal.agregarMascotaACliente(
            clienteId = clienteExistente.id,
            nombreMascota = "Nala",
            especie = "Gato",
            raza = "Persa",
            edad = 1,
            delayMs = 0L
        )

        assertEquals(clientesAntes, ClienteRepositoryLocal.obtenerTodos().size)
        assertEquals(mascotasAntes + 1, ClienteRepositoryLocal.obtenerMascotas().size)
        assertEquals(clienteExistente.id, nuevaMascota.dueno.id)
    }

    @Test
    fun pedidoRepository_registraPedidoYAvanzaEstado() = runBlocking {
        val cliente = ClienteRepositoryLocal.obtenerTodos().first()
        val mascota = ClienteRepositoryLocal.obtenerMascotasPorCliente(cliente.id).first()
        val servicio = ProductoRepositoryLocal.obtenerTodos().first()

        val (pedido, consulta) = PedidoRepositoryLocal.registrarPedido(
            cliente = cliente,
            mascota = mascota,
            productos = listOf(servicio),
            delayMs = 0L
        )

        assertEquals(cliente.id, pedido.cliente.id)
        assertEquals(mascota.id, pedido.mascota?.id)
        assertEquals(EstadoPedido.REGISTRADO, pedido.estado)
        assertTrue(consulta != null)

        val avanzado = PedidoRepositoryLocal.avanzarEstado(pedido.id, delayMs = 0L)
        assertEquals(EstadoPedido.EN_PREPARACION, avanzado.estado)
    }
}
