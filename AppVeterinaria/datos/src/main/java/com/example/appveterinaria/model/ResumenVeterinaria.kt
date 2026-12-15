package com.example.appveterinaria.model

/**
 * Modelo de datos que consolida las métricas resumidas del sistema para la pantalla principal.
 */
data class ResumenVeterinaria(
    val totalClientes: Int,
    val totalMascotas: Int,
    val totalPedidos: Int,
    val totalConsultas: Int,
    val ultimoCliente: String,
    val montoTotalPedidos: Double
)
