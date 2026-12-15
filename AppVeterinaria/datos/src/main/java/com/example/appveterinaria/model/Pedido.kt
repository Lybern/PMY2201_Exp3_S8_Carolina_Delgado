package com.example.appveterinaria.model

import com.example.appveterinaria.util.clp
import java.util.UUID

/**
 * Estados del ciclo de vida de un pedido veterinario.
 * Incluye transición secuencial y soporte explícito de cancelación.
 */
enum class EstadoPedido(val etiqueta: String, val etapa: Int) {
    REGISTRADO("Registrado", 1),
    EN_PREPARACION("En camino", 2),
    COMPLETADO("Completado", 3),
    CANCELADO("Cancelado", 0);

    fun siguiente(): EstadoPedido = when (this) {
        REGISTRADO -> EN_PREPARACION
        EN_PREPARACION -> COMPLETADO
        COMPLETADO -> COMPLETADO
        CANCELADO -> CANCELADO
    }

    val esActivo: Boolean
        get() = this == REGISTRADO || this == EN_PREPARACION

    val puedeAvanzar: Boolean
        get() = this == REGISTRADO || this == EN_PREPARACION

    val puedeCancelar: Boolean
        get() = this == REGISTRADO || this == EN_PREPARACION

    companion object {
        const val TOTAL_ETAPAS = 3
    }
}

/**
 * Entidad de dominio que representa un pedido de productos/servicios veterinarios.
 * Encapsula las reglas de negocio de cálculo (subtotal, IVA 19%, total, progreso y texto de resumen).
 */
data class Pedido(
    val id: String = UUID.randomUUID().toString(),
    val cliente: Cliente,
    val mascota: Mascota? = null,
    val productos: List<Producto>,
    val estado: EstadoPedido = EstadoPedido.REGISTRADO,
    val direccionDespacho: String = cliente.direccion,
    val observaciones: String = ""
) {
    val codigoCorto: String
        get() = id.take(6).uppercase()

    val subtotal: Double
        get() = productos.sumOf { it.precio }

    val iva: Double
        get() = subtotal * TASA_IVA

    val total: Double
        get() = subtotal + iva

    val progreso: Float
        get() = if (estado == EstadoPedido.CANCELADO) {
            0f
        } else {
            estado.etapa / EstadoPedido.TOTAL_ETAPAS.toFloat()
        }

    /**
     * Genera un comprobante legible para compartir mediante Intent implícito (ACTION_SEND).
     */
    fun resumenParaCompartir(): String = buildString {
        appendLine("Clínica Veterinaria · Pedido #$codigoCorto")
        appendLine("Cliente: ${cliente.nombre} (${cliente.telefono})")
        mascota?.let { appendLine("Mascota: ${it.nombre} (${it.especie})") }
        appendLine("Estado: ${estado.etiqueta}")
        if (direccionDespacho.isNotBlank()) {
            appendLine("Dirección: $direccionDespacho")
        }
        appendLine("Detalle:")
        productos.groupingBy { it.nombre }.eachCount().forEach { (nombre, cant) ->
            appendLine("- ${cant}x $nombre")
        }
        if (observaciones.isNotBlank()) {
            appendLine("Notas: $observaciones")
        }
        appendLine("Subtotal: ${subtotal.clp()} | IVA 19%: ${iva.clp()}")
        appendLine("Total a pagar: ${total.clp()}")
        append("Seguimiento: appveterinaria://pedido/$codigoCorto")
    }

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
