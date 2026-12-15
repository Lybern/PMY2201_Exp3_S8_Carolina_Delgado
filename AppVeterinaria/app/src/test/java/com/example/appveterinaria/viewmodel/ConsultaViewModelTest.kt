package com.example.appveterinaria.viewmodel

import com.example.appveterinaria.model.CategoriaProducto
import com.example.appveterinaria.model.Producto
import com.example.appveterinaria.repository.ProductoRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Repositorio falso en memoria para probar ConsultaViewModel sin emulador ni datos reales
 * (aplicación directa de DIP - D de SOLID y Lámina 28).
 */
private class ProductoRepositoryFalso : ProductoRepository {
    private val datos = listOf(
        Producto(1, "Consulta General", CategoriaProducto.CONSULTA, 25000.0),
        Producto(2, "Vacuna Triple Felina", CategoriaProducto.VACUNA, 18500.0),
        Producto(3, "Alimento Renal 3kg", CategoriaProducto.FARMACIA, 29900.0)
    )

    override fun obtenerTodos(): List<Producto> = datos

    override fun buscar(texto: String, categoria: CategoriaProducto?): List<Producto> {
        val consulta = texto.trim()
        return datos.filter { p ->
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
