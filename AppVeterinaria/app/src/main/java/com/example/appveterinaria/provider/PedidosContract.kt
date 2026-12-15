package com.example.appveterinaria.provider

import android.net.Uri
import android.provider.BaseColumns

/**
 * Contrato público del Content Provider de pedidos veterinarios.
 * Define autoridad, URI de contenido, tipos MIME y esquema de columnas para compartir datos
 * con otras aplicaciones de manera segura y estandarizada.
 */
object PedidosContract {
    const val AUTHORITY = "com.example.appveterinaria.provider"
    const val PATH_PEDIDOS = "pedidos"
    const val CONTENT_URI_STRING = "content://$AUTHORITY/$PATH_PEDIDOS"

    val CONTENT_URI: Uri by lazy { Uri.parse(CONTENT_URI_STRING) }

    const val CONTENT_TYPE = "vnd.android.cursor.dir/vnd.$AUTHORITY.$PATH_PEDIDOS"
    const val CONTENT_ITEM_TYPE = "vnd.android.cursor.item/vnd.$AUTHORITY.$PATH_PEDIDOS"

    const val PERMISO_LECTURA = "com.example.appveterinaria.permission.READ_PEDIDOS"
    const val PERMISO_ESCRITURA = "com.example.appveterinaria.permission.WRITE_PEDIDOS"

    object PedidoEntry : BaseColumns {
        const val TABLE_NAME = "pedidos"
        const val COLUMN_ID = BaseColumns._ID
        const val COLUMN_PEDIDO_ID = "pedido_id"
        const val COLUMN_CODIGO = "codigo"
        const val COLUMN_CLIENTE_NOMBRE = "cliente_nombre"
        const val COLUMN_CLIENTE_CORREO = "cliente_correo"
        const val COLUMN_MASCOTA_NOMBRE = "mascota_nombre"
        const val COLUMN_PRODUCTOS = "productos"
        const val COLUMN_ESTADO = "estado"
        const val COLUMN_DIRECCION = "direccion"
        const val COLUMN_TOTAL = "total"
    }
}
