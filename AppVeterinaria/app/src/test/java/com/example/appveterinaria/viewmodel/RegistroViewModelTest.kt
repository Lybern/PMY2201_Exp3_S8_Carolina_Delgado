package com.example.appveterinaria.viewmodel

import com.example.appveterinaria.model.CategoriaProducto
import com.example.appveterinaria.model.EstadoPedido
import com.example.appveterinaria.model.Producto
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas unitarias y de integración entre RegistroViewModel, MainViewModel y los repositorios
 * compartidos (validando que los cambios registrados se reflejen entre ViewModels).
 */
class RegistroViewModelTest {

    @Test
    fun guardarRegistroConCamposVacios_muestraErrorSinModificarRepositorio() {
        val clienteRepo = ClienteRepositoryFalso()
        val pedidoRepo = PedidoRepositoryFalso(clienteRepo)
        val vm = RegistroViewModel(clienteRepo, pedidoRepo)

        vm.guardarRegistro()

        assertTrue(vm.esErrorMensaje)
        assertTrue(vm.mensajeEstado.isNotBlank())
        assertEquals(1, clienteRepo.obtenerTodos().size)
    }

    @Test
    fun registrarNuevoCliente_actualizaRepositorioYSeReflejaEnMainViewModel() = runBlocking {
        val clienteRepo = ClienteRepositoryFalso()
        val pedidoRepo = PedidoRepositoryFalso(clienteRepo)
        val registroVm = RegistroViewModel(clienteRepo, pedidoRepo)
        val mainVm = MainViewModel(clienteRepo, pedidoRepo)

        registroVm.onNombreDuenoChange("Luis Soto")
        registroVm.onCorreoChange("luis@vet.cl")
        registroVm.onTelefonoChange("+56922223333")
        registroVm.onDireccionChange("Providencia 100")
        registroVm.onContraseniaChange("vet2026")
        registroVm.onNombreMascotaChange("Rocky")
        registroVm.onEspecieChange("Perro")
        registroVm.onRazaChange("Beagle")
        registroVm.onEdadChange("4")

        registroVm.ejecutarRegistrarNuevoCliente(delayMs = 0L)

        // RegistroViewModel limpió el formulario y guardó correctamente
        assertFalse(registroVm.esErrorMensaje)
        assertEquals("", registroVm.nombreDueno)
        assertEquals(2, registroVm.totalClientes)
        assertEquals(2, registroVm.totalMascotas)

        // Al refrescar MainViewModel (al volver a Inicio), los totales suben (Lámina 28)
        mainVm.refrescarDatos()
        assertEquals(2, mainVm.totalClientes)
        assertEquals(2, mainVm.totalMascotas)
        assertEquals("Luis Soto", mainVm.ultimoCliente)
    }

    @Test
    fun carritoConfirmarPedidoYAvanzarEstado_actualizaTotalesYFiltros() = runBlocking {
        val clienteRepo = ClienteRepositoryFalso()
        val pedidoRepo = PedidoRepositoryFalso(clienteRepo)
        val vm = RegistroViewModel(clienteRepo, pedidoRepo)
        val vacuna = Producto(2, "Vacuna", CategoriaProducto.VACUNA, 20000.0)

        vm.agregarProducto(vacuna)
        assertEquals(1, vm.cantidadCarrito)
        assertEquals(23800.0, vm.totalCarrito, 0.01) // 20.000 + 19% IVA (regla del Model)

        vm.ejecutarConfirmarPedido(delayMs = 0L)

        assertFalse(vm.esErrorMensaje)
        assertEquals(0, vm.cantidadCarrito)
        assertEquals(2, vm.totalPedidos)

        val nuevoPedidoId = vm.pedidos.last().id
        vm.ejecutarAvanzarEstadoPedido(nuevoPedidoId, delayMs = 0L)
        assertEquals(EstadoPedido.EN_PREPARACION, vm.pedidos.last().estado)

        vm.onFiltroPedidosChange("ACTIVOS")
        assertEquals(2, vm.pedidosFiltrados.size)
        vm.onFiltroPedidosChange("COMPLETADOS")
        assertTrue(vm.pedidosFiltrados.isEmpty())
    }
}
