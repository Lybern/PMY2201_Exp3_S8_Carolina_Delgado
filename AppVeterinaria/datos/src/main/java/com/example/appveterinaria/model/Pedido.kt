package com.example.appveterinaria.model

import java.util.UUID

enum class EstadoPedido(val etiqueta: String, val etapa: Int) {
    REGISTRADO("Registrado", 1),
    EN_PREPARACION("En preparación", 2),
    COMPLETADO("Completado", 3);

    fun siguiente(): EstadoPedido = when (this) {
        REGISTRADO -> EN_PREPARACION
        EN_PREPARACION -> COMPLETADO
        COMPLETADO -> COMPLETADO
    }

    companion object {
        const val TOTAL_ETAPAS = 3
    }
}

/**
 * Entidad de dominio que representa un pedido de productos/servicios veterinarios.
 * Encapsula las reglas de negocio de cálculo (subtotal, IVA 19%, total y progreso).
 */
data class Pedido(
    val id: String = UUID.randomUUID().toString(),
    val cliente: Cliente,
    val mascota: Mascota? = null,
    val productos: List<Producto>,
    val estado: EstadoPedido = EstadoPedido.REGISTRADO
) {
    val subtotal: Double
        get() = productos.sumOf { it.precio }

    val iva: Double
        get() = subtotal * TASA_IVA

    val total: Double
        get() = subtotal + iva

    val progreso: Float
        get() = estado.etapa / EstadoPedido.TOTAL_ETAPAS.toFloat()

    companion object {
        const val TASA_IVA = 0.19

        /**
         * Regla de negocio reutilizable para calcular el total con IVA de un carrito
         * antes de confirmar el pedido, evitando duplicar la tasa en los ViewModels.
         */
        fun calcularTotalConIva(carrito: Map<Producto, Int>): Double {
            val subtotal = carrito.entries.sumOf { (producto, cantidad) ->
                producto.precio * cantidad
            }
            return subtotal * (1.0 + TASA_IVA)
        }
    }
}
