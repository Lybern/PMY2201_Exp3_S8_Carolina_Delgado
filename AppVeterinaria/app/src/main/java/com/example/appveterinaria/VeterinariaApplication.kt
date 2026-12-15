package com.example.appveterinaria

import android.app.Application
import androidx.lifecycle.ViewModelProvider
import com.example.appveterinaria.di.AppContainer
import com.example.appveterinaria.di.AppContainerLocal
import com.example.appveterinaria.di.VeterinariaViewModelFactory
import com.example.appveterinaria.provider.PedidosContract
import com.example.appveterinaria.provider.PedidosDatabaseHelper
import com.example.appveterinaria.receiver.MonitorSistema
import com.example.appveterinaria.repository.PedidoRepositoryLocal
import com.example.appveterinaria.service.PedidoNotificacionService

/**
 * Clase Application que inicializa:
 * - El contenedor de dependencias y la Factory de ViewModels (DIP).
 * - El canal de notificaciones del Service en segundo plano.
 * - La sincronización automática entre PedidoRepositoryLocal y PedidosContentProvider (SQLite).
 * - El estado inicial de conectividad para el BroadcastReceiver.
 */
class VeterinariaApplication : Application() {

    lateinit var container: AppContainer
        private set

    lateinit var viewModelFactory: ViewModelProvider.Factory
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainerLocal()
        viewModelFactory = VeterinariaViewModelFactory(container)

        PedidoNotificacionService.asegurarCanalNotificaciones(this)
        MonitorSistema.actualizarEstadoInicial(this)

        val dbHelper = PedidosDatabaseHelper(this)
        dbHelper.sincronizarDesdeLista(PedidoRepositoryLocal.obtenerTodos())
        PedidoRepositoryLocal.onPedidosActualizados = { pedidos ->
            dbHelper.sincronizarDesdeLista(pedidos)
            contentResolver.notifyChange(PedidosContract.CONTENT_URI, null)
        }
    }
}
