package com.example.appveterinaria.util

/**
 * Utilidades puras de validación para clientes, mascotas y formularios de pedidos (SRP).
 * Incluyen validaciones por campo para retroalimentación en tiempo real en OutlinedTextField.
 */
object Validaciones {
    private val REGEX_CORREO = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val REGEX_NO_DIGITO = Regex("\\D")

    fun esCorreoValido(correo: String): Boolean =
        REGEX_CORREO.matches(correo.trim())

    fun esTelefonoValido(telefono: String): Boolean {
        val digitos = telefono.replace(REGEX_NO_DIGITO, "")
        return digitos.length in 8..12
    }

    fun validarNombre(nombre: String, etiqueta: String = "El nombre"): String? {
        val limpio = nombre.trim()
        if (limpio.isEmpty()) return "$etiqueta es obligatorio."
        if (limpio.length < 3) return "$etiqueta debe tener al menos 3 caracteres."
        return null
    }

    fun validarCorreo(correo: String): String? {
        val limpio = correo.trim()
        if (limpio.isEmpty()) return "Ingresa un correo electrónico."
        if (!esCorreoValido(limpio)) return "El correo no tiene un formato válido."
        return null
    }

    fun validarTelefono(telefono: String): String? {
        val limpio = telefono.trim()
        if (limpio.isEmpty()) return "Ingresa un teléfono de contacto."
        if (!esTelefonoValido(limpio)) return "El teléfono debe tener entre 8 y 12 dígitos."
        return null
    }

    fun validarContrasenia(contrasenia: String): String? {
        val limpia = contrasenia.trim()
        if (limpia.isEmpty()) {
            return "Ingresa una contraseña de al menos 4 caracteres."
        }
        if (limpia.length < 4) {
            return "La contraseña debe tener al menos 4 caracteres."
        }
        return null
    }

    fun validarEdadMascota(edadTexto: String): String? {
        if (edadTexto.isBlank()) return "Ingresa la edad de la mascota."
        val edad = edadTexto.trim().toIntOrNull()
        if (edad == null || edad !in 0..35) {
            return "Ingresa una edad válida para la mascota (0 a 35 años)."
        }
        return null
    }

    fun validarMascota(
        nombreMascota: String,
        edadTexto: String
    ): String? {
        if (nombreMascota.isBlank() || edadTexto.isBlank()) {
            return "Completa el nombre y la edad de la mascota."
        }
        val edad = edadTexto.filter { it.isDigit() }.toIntOrNull()
        if (edad == null || edad !in 0..35) {
            return "Ingresa una edad válida para la mascota (0 a 35 años)."
        }
        return null
    }

    fun validarRegistro(
        nombreDueno: String,
        correo: String,
        telefono: String,
        contrasenia: String,
        nombreMascota: String,
        edadTexto: String
    ): String? {
        if (nombreDueno.isBlank() || correo.isBlank() || telefono.isBlank() ||
            nombreMascota.isBlank() || edadTexto.isBlank()
        ) {
            return "Completa todos los campos obligatorios."
        }
        if (!esCorreoValido(correo)) {
            return "El correo no tiene un formato válido."
        }
        if (!esTelefonoValido(telefono)) {
            return "El teléfono debe tener entre 8 y 12 dígitos."
        }
        validarContrasenia(contrasenia)?.let { return it }
        return validarMascota(nombreMascota = nombreMascota, edadTexto = edadTexto)
    }

    fun validarDireccionDespacho(direccion: String): String? {
        val limpia = direccion.trim()
        if (limpia.isEmpty()) return "Ingresa la dirección de atención o despacho."
        if (limpia.length < 5) return "La dirección debe tener al menos 5 caracteres."
        return null
    }

    fun validarCantidadPedido(cantidadTexto: String): String? {
        val limpia = cantidadTexto.trim()
        if (limpia.isEmpty()) return "Ingresa la cantidad (entre 1 y 10)."
        val numero = limpia.toIntOrNull()
        if (numero == null || numero !in 1..10) {
            return "Ingresa un número entero entre 1 y 10."
        }
        return null
    }

    fun validarObservaciones(observaciones: String): String? {
        if (observaciones.length > 200) {
            return "Las observaciones no pueden superar los 200 caracteres."
        }
        return null
    }
}
