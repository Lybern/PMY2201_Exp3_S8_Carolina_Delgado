package com.example.appveterinaria.model

enum class CategoriaProducto(val titulo: String) {
    CONSULTA("Consulta"),
    VACUNA("Vacuna"),
    FARMACIA("Farmacia"),
    EXAMEN("Examen")
}

/**
 * Entidad de dominio que representa un producto o servicio veterinario del catálogo.
 */
data class Producto(
    val id: Int,
    val nombre: String,
    val categoria: CategoriaProducto,
    val precio: Double
)
