package com.example.appveterinaria.provider

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.appveterinaria.model.Pedido
import com.example.appveterinaria.util.clp

/**
 * Base de datos SQLite local que respalda a PedidosContentProvider para persistir
 * y compartir la lista de pedidos con aplicaciones externas autorizadas.
 */
class PedidosDatabaseHelper(context: Context) : SQLiteOpenHelper(
    context,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {

    override fun onCreate(db: SQLiteDatabase) {
        val crearTabla = """
            CREATE TABLE ${PedidosContract.PedidoEntry.TABLE_NAME} (
                ${PedidosContract.PedidoEntry.COLUMN_ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${PedidosContract.PedidoEntry.COLUMN_PEDIDO_ID} TEXT NOT NULL UNIQUE,
                ${PedidosContract.PedidoEntry.COLUMN_CODIGO} TEXT NOT NULL,
                ${PedidosContract.PedidoEntry.COLUMN_CLIENTE_NOMBRE} TEXT NOT NULL,
                ${PedidosContract.PedidoEntry.COLUMN_CLIENTE_CORREO} TEXT NOT NULL,
                ${PedidosContract.PedidoEntry.COLUMN_MASCOTA_NOMBRE} TEXT NOT NULL,
                ${PedidosContract.PedidoEntry.COLUMN_PRODUCTOS} TEXT NOT NULL,
                ${PedidosContract.PedidoEntry.COLUMN_ESTADO} TEXT NOT NULL,
                ${PedidosContract.PedidoEntry.COLUMN_DIRECCION} TEXT NOT NULL,
                ${PedidosContract.PedidoEntry.COLUMN_TOTAL} REAL NOT NULL
            )
        """.trimIndent()
        db.execSQL(crearTabla)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS ${PedidosContract.PedidoEntry.TABLE_NAME}")
        onCreate(db)
    }

    /**
     * Sincroniza atómicamente los pedidos actuales del dominio hacia SQLite
     * para que cualquier consulta al ContentProvider devuelva siempre datos vigentes.
     */
    fun sincronizarDesdeLista(pedidos: List<Pedido>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete(PedidosContract.PedidoEntry.TABLE_NAME, null, null)
            pedidos.forEach { pedido ->
                db.insert(PedidosContract.PedidoEntry.TABLE_NAME, null, aContentValues(pedido))
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    companion object {
        const val DATABASE_NAME = "veterinaria_pedidos.db"
        const val DATABASE_VERSION = 1

        fun aContentValues(pedido: Pedido): ContentValues = ContentValues().apply {
            put(PedidosContract.PedidoEntry.COLUMN_PEDIDO_ID, pedido.id)
            put(PedidosContract.PedidoEntry.COLUMN_CODIGO, pedido.codigoCorto)
            put(PedidosContract.PedidoEntry.COLUMN_CLIENTE_NOMBRE, pedido.cliente.nombre)
            put(PedidosContract.PedidoEntry.COLUMN_CLIENTE_CORREO, pedido.cliente.correo)
            put(PedidosContract.PedidoEntry.COLUMN_MASCOTA_NOMBRE, pedido.mascota?.nombre ?: "Sin mascota")
            put(
                PedidosContract.PedidoEntry.COLUMN_PRODUCTOS,
                pedido.productos.joinToString("; ") { it.nombre }
            )
            put(PedidosContract.PedidoEntry.COLUMN_ESTADO, pedido.estado.etiqueta)
            put(PedidosContract.PedidoEntry.COLUMN_DIRECCION, pedido.direccionDespacho)
            put(PedidosContract.PedidoEntry.COLUMN_TOTAL, pedido.total)
        }

        /**
         * Consulta el ContentProvider real usando ContentResolver y genera un reporte exportable.
         */
        fun exportarDesdeContentProvider(context: Context): Pair<Int, String> {
            val proyeccion = arrayOf(
                PedidosContract.PedidoEntry.COLUMN_CODIGO,
                PedidosContract.PedidoEntry.COLUMN_CLIENTE_NOMBRE,
                PedidosContract.PedidoEntry.COLUMN_MASCOTA_NOMBRE,
                PedidosContract.PedidoEntry.COLUMN_ESTADO,
                PedidosContract.PedidoEntry.COLUMN_TOTAL,
                PedidosContract.PedidoEntry.COLUMN_PRODUCTOS
            )

            val lineas = mutableListOf<String>()
            val cursor = context.contentResolver.query(
                PedidosContract.CONTENT_URI,
                proyeccion,
                null,
                null,
                "${PedidosContract.PedidoEntry.COLUMN_ID} DESC"
            )

            cursor?.use { c ->
                val idxCodigo = c.getColumnIndexOrThrow(PedidosContract.PedidoEntry.COLUMN_CODIGO)
                val idxCliente = c.getColumnIndexOrThrow(PedidosContract.PedidoEntry.COLUMN_CLIENTE_NOMBRE)
                val idxMascota = c.getColumnIndexOrThrow(PedidosContract.PedidoEntry.COLUMN_MASCOTA_NOMBRE)
                val idxEstado = c.getColumnIndexOrThrow(PedidosContract.PedidoEntry.COLUMN_ESTADO)
                val idxTotal = c.getColumnIndexOrThrow(PedidosContract.PedidoEntry.COLUMN_TOTAL)
                val idxProd = c.getColumnIndexOrThrow(PedidosContract.PedidoEntry.COLUMN_PRODUCTOS)

                while (c.moveToNext()) {
                    val codigo = c.getString(idxCodigo)
                    val cliente = c.getString(idxCliente)
                    val mascota = c.getString(idxMascota)
                    val estado = c.getString(idxEstado)
                    val total = c.getDouble(idxTotal)
                    val productos = c.getString(idxProd)
                    lineas += "#$codigo | $cliente ($mascota) | $estado | ${total.clp()} | $productos"
                }
            }

            val texto = if (lineas.isEmpty()) {
                "No existen pedidos registrados en ${PedidosContract.CONTENT_URI}."
            } else {
                buildString {
                    appendLine("Exportación ContentProvider (${PedidosContract.CONTENT_URI})")
                    appendLine("Total registros: ${lineas.size}")
                    appendLine("---")
                    lineas.forEach { appendLine(it) }
                }
            }
            return Pair(lineas.size, texto)
        }
    }
}
