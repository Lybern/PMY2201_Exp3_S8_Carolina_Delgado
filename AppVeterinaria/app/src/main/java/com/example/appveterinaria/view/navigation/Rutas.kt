package com.example.appveterinaria.view.navigation

/**
 * Constantes de navegación para evitar errores de tipeo en las rutas del NavHost.
 */
object Rutas {
    const val INICIO = "inicio"
    const val CLIENTES = "clientes"
    const val PRODUCTOS = "productos"
    const val PEDIDOS = "pedidos"

    fun tituloParaRuta(ruta: String?): String = when (ruta) {
        CLIENTES -> "Gestión de Clientes y Mascotas"
        PRODUCTOS -> "Productos y Servicios"
        PEDIDOS -> "Pedidos y Seguimiento"
        else -> "Resumen y Panel Principal"
    }
}
