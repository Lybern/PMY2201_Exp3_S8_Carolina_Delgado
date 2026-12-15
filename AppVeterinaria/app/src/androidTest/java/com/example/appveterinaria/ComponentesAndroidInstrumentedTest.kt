package com.example.appveterinaria

import android.content.ContentValues
import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.appveterinaria.intent.IntentExtras
import com.example.appveterinaria.provider.PedidosContract
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas instrumentadas de integración en Android / Emulador:
 * verifican ContentProvider (query/insert/update/delete/getType) e Intent Filters declarados.
 */
@RunWith(AndroidJUnit4::class)
class ComponentesAndroidInstrumentedTest {

    @Test
    fun contentProvider_soportaCrudCompletoYTipoMime() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val resolver = context.contentResolver

        assertEquals("com.example.appveterinaria", context.packageName)
        assertEquals(PedidosContract.CONTENT_TYPE, resolver.getType(PedidosContract.CONTENT_URI))

        // Insert
        val valores = ContentValues().apply {
            put(PedidosContract.PedidoEntry.COLUMN_PEDIDO_ID, "test-provider-001")
            put(PedidosContract.PedidoEntry.COLUMN_CODIGO, "TST001")
            put(PedidosContract.PedidoEntry.COLUMN_CLIENTE_NOMBRE, "Cliente Prueba")
            put(PedidosContract.PedidoEntry.COLUMN_CLIENTE_CORREO, "prueba@vet.cl")
            put(PedidosContract.PedidoEntry.COLUMN_MASCOTA_NOMBRE, "Max")
            put(PedidosContract.PedidoEntry.COLUMN_PRODUCTOS, "Vacuna Triple")
            put(PedidosContract.PedidoEntry.COLUMN_ESTADO, "Registrado")
            put(PedidosContract.PedidoEntry.COLUMN_DIRECCION, "Santiago 123")
            put(PedidosContract.PedidoEntry.COLUMN_TOTAL, 22015.0)
        }
        val insertUri = resolver.insert(PedidosContract.CONTENT_URI, valores)
        assertNotNull(insertUri)

        // Query
        val cursor = resolver.query(
            PedidosContract.CONTENT_URI,
            arrayOf(PedidosContract.PedidoEntry.COLUMN_CODIGO),
            "${PedidosContract.PedidoEntry.COLUMN_CODIGO} = ?",
            arrayOf("TST001"),
            null
        )
        assertNotNull(cursor)
        cursor!!.use { assertEquals(1, it.count) }

        // Update
        val actualizacion = ContentValues().apply {
            put(PedidosContract.PedidoEntry.COLUMN_ESTADO, "Completado")
        }
        val filasActualizadas = resolver.update(insertUri!!, actualizacion, null, null)
        assertEquals(1, filasActualizadas)

        // Delete (limpieza)
        val filasEliminadas = resolver.delete(insertUri, null, null)
        assertEquals(1, filasEliminadas)
    }

    @Test
    fun intentFilters_resuelvenActionSendYDeepLinkPedido() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val pm = context.packageManager

        val intentSend = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            setPackage(context.packageName)
        }
        val resolvedSend = pm.queryIntentActivities(intentSend, 0)
        assertTrue(resolvedSend.any { it.activityInfo.name.endsWith("NuevoPedidoActivity") })

        val intentDeepLink = Intent(Intent.ACTION_VIEW, IntentExtras.construirUriPedido("PED-10")).apply {
            setPackage(context.packageName)
        }
        val resolvedDeepLink = pm.queryIntentActivities(intentDeepLink, 0)
        assertTrue(resolvedDeepLink.any { it.activityInfo.name.endsWith("SeguimientoPedidosActivity") })
    }
}
