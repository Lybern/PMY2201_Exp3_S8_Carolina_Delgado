package com.example.appveterinaria.viewmodel

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas unitarias de ClientesViewModel y actualización reactiva hacia MainViewModel.
 */
class ClientesViewModelTest {

    @Test
    fun validacionTiempoReal_muestraErroresMientrasUsuarioEscribe() {
        val vm = ClientesViewModel(ClienteRepositoryFalso(), demoraSimuladaMs = 0L)

        vm.onCorreoChange("correo-malo")
        vm.onTelefonoChange("123")
        vm.onContraseniaChange("12")
        vm.onEdadChange("80")

        assertNotNull(vm.errorCorreo)
        assertNotNull(vm.errorTelefono)
        assertNotNull(vm.errorContrasenia)
        assertNotNull(vm.errorEdad)

        vm.onCorreoChange("luis@vet.cl")
        vm.onTelefonoChange("+56922223333")
        vm.onContraseniaChange("vet2026")
        vm.onEdadChange("4")

        assertNull(vm.errorCorreo)
        assertNull(vm.errorTelefono)
        assertNull(vm.errorContrasenia)
        assertNull(vm.errorEdad)
    }

    @Test
    fun registrarNuevoCliente_actualizaMainViewModelAutomaticamenteSinRefrescar() = runBlocking {
        val clienteRepo = ClienteRepositoryFalso()
        val pedidoRepo = PedidoRepositoryFalso(clienteRepo)
        val clientesVm = ClientesViewModel(clienteRepo, demoraSimuladaMs = 0L)
        val mainVm = MainViewModel(clienteRepo, pedidoRepo, demoraSimuladaMs = 0L)

        clientesVm.onNombreDuenoChange("Luis Soto")
        clientesVm.onCorreoChange("luis@vet.cl")
        clientesVm.onTelefonoChange("+56922223333")
        clientesVm.onDireccionChange("Providencia 100")
        clientesVm.onContraseniaChange("vet2026")
        clientesVm.onNombreMascotaChange("Rocky")
        clientesVm.onEspecieChange("Perro")
        clientesVm.onRazaChange("Beagle")
        clientesVm.onEdadChange("4")

        clientesVm.ejecutarRegistrarNuevoCliente()

        assertFalse(clientesVm.esErrorMensaje)
        assertEquals("", clientesVm.nombreDueno)

        // Sin llamar a refrescarDatos(): MainViewModel se actualiza solo por StateFlow
        assertEquals(2, mainVm.resumen.value.totalClientes)
        assertEquals(2, mainVm.resumen.value.totalMascotas)
        assertEquals("Luis Soto", mainVm.resumen.value.ultimoCliente)
    }
}
