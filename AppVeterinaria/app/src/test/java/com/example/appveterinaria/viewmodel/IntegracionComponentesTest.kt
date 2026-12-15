package com.example.appveterinaria.viewmodel

import com.example.appveterinaria.di.AppContainer
import com.example.appveterinaria.di.VeterinariaViewModelFactory
import com.example.appveterinaria.model.EstadoPedido
import com.example.appveterinaria.provider.PedidosContract
import com.example.appveterinaria.receiver.MonitorSistema
import com.example.appveterinaria.repository.ClienteRepository
import com.example.appveterinaria.repository.PedidoRepository
import com.example.appveterinaria.repository.ProductoRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas de integración entre Contenedor/Factory (DIP), los 5 ViewModels reactivos (StateFlow),
 * contrato de ContentProvider y monitor de eventos del sistema (BroadcastReceiver / Service).
 */
class IntegracionComponentesTest {

    private class AppContainerFalso(
        override val clienteRepository: ClienteRepository = ClienteRepositoryFalso(),
        override val productoRepository: ProductoRepository = ProductoRepositoryFalso(),
        override val pedidoRepository: PedidoRepository = PedidoRepositoryFalso(clienteRepository as ClienteRepositoryFalso)
    ) : AppContainer

    @Test
    fun factory_instanciaLosCincoViewModelsSinAcoplarVistas() {
        val factory = VeterinariaViewModelFactory(AppContainerFalso())

        assertNotNull(factory.create(MainViewModel::class.java))
        assertNotNull(factory.create(ClientesViewModel::class.java))
        assertNotNull(factory.create(ConsultaViewModel::class.java))
        assertNotNull(factory.create(NuevoPedidoViewModel::class.java))
        assertNotNull(factory.create(PedidosViewModel::class.java))
    }

    @Test
    fun flujoCompleto_clientePedidoSeguimientoYResumenSincronizadosPorStateFlow() = runBlocking {
        val clienteRepo = ClienteRepositoryFalso()
        val pedidoRepo = PedidoRepositoryFalso(clienteRepo)
        val productoRepo = ProductoRepositoryFalso()

        val mainVm = MainViewModel(clienteRepo, pedidoRepo, demoraSimuladaMs = 0L)
        val clientesVm = ClientesViewModel(clienteRepo, demoraSimuladaMs = 0L)
        val nuevoPedidoVm = NuevoPedidoViewModel(clienteRepo, pedidoRepo, productoRepo, demoraSimuladaMs = 0L)
        val pedidosVm = PedidosViewModel(pedidoRepo, demoraSimuladaMs = 0L)

        // 1. Registrar nuevo cliente y mascota
        clientesVm.onNombreDuenoChange("Camila Vera")
        clientesVm.onCorreoChange("camila@vet.cl")
        clientesVm.onTelefonoChange("+56988887777")
        clientesVm.onDireccionChange("Las Condes 320")
        clientesVm.onContraseniaChange("segura2026")
        clientesVm.onNombreMascotaChange("Nube")
        clientesVm.onEspecieChange("Gato")
        clientesVm.onRazaChange("Angora")
        clientesVm.onEdadChange("2")
        clientesVm.ejecutarRegistrarNuevoCliente()

        val nuevoCliente = clienteRepo.obtenerTodos().last()
        assertEquals(2, mainVm.resumen.value.totalClientes)

        // 2. Crear pedido para ese cliente
        nuevoPedidoVm.seleccionarClienteParaPedido(nuevoCliente.id)
        nuevoPedidoVm.agregarProducto(productoRepo.obtenerTodos().first()) // $25.000 -> $29.750 con IVA
        val pedido = nuevoPedidoVm.ejecutarConfirmarPedido()

        assertNotNull(pedido)
        assertEquals(2, pedidosVm.pedidos.value.size)
        assertEquals(2, mainVm.resumen.value.totalPedidos)
        assertEquals(11900.0 + 29750.0, mainVm.resumen.value.montoTotalPedidos, 0.01)

        // 3. Cancelar pedido y validar que se descuenta del monto activo del resumen
        pedidosVm.ejecutarCancelarPedido(pedido!!.id)
        assertEquals(EstadoPedido.CANCELADO, pedidosVm.pedidos.value.last().estado)
        assertEquals(11900.0, mainVm.resumen.value.montoTotalPedidos, 0.01)
    }

    @Test
    fun contratosProviderYMonitorSistema_reaccionanAEventos() {
        assertEquals("content://com.example.appveterinaria.provider/pedidos", PedidosContract.CONTENT_URI_STRING)
        assertEquals("com.example.appveterinaria.permission.READ_PEDIDOS", PedidosContract.PERMISO_LECTURA)
        assertEquals("com.example.appveterinaria.permission.WRITE_PEDIDOS", PedidosContract.PERMISO_ESCRITURA)

        MonitorSistema.registrarModoAvion(true)
        assertTrue(MonitorSistema.estado.value.modoAvionActivo)
        assertFalse(MonitorSistema.estado.value.wifiConectado)

        MonitorSistema.registrarModoAvion(false)
        MonitorSistema.registrarCambioWifi(true)
        assertFalse(MonitorSistema.estado.value.modoAvionActivo)
        assertTrue(MonitorSistema.estado.value.wifiConectado)

        MonitorSistema.registrarEstadoServicio(enEjecucion = false, mensaje = "Notificación de prueba enviada.")
        assertTrue(MonitorSistema.estado.value.ultimoEventoServicio.contains("Notificación de prueba"))
    }
}
