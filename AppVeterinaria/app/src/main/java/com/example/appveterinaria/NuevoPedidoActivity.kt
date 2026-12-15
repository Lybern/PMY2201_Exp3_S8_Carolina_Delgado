package com.example.appveterinaria

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.appveterinaria.intent.IntentExtras
import com.example.appveterinaria.view.NuevoPedidoScreen
import com.example.appveterinaria.view.theme.AppVeterinariaTheme
import com.example.appveterinaria.viewmodel.NuevoPedidoViewModel

/**
 * Segunda Activity independiente dedicada al formulario de creación de pedidos.
 * - Recibe datos desde MainActivity mediante Intent explícito (`EXTRA_CLIENTE_ID`, `EXTRA_PRODUCTO_ID`).
 * - Declara un Intent Filter para `ACTION_SEND` (`text/plain`) para recibir texto compartido desde otras apps.
 */
class NuevoPedidoActivity : ComponentActivity() {

    private lateinit var viewModel: NuevoPedidoViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "NuevoPedidoActivity -> onCreate")
        enableEdgeToEdge()

        val app = application as VeterinariaApplication
        viewModel = ViewModelProvider(this, app.viewModelFactory)[NuevoPedidoViewModel::class.java]

        if (savedInstanceState == null) {
            procesarIntentEntrada(intent)
        }

        setContent {
            AppVeterinariaTheme {
                NuevoPedidoScreen(
                    vm = viewModel,
                    onVolver = { finish() },
                    onAbrirSeguimiento = { codigoPedido ->
                        val intentSeguimiento = Intent(this, SeguimientoPedidosActivity::class.java).apply {
                            putExtra(IntentExtras.EXTRA_PEDIDO_ID, codigoPedido)
                        }
                        startActivity(intentSeguimiento)
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        procesarIntentEntrada(intent)
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "NuevoPedidoActivity -> onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "NuevoPedidoActivity -> onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "NuevoPedidoActivity -> onPause")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "NuevoPedidoActivity -> onDestroy")
    }

    private fun procesarIntentEntrada(intentEntrada: Intent?) {
        if (intentEntrada == null) return

        val clienteId = intentEntrada.getStringExtra(IntentExtras.EXTRA_CLIENTE_ID)
        val productoId = intentEntrada.getIntExtra(IntentExtras.EXTRA_PRODUCTO_ID, -1)
        val textoCompartido = if (
            intentEntrada.action == Intent.ACTION_SEND &&
            intentEntrada.type == "text/plain"
        ) {
            intentEntrada.getStringExtra(Intent.EXTRA_TEXT)
        } else {
            null
        }

        viewModel.precargarDesdeIntent(
            clienteId = clienteId,
            productoId = productoId,
            textoCompartido = textoCompartido
        )
    }

    companion object {
        private const val TAG = "CicloVida"
    }
}
