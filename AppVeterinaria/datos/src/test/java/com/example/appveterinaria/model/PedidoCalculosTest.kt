package com.example.appveterinaria.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PedidoCalculosTest {

    private val clienteDemo = Cliente(
        nombre = "Ana Rojas",
        telefono = "+56 9 1111 2222",
        correo = "ana@vetcare.cl",
        direccion = "Av. Providencia 500"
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
        val carrito = mapOf(consulta to 2, vacuna to 1)

        assertEquals(59500.0, Pedido.calcularTotalConIva(carrito), 0.01)
    }

    @Test
    fun estadoPedido_progresoAvanceYCancelacion() {
        val pedido = Pedido(
            cliente = clienteDemo,
            productos = emptyList(),
            estado = EstadoPedido.REGISTRADO
        )

        assertEquals(1f / 3f, pedido.progreso, 0.001f)
        assertTrue(pedido.estado.puedeAvanzar)
        assertTrue(pedido.estado.puedeCancelar)
        assertEquals(EstadoPedido.EN_PREPARACION, pedido.estado.siguiente())
        assertEquals(EstadoPedido.COMPLETADO, EstadoPedido.EN_PREPARACION.siguiente())
        assertEquals(EstadoPedido.COMPLETADO, EstadoPedido.COMPLETADO.siguiente())

        val cancelado = pedido.copy(estado = EstadoPedido.CANCELADO)
        assertEquals(0f, cancelado.progreso, 0.001f)
        assertFalse(cancelado.estado.puedeAvanzar)
        assertFalse(cancelado.estado.puedeCancelar)
    }

    @Test
    fun resumenParaCompartir_incluyeDatosDelPedidoYDeepLink() {
        val prod = Producto(1, "Consulta General", CategoriaProducto.CONSULTA, 25000.0)
        val pedido = Pedido(
            id = "ped-999abc",
            cliente = clienteDemo,
            productos = listOf(prod),
            observaciones = "Traer carnet"
        )

        val texto = pedido.resumenParaCompartir()

        assertTrue(texto.contains("Ana Rojas"))
        assertTrue(texto.contains("Consulta General"))
        assertTrue(texto.contains("Traer carnet"))
        assertTrue(texto.contains("appveterinaria://pedido/PED-99"))
    }
}
