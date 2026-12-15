package com.example.appveterinaria.model

import java.util.UUID

/**
 * Entidad de dominio que representa una consulta veterinaria asociada a una mascota.
 */
data class Consulta(
    val id: String = UUID.randomUUID().toString(),
    val mascota: Mascota,
    val motivo: String,
    val veterinario: String,
    val costo: Double,
    val estado: String = "En atención"
)
