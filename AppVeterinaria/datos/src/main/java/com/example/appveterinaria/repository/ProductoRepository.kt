package com.example.appveterinaria.repository

import com.example.appveterinaria.model.CategoriaProducto
import com.example.appveterinaria.model.Producto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Contrato de acceso al catálogo de productos y servicios veterinarios (DIP / ISP).
 * El ViewModel depende de esta interfaz y no de una implementación concreta.
 */
interface ProductoRepository {
    val productos: StateFlow<List<Producto>>

    fun obtenerTodos(): List<Producto>
    fun buscarPorId(productoId: Int): Producto?
    fun buscar(texto: String = "", categoria: CategoriaProducto? = null): List<Producto>
}

/**
 * Implementación local en memoria del catálogo de productos y servicios con StateFlow reactivo.
 */
object ProductoRepositoryLocal : ProductoRepository {

    private val _productos = MutableStateFlow(
        listOf(
            Producto(1, "Consulta Clínica General", CategoriaProducto.CONSULTA, 25000.0),
            Producto(2, "Vacuna Séxtuple / Triple Felina", CategoriaProducto.VACUNA, 18500.0),
            Producto(3, "Pack Control Sano & Desparasitación", CategoriaProducto.CONSULTA, 34990.0),
            Producto(4, "Ecografía Abdominal", CategoriaProducto.EXAMEN, 42000.0),
            Producto(5, "Alimento Terapéutico 3kg", CategoriaProducto.FARMACIA, 29900.0),
            Producto(6, "Profilaxis Dental Ultrasónica", CategoriaProducto.CONSULTA, 48000.0)
        )
    )
    override val productos: StateFlow<List<Producto>> = _productos.asStateFlow()

    override fun obtenerTodos(): List<Producto> = _productos.value

    override fun buscarPorId(productoId: Int): Producto? =
        _productos.value.find { it.id == productoId }

    override fun buscar(texto: String, categoria: CategoriaProducto?): List<Producto> {
        val consulta = texto.trim()
        return _productos.value.filter { producto ->
            val coincideCategoria = categoria == null || producto.categoria == categoria
            val coincideTexto = consulta.isEmpty() ||
                producto.nombre.contains(consulta, ignoreCase = true) ||
                producto.categoria.titulo.contains(consulta, ignoreCase = true)
            coincideCategoria && coincideTexto
        }
    }
}
