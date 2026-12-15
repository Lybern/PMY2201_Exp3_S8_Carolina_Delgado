package com.example.appveterinaria.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FormatoYSeguridadTest {

    @Test
    fun formatoClp_formateaEnterosYDecimalesConSeparadorMiles() {
        assertEquals("$ 25.000", 25000.clp())
        assertEquals("$ 34.990", 34990.4.clp())
        assertEquals("$ 0", 0.0.clp())
    }

    @Test
    fun hashContrasenia_noAlmacenaTextoPlanoYVerificaCorrectamente() {
        val clavePlana = "MascotaSegura123"
        val hash = Seguridad.hashContrasenia(clavePlana)

        assertTrue(hash.isNotBlank())
        assertNotEquals(clavePlana, hash)
        assertFalse(hash.contains(clavePlana))
        assertTrue(Seguridad.verificarContrasenia(clavePlana, hash))
        assertFalse(Seguridad.verificarContrasenia("ClaveIncorrecta", hash))
    }

    @Test
    fun hashContrasenia_generaSaltDistintoPorLlamada() {
        val hash1 = Seguridad.hashContrasenia("clave1234")
        val hash2 = Seguridad.hashContrasenia("clave1234")
        assertNotEquals(hash1, hash2)
        assertTrue(Seguridad.verificarContrasenia("clave1234", hash1))
        assertTrue(Seguridad.verificarContrasenia("clave1234", hash2))
    }
}
