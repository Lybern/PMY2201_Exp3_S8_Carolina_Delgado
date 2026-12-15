package com.example.appveterinaria.intent

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

/**
 * Constantes compartidas de Intents explícitos, implícitos, acciones de Service y Broadcast.
 * Centralizar las claves evita errores por extras nulos entre Activities y componentes.
 */
object IntentExtras {
    const val EXTRA_CLIENTE_ID = "com.example.appveterinaria.EXTRA_CLIENTE_ID"
    const val EXTRA_PRODUCTO_ID = "com.example.appveterinaria.EXTRA_PRODUCTO_ID"
    const val EXTRA_FILTRO_INICIAL = "com.example.appveterinaria.EXTRA_FILTRO_INICIAL"
    const val EXTRA_PEDIDO_ID = "com.example.appveterinaria.EXTRA_PEDIDO_ID"

    const val EXTRA_PEDIDO_CODIGO = "com.example.appveterinaria.EXTRA_PEDIDO_CODIGO"
    const val EXTRA_PEDIDO_CLIENTE = "com.example.appveterinaria.EXTRA_PEDIDO_CLIENTE"
    const val EXTRA_PEDIDO_ESTADO = "com.example.appveterinaria.EXTRA_PEDIDO_ESTADO"
    const val EXTRA_PEDIDO_TOTAL = "com.example.appveterinaria.EXTRA_PEDIDO_TOTAL"
    const val EXTRA_ORIGEN_SYNC = "com.example.appveterinaria.EXTRA_ORIGEN_SYNC"

    const val ACCION_NOTIFICAR_PEDIDO = "com.example.appveterinaria.action.NOTIFICAR_PEDIDO"
    const val ACCION_SINCRONIZAR_PEDIDOS = "com.example.appveterinaria.action.SINCRONIZAR_PEDIDOS"
    const val ACCION_BROADCAST_PEDIDO_ACTUALIZADO = "com.example.appveterinaria.ACTION_PEDIDO_ACTUALIZADO"

    const val DEEP_LINK_SCHEME = "appveterinaria"
    const val DEEP_LINK_HOST_PEDIDO = "pedido"

    fun construirUriPedido(codigoPedido: String): Uri =
        Uri.parse("$DEEP_LINK_SCHEME://$DEEP_LINK_HOST_PEDIDO/$codigoPedido")

    /**
     * Intent implícito ACTION_SEND con createChooser para compartir información con otras apps
     * (correo electrónico, WhatsApp, mensajería, etc.).
     */
    fun compartirTexto(context: Context, tituloChooser: String, asunto: String, texto: String) {
        val enviar = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, asunto)
            putExtra(Intent.EXTRA_TEXT, texto)
        }
        try {
            val chooser = Intent.createChooser(enviar, tituloChooser).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                context,
                "No se encontró una aplicación disponible para compartir.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    /**
     * Intent implícito ACTION_DIAL para abrir el marcador telefónico con el número del cliente.
     */
    fun llamarCliente(context: Context, telefono: String) {
        val limpio = telefono.trim()
        if (limpio.isBlank()) return
        val marcar = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$limpio")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(marcar)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                context,
                "No hay una aplicación telefónica disponible.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    /**
     * Dispara el Intent Filter ACTION_VIEW (appveterinaria://pedido/{codigo}) para demostrar
     * la apertura de la aplicación desde un enlace externo de confirmación de pedido.
     */
    fun abrirEnlaceConfirmacionPedido(context: Context, codigoPedido: String) {
        val intent = Intent(Intent.ACTION_VIEW, construirUriPedido(codigoPedido)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                context,
                "No se pudo resolver el enlace appveterinaria://pedido/$codigoPedido",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
