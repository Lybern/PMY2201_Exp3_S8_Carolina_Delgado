package com.example.appveterinaria.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.appveterinaria.model.CategoriaProducto
import com.example.appveterinaria.model.Producto
import com.example.appveterinaria.repository.ProductoRepository

/**
 * ViewModel encargado de consultar, buscar y filtrar el catálogo de Productos y Servicios.
 * Depende únicamente de la interfaz ProductoRepository (SRP y DIP).
 */
class ConsultaViewModel(
    private val productoRepository: ProductoRepository
) : ViewModel() {

    var textoBusqueda by mutableStateOf("")
        private set

    var categoriaActiva by mutableStateOf<CategoriaProducto?>(null)
        private set

    var productos by mutableStateOf<List<Producto>>(productoRepository.obtenerTodos())
        private set

    fun onBusquedaChange(nuevoTexto: String) {
        textoBusqueda = nuevoTexto
        productos = productoRepository.buscar(
            texto = textoBusqueda,
            categoria = categoriaActiva
        )
    }

    fun onCategoriaChange(nuevaCategoria: CategoriaProducto?) {
        categoriaActiva = nuevaCategoria
        productos = productoRepository.buscar(
            texto = textoBusqueda,
            categoria = categoriaActiva
        )
    }

    fun limpiarFiltros() {
        textoBusqueda = ""
        categoriaActiva = null
        productos = productoRepository.obtenerTodos()
    }
}
