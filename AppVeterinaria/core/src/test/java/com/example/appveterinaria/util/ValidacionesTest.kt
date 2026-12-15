package com.example.appveterinaria.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacionesTest {

    @Test
    fun correoValido_retornaTrue() {
        assertTrue(Validaciones.esCorreoValido("carolina.delgado@vetcare.cl"))
        assertTrue(Validaciones.esCorreoValido("  usuario+1@dominio.com  "))
    }

    @Test
    fun correoInvalido_retornaFalse() {
        assertFalse(Validaciones.esCorreoValido("sin-arroba.cl"))
        assertFalse(Validaciones.esCorreoValido("usuario@"))
        assertFalse(Validaciones.esCorreoValido(""))
    }

    @Test
    fun telefonoValido_aceptaFormatoChilenoConSimbolos() {
        assertTrue(Validaciones.esTelefonoValido("+56 9 8765 4321"))
        assertTrue(Validaciones.esTelefonoValido("912345678"))
    }

    @Test
    fun telefonoInvalido_rechazaMuyCortoOMuyLargo() {
        assertFalse(Validaciones.esTelefonoValido("1234567"))
        assertFalse(Validaciones.esTelefonoValido("1234567890123"))
    }

    @Test
    fun validarRegistro_datosCorrectos_retornaNull() {
        val error = Validaciones.validarRegistro(
            nombreDueno = "Carolina Delgado",
            correo = "carolina@vetcare.cl",
            telefono = "+56 9 8765 4321",
            contrasenia = "vet2026",
            nombreMascota = "Luna",
            edadTexto = "3"
        )
        assertNull(error)
    }

    @Test
    fun validarRegistro_contraseniaCorta_retornaMensajeError() {
        val error = Validaciones.validarRegistro(
            nombreDueno = "Carolina Delgado",
            correo = "carolina@vetcare.cl",
            telefono = "+56 9 8765 4321",
            contrasenia = "12",
            nombreMascota = "Luna",
            edadTexto = "3"
        )
        assertNotNull(error)
        assertTrue(error!!.contains("4 caracteres"))
    }

    @Test
    fun validarMascota_edadFueraDeRango_retornaError() {
        assertEquals(
            "Ingresa una edad válida para la mascota (0 a 35 años).",
            Validaciones.validarMascota("Rocky", "45")
        )
    }

    @Test
    fun validarMascota_datosCorrectos_retornaNull() {
        assertNull(Validaciones.validarMascota("Rocky", "5"))
    }

    @Test
    fun validarCantidadPedido_rechazaCeroFueraDeRangoYLetras() {
        assertNotNull(Validaciones.validarCantidadPedido(""))
        assertNotNull(Validaciones.validarCantidadPedido("0"))
        assertNotNull(Validaciones.validarCantidadPedido("25"))
        assertNotNull(Validaciones.validarCantidadPedido("abc"))
        assertNull(Validaciones.validarCantidadPedido("1"))
        assertNull(Validaciones.validarCantidadPedido("10"))
    }

    @Test
    fun validarDireccionYObservaciones_validaLongitud() {
        assertNotNull(Validaciones.validarDireccionDespacho(""))
        assertNotNull(Validaciones.validarDireccionDespacho("Av 1"))
        assertNull(Validaciones.validarDireccionDespacho("Av. Providencia 1420"))

        assertNull(Validaciones.validarObservaciones("Sin observaciones"))
        assertNotNull(Validaciones.validarObservaciones("x".repeat(201)))
    }
}
