package com.example.appveterinaria.model

import org.junit.Assert.assertEquals
import org.junit.Test

class PedidoCalculosTest {

    private val clienteDemo = Cliente(
        nombre = "Ana Rojas",
        telefono = "+56 9 1111 2222",
        correo = "ana@vetcare.cl",
        direccion = "Santiago"
    )

    @Test
    fun calculoPedido_subtotalIvaYTotalSonExactos() {
        val productos = listOf(
            Producto(1, "Consulta", CategoriaProducto.CONSULTA, 25000.0),
            Producto(2, "Vacuna", CategoriaProducto.VACUNA, 15000.0)
        )
        val pedido = Pedido(cliente = clienteDemo, productos = productos)

        assertEquals(40000.0, pedido.subtotal, 0.01)
        assertEquals(7600.0, pedido.iva, 0.01)
        assertEquals(47600.0, pedido.total, 0.01)
    }

    @Test
    fun calcularTotalConIva_carritoCalculaConReglaDelModelo() {
        val consulta = Producto(1, "Consulta", CategoriaProducto.CONSULTA, 20000.0)
        val vacuna = Producto(2, "Vacuna", CategoriaProducto.VACUNA, 10000.0)
        val carrito = mapOf(consulta to 2, vacuna to 1) // subtotal = 50.000 -> total con IVA = 59.500

        assertEquals(59500.0, Pedido.calcularTotalConIva(carrito), 0.01)
    }

    @Test
    fun estadoPedido_progresoYAvanceDeEtapas() {
        val pedido = Pedido(
            cliente = clienteDemo,
            productos = emptyList(),
            estado = EstadoPedido.REGISTRADO
        )

        assertEquals(1f / 3f, pedido.progreso, 0.001f)
        assertEquals(EstadoPedido.EN_PREPARACION, pedido.estado.siguiente())
        assertEquals(EstadoPedido.COMPLETADO, EstadoPedido.EN_PREPARACION.siguiente())
        assertEquals(EstadoPedido.COMPLETADO, EstadoPedido.COMPLETADO.siguiente())
    }
}
