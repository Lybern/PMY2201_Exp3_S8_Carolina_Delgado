package com.example.appveterinaria.model

import java.util.UUID

/**
 * Entidad de dominio que representa a una mascota asociada a un Cliente.
 */
data class Mascota(
    val id: String = UUID.randomUUID().toString(),
    val nombre: String,
    val especie: String,
    val raza: String,
    val edad: Int,
    val dueno: Cliente
)
