package com.example.appveterinaria

import android.app.Application
import androidx.lifecycle.ViewModelProvider
import com.example.appveterinaria.di.AppContainer
import com.example.appveterinaria.di.AppContainerLocal
import com.example.appveterinaria.di.VeterinariaViewModelFactory

/**
 * Clase Application que inicializa el contenedor de dependencias y la Factory de ViewModels.
 * Evita que las pantallas o Activities instancien directamente implementaciones concretas del modelo.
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
    }
}
