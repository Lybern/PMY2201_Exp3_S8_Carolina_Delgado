package com.example.appveterinaria.viewmodel

import com.example.appveterinaria.model.EstadoPedido
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas unitarias de NuevoPedidoViewModel y PedidosViewModel:
 * validaciones en tiempo real, precarga por Intent, confirmación, actualización y cancelación.
 */
class PedidosYFormularioViewModelTest {

    @Test
    fun nuevoPedido_validaCantidadYDireccionEnTiempoReal() {
        val clienteRepo = ClienteRepositoryFalso()
        val pedidoRepo = PedidoRepositoryFalso(clienteRepo)
        val productoRepo = ProductoRepositoryFalso()
        val vm = NuevoPedidoViewModel(clienteRepo, pedidoRepo, productoRepo, demoraSimuladaMs = 0L)

        vm.onCantidadRapidaChange("0")
        assertNotNull(vm.errorCantidadRapida)
        vm.onCantidadRapidaChange("25")
        assertNotNull(vm.errorCantidadRapida)
        vm.onCantidadRapidaChange("abc")
        assertNotNull(vm.errorCantidadRapida)

        vm.onCantidadRapidaChange("2")
        assertNull(vm.errorCantidadRapida)

        vm.onDireccionDespachoChange("123")
        assertNotNull(vm.errorDireccion)
        assertFalse(vm.formularioPedidoValido)

        vm.onDireccionDespachoChange("Av. Providencia 1420")
        vm.agregarProductoConCantidadRapida(productoRepo.obtenerTodos().first())
        assertEquals(2, vm.cantidadCarrito)
        assertTrue(vm.formularioPedidoValido)
    }

    @Test
    fun precargarDesdeIntent_soportaExplicitExtraYTextoCompartidoActionSend() {
        val clienteRepo = ClienteRepositoryFalso()
        val pedidoRepo = PedidoRepositoryFalso(clienteRepo)
        val productoRepo = ProductoRepositoryFalso()
        val vm = NuevoPedidoViewModel(clienteRepo, pedidoRepo, productoRepo, demoraSimuladaMs = 0L)

        vm.precargarDesdeIntent(
            clienteId = "c1",
            productoId = 2,
            textoCompartido = "Vacuna para Luna en la tarde"
        )

        assertEquals(1, vm.cantidadCarrito)
        assertEquals("Vacuna para Luna en la tarde", vm.observaciones)
        assertTrue(vm.mensajeEstado.contains("Intent Filter"))
    }

    @Test
    fun confirmarAvanzarYCancelarPedido_propagaCambiosPorStateFlow() = runBlocking {
        val clienteRepo = ClienteRepositoryFalso()
        val pedidoRepo = PedidoRepositoryFalso(clienteRepo)
        val productoRepo = ProductoRepositoryFalso()

        val nuevoPedidoVm = NuevoPedidoViewModel(clienteRepo, pedidoRepo, productoRepo, demoraSimuladaMs = 0L)
        val pedidosVm = PedidosViewModel(pedidoRepo, demoraSimuladaMs = 0L)

        val vacuna = productoRepo.obtenerTodos()[1] // $18.500
        nuevoPedidoVm.agregarProducto(vacuna)
        val confirmado = nuevoPedidoVm.ejecutarConfirmarPedido()

        assertNotNull(confirmado)
        assertEquals(0, nuevoPedidoVm.cantidadCarrito)
        // PedidosViewModel refleja inmediatamente el nuevo pedido vía StateFlow
        assertEquals(2, pedidosVm.pedidos.value.size)

        val avanzado = pedidosVm.ejecutarAvanzarEstadoPedido(confirmado!!.id)
        assertEquals(EstadoPedido.EN_PREPARACION, avanzado?.estado)

        val cancelado = pedidosVm.ejecutarCancelarPedido(confirmado.id)
        assertEquals(EstadoPedido.CANCELADO, cancelado?.estado)
        assertEquals(1, pedidosVm.cantidadCancelados.value)

        pedidosVm.onFiltroPedidosChange("CANCELADOS")
        assertEquals(1, pedidosVm.pedidosFiltrados.value.size)

        pedidosVm.destacarPedidoDesdeDeepLink(confirmado.codigoCorto)
        assertEquals(confirmado.id, pedidosVm.pedidoDestacadoId)
    }
}
