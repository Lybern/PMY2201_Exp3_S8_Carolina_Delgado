package com.example.appveterinaria.util

import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Utilidad para evitar el almacenamiento de contraseñas en texto plano.
 * Genera un hash SHA-256 con salt aleatorio por cada credencial.
 */
object Seguridad {
    private const val ALGORITMO = "SHA-256"
    private const val TAMANO_SALT_BYTES = 16
    private const val SEPARADOR = ":"

    fun hashContrasenia(contraseniaPlana: String): String {
        val limpia = contraseniaPlana.trim()
        if (limpia.isEmpty()) return ""

        val salt = ByteArray(TAMANO_SALT_BYTES)
        SecureRandom().nextBytes(salt)
        val saltHex = salt.toHex()
        val digestHex = calcularSha256(saltHex + limpia)
        return "$saltHex$SEPARADOR$digestHex"
    }

    fun verificarContrasenia(contraseniaPlana: String, hashAlmacenado: String): Boolean {
        val limpia = contraseniaPlana.trim()
        if (limpia.isEmpty() || hashAlmacenado.isBlank()) return false

        val partes = hashAlmacenado.split(SEPARADOR)
        if (partes.size != 2) return false

        val (saltHex, hashEsperado) = partes
        val hashCalculado = calcularSha256(saltHex + limpia)
        return MessageDigest.isEqual(
            hashCalculado.toByteArray(Charsets.UTF_8),
            hashEsperado.toByteArray(Charsets.UTF_8)
        )
    }

    private fun calcularSha256(entrada: String): String {
        val digest = MessageDigest.getInstance(ALGORITMO)
            .digest(entrada.toByteArray(Charsets.UTF_8))
        return digest.toHex()
    }

    private fun ByteArray.toHex(): String =
        joinToString("") { byte -> "%02x".format(byte) }
}
