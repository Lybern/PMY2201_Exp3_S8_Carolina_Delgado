package com.example.appveterinaria

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.example.appveterinaria.intent.IntentExtras
import com.example.appveterinaria.receiver.MonitorSistema
import com.example.appveterinaria.receiver.SistemaEventosReceiver
import com.example.appveterinaria.view.SeguimientoPedidosScreen
import com.example.appveterinaria.view.theme.AppVeterinariaTheme
import com.example.appveterinaria.viewmodel.PedidosViewModel

/**
 * Tercera Activity independiente dedicada al listado dinámico (LazyColumn) y seguimiento de pedidos.
 * - Recibe Intents explícitos desde MainActivity y NuevoPedidoActivity.
 * - Declara un Intent Filter `ACTION_VIEW` para el enlace externo `appveterinaria://pedido/{codigo}`.
 * - Mantiene registrado SistemaEventosReceiver para responder en vivo a Wi-Fi y modo avión.
 */
class SeguimientoPedidosActivity : ComponentActivity() {

    private lateinit var viewModel: PedidosViewModel
    private val sistemaReceiver = SistemaEventosReceiver()
    private var receiverRegistrado = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "SeguimientoPedidosActivity -> onCreate")
        enableEdgeToEdge()

        val app = application as VeterinariaApplication
        viewModel = ViewModelProvider(this, app.viewModelFactory)[PedidosViewModel::class.java]

        if (savedInstanceState == null) {
            procesarIntentEntrada(intent)
        }

        setContent {
            AppVeterinariaTheme {
                SeguimientoPedidosScreen(
                    vm = viewModel,
                    onVolver = { finish() },
                    onAbrirNuevoPedido = {
                        startActivity(Intent(this, NuevoPedidoActivity::class.java))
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
        Log.d(TAG, "SeguimientoPedidosActivity -> onStart")
        MonitorSistema.actualizarEstadoInicial(this)
        if (!receiverRegistrado) {
            ContextCompat.registerReceiver(
                this,
                sistemaReceiver,
                SistemaEventosReceiver.crearIntentFilter(),
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
            receiverRegistrado = true
        }
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "SeguimientoPedidosActivity -> onStop")
        if (receiverRegistrado) {
            unregisterReceiver(sistemaReceiver)
            receiverRegistrado = false
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "SeguimientoPedidosActivity -> onDestroy")
    }

    private fun procesarIntentEntrada(intentEntrada: Intent?) {
        if (intentEntrada == null) return

        val filtroInicial = intentEntrada.getStringExtra(IntentExtras.EXTRA_FILTRO_INICIAL)
        if (!filtroInicial.isNullOrBlank()) {
            viewModel.onFiltroPedidosChange(filtroInicial)
        }

        val pedidoExtra = intentEntrada.getStringExtra(IntentExtras.EXTRA_PEDIDO_ID)
        if (!pedidoExtra.isNullOrBlank()) {
            viewModel.destacarPedidoDesdeDeepLink(pedidoExtra)
            return
        }

        // Resolución del Intent Filter externo: appveterinaria://pedido/{codigo}
        if (intentEntrada.action == Intent.ACTION_VIEW) {
            val uri = intentEntrada.data
            val codigo = uri?.lastPathSegment ?: uri?.getQueryParameter("codigo")
            if (!codigo.isNullOrBlank()) {
                viewModel.destacarPedidoDesdeDeepLink(codigo)
            } else {
                viewModel.mostrarAvisoExterno("Aplicación abierta desde enlace externo appveterinaria://pedido")
            }
        }
    }

    companion object {
        private const val TAG = "CicloVida"
    }
}
