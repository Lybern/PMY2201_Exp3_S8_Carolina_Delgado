package com.example.appveterinaria.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.appveterinaria.repository.ClienteRepository
import com.example.appveterinaria.repository.ClienteRepositoryLocal
import com.example.appveterinaria.repository.PedidoRepository
import com.example.appveterinaria.repository.PedidoRepositoryLocal
import com.example.appveterinaria.repository.ProductoRepository
import com.example.appveterinaria.repository.ProductoRepositoryLocal
import com.example.appveterinaria.viewmodel.ClientesViewModel
import com.example.appveterinaria.viewmodel.ConsultaViewModel
import com.example.appveterinaria.viewmodel.MainViewModel
import com.example.appveterinaria.viewmodel.NuevoPedidoViewModel
import com.example.appveterinaria.viewmodel.PedidosViewModel

/**
 * Contenedor de dependencias de la aplicación (DIP).
 * Centraliza el cableado de las implementaciones concretas de repositorio para que
 * ninguna vista (Screen o Activity) conozca los singletons `...RepositoryLocal`.
 */
interface AppContainer {
    val clienteRepository: ClienteRepository
    val productoRepository: ProductoRepository
    val pedidoRepository: PedidoRepository
}

/**
 * Implementación por defecto del contenedor usando repositorios locales reactivos.
 */
class AppContainerLocal(
    override val clienteRepository: ClienteRepository = ClienteRepositoryLocal,
    override val productoRepository: ProductoRepository = ProductoRepositoryLocal,
    override val pedidoRepository: PedidoRepository = PedidoRepositoryLocal
) : AppContainer

/**
 * Factory única para instanciar todos los ViewModels inyectando únicamente interfaces.
 */
class VeterinariaViewModelFactory(
    private val container: AppContainer
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(MainViewModel::class.java) -> MainViewModel(
            clienteRepository = container.clienteRepository,
            pedidoRepository = container.pedidoRepository
        ) as T

        modelClass.isAssignableFrom(ClientesViewModel::class.java) -> ClientesViewModel(
            clienteRepository = container.clienteRepository
        ) as T

        modelClass.isAssignableFrom(ConsultaViewModel::class.java) -> ConsultaViewModel(
            productoRepository = container.productoRepository
        ) as T

        modelClass.isAssignableFrom(NuevoPedidoViewModel::class.java) -> NuevoPedidoViewModel(
            clienteRepository = container.clienteRepository,
            pedidoRepository = container.pedidoRepository,
            productoRepository = container.productoRepository
        ) as T

        modelClass.isAssignableFrom(PedidosViewModel::class.java) -> PedidosViewModel(
            pedidoRepository = container.pedidoRepository
        ) as T

        else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}
