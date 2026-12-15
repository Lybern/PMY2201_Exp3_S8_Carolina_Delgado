package com.example.appveterinaria

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.appveterinaria.intent.IntentExtras
import com.example.appveterinaria.receiver.MonitorSistema
import com.example.appveterinaria.receiver.SistemaEventosReceiver
import com.example.appveterinaria.view.VeterinariaMainScreen
import com.example.appveterinaria.view.theme.AppVeterinariaTheme

/**
 * Activity principal (LAUNCHER) de AppVeterinaria.
 * - Obtiene la ViewModelProvider.Factory desde VeterinariaApplication (DIP).
 * - Registra dinámicamente SistemaEventosReceiver para eventos del sistema (Wi-Fi, modo avión, batería).
 * - Navega con Intents explícitos hacia NuevoPedidoActivity y SeguimientoPedidosActivity.
 */
class MainActivity : ComponentActivity() {

    private val sistemaReceiver = SistemaEventosReceiver()
    private var receiverRegistrado = false

    private val permisoNotificacionesLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        Log.d(TAG, "Permiso POST_NOTIFICATIONS concedido=$concedido")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "MainActivity -> onCreate")
        solicitarPermisoNotificacionesSiCorresponde()
        enableEdgeToEdge()

        val app = application as VeterinariaApplication
        setContent {
            AppVeterinariaTheme {
                VeterinariaMainScreen(
                    viewModelFactory = app.viewModelFactory,
                    onAbrirNuevoPedidoActivity = { clienteId, productoId ->
                        abrirNuevoPedidoActivity(clienteId, productoId)
                    },
                    onAbrirSeguimientoActivity = {
                        abrirSeguimientoPedidosActivity()
                    }
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "MainActivity -> onStart")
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

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "MainActivity -> onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "MainActivity -> onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "MainActivity -> onStop")
        if (receiverRegistrado) {
            unregisterReceiver(sistemaReceiver)
            receiverRegistrado = false
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "MainActivity -> onDestroy")
    }

    private fun abrirNuevoPedidoActivity(clienteId: String?, productoId: Int) {
        val intent = Intent(this, NuevoPedidoActivity::class.java).apply {
            if (!clienteId.isNullOrBlank()) {
                putExtra(IntentExtras.EXTRA_CLIENTE_ID, clienteId)
            }
            if (productoId > 0) {
                putExtra(IntentExtras.EXTRA_PRODUCTO_ID, productoId)
            }
        }
        startActivity(intent)
    }

    private fun abrirSeguimientoPedidosActivity() {
        val intent = Intent(this, SeguimientoPedidosActivity::class.java).apply {
            putExtra(IntentExtras.EXTRA_FILTRO_INICIAL, "TODOS")
        }
        startActivity(intent)
    }

    private fun solicitarPermisoNotificacionesSiCorresponde() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val estado = ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            if (estado != PackageManager.PERMISSION_GRANTED) {
                permisoNotificacionesLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    companion object {
        private const val TAG = "CicloVida"
    }
}
