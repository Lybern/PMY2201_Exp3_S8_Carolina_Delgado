package com.example.appveterinaria.viewmodel

import com.example.appveterinaria.model.CategoriaProducto
import com.example.appveterinaria.model.Producto
import com.example.appveterinaria.repository.ProductoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Repositorio falso en memoria para probar ConsultaViewModel y NuevoPedidoViewModel (DIP).
 */
internal class ProductoRepositoryFalso : ProductoRepository {
    private val _productos = MutableStateFlow(
        listOf(
            Producto(1, "Consulta General", CategoriaProducto.CONSULTA, 25000.0),
            Producto(2, "Vacuna Triple Felina", CategoriaProducto.VACUNA, 18500.0),
            Producto(3, "Alimento Renal 3kg", CategoriaProducto.FARMACIA, 29900.0)
        )
    )
    override val productos: StateFlow<List<Producto>> = _productos.asStateFlow()

    override fun obtenerTodos(): List<Producto> = _productos.value

    override fun buscarPorId(productoId: Int): Producto? =
        _productos.value.find { it.id == productoId }

    override fun buscar(texto: String, categoria: CategoriaProducto?): List<Producto> {
        val consulta = texto.trim()
        return _productos.value.filter { p ->
            val okCat = categoria == null || p.categoria == categoria
            val okTexto = consulta.isEmpty() ||
                p.nombre.contains(consulta, ignoreCase = true) ||
                p.categoria.titulo.contains(consulta, ignoreCase = true)
            okCat && okTexto
        }
    }
}

class ConsultaViewModelTest {

    @Test
    fun estadoInicial_cargaTodosLosProductosDelRepositorio() {
        val vm = ConsultaViewModel(ProductoRepositoryFalso())

        assertEquals("", vm.textoBusqueda)
        assertNull(vm.categoriaActiva)
        assertEquals(3, vm.productos.size)
    }

    @Test
    fun buscarPorTexto_filtraListaCorrectamente() {
        val vm = ConsultaViewModel(ProductoRepositoryFalso())

        vm.onBusquedaChange("vacuna")

        assertEquals("vacuna", vm.textoBusqueda)
        assertEquals(1, vm.productos.size)
        assertEquals("Vacuna Triple Felina", vm.productos.first().nombre)
    }

    @Test
    fun buscarSinResultados_vaciaLaLista() {
        val vm = ConsultaViewModel(ProductoRepositoryFalso())

        vm.onBusquedaChange("xyz-no-existe")

        assertTrue(vm.productos.isEmpty())
    }

    @Test
    fun filtrarPorCategoriaYLimpiarFiltros_restauraCatalogoCompleto() {
        val vm = ConsultaViewModel(ProductoRepositoryFalso())

        vm.onCategoriaChange(CategoriaProducto.FARMACIA)
        assertEquals(1, vm.productos.size)
        assertEquals(CategoriaProducto.FARMACIA, vm.productos.first().categoria)

        vm.limpiarFiltros()
        assertEquals("", vm.textoBusqueda)
        assertNull(vm.categoriaActiva)
        assertEquals(3, vm.productos.size)
    }
}
