package com.example.appveterinaria.model

import java.util.UUID

/**
 * Entidad de dominio que representa a un cliente (dueño de mascota) de la clínica.
 * Pertenece a la capa Model: Kotlin puro, sin dependencias de Android ni Compose.
 */
data class Cliente(
    val id: String = UUID.randomUUID().toString(),
    val nombre: String,
    val telefono: String,
    val correo: String,
    val direccion: String,
    val contraseniaHash: String = ""
)
