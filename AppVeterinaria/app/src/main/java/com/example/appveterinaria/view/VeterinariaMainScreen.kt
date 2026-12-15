package com.example.appveterinaria.view

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.appveterinaria.view.components.BarraSuperiorConMenu
import com.example.appveterinaria.view.components.IndicadorProgresoCard
import com.example.appveterinaria.view.navigation.Rutas
import com.example.appveterinaria.view.theme.EmeraldBrand
import com.example.appveterinaria.view.theme.EmeraldMintBg
import com.example.appveterinaria.view.theme.EmeraldTextDark
import com.example.appveterinaria.view.theme.StoneMuted
import com.example.appveterinaria.view.theme.SurfaceWhite
import com.example.appveterinaria.viewmodel.ClientesViewModel
import com.example.appveterinaria.viewmodel.ConsultaViewModel
import com.example.appveterinaria.viewmodel.MainViewModel
import com.example.appveterinaria.viewmodel.NuevoPedidoViewModel
import com.example.appveterinaria.viewmodel.PedidosViewModel

private data class DestinoNavegacion(
    val ruta: String,
    val etiqueta: String,
    val icono: ImageVector
)

/**
 * Contenedor raíz de navegación de MainActivity.
 * Recibe `viewModelFactory` creada en VeterinariaApplication: la vista desconoce por completo
 * las implementaciones concretas de repositorio (DIP) y no requiere llamar a `refrescarDatos()`
 * porque todos los ViewModels reaccionan automáticamente a StateFlow.
 */
@Composable
fun VeterinariaMainScreen(
    viewModelFactory: ViewModelProvider.Factory,
    onAbrirNuevoPedidoActivity: (clienteId: String?, productoId: Int) -> Unit,
    onAbrirSeguimientoActivity: () -> Unit,
    modifier: Modifier = Modifier
) {
    val mainVm: MainViewModel = viewModel(factory = viewModelFactory)
    val clientesVm: ClientesViewModel = viewModel(factory = viewModelFactory)
    val consultaVm: ConsultaViewModel = viewModel(factory = viewModelFactory)
    val nuevoPedidoVm: NuevoPedidoViewModel = viewModel(factory = viewModelFactory)
    val pedidosVm: PedidosViewModel = viewModel(factory = viewModelFactory)

    val navController = rememberNavController()
    val entradaActual by navController.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route ?: Rutas.INICIO

    val cargando = mainVm.cargando || clientesVm.cargando || nuevoPedidoVm.cargando || pedidosVm.cargando
    val mensajeCarga = when {
        mainVm.cargando -> mainVm.mensajeCarga
        clientesVm.cargando -> clientesVm.mensajeCarga
        nuevoPedidoVm.cargando -> nuevoPedidoVm.mensajeCarga
        else -> pedidosVm.mensajeCarga
    }

    val destinos = remember {
        listOf(
            DestinoNavegacion(Rutas.INICIO, "Inicio", Icons.Default.Home),
            DestinoNavegacion(Rutas.CLIENTES, "Clientes", Icons.Default.Person),
            DestinoNavegacion(Rutas.PRODUCTOS, "Productos", Icons.Default.ShoppingCart),
            DestinoNavegacion(Rutas.PEDIDOS, "Pedidos", Icons.AutoMirrored.Filled.List)
        )
    }

    fun navegarA(ruta: String) {
        if (rutaActual == ruta) return
        mainVm.limpiarMensaje()
        clientesVm.limpiarMensaje()
        nuevoPedidoVm.limpiarMensaje()
        pedidosVm.limpiarMensaje()
        navController.navigate(ruta) {
            popUpTo(navController.graph.startDestinationId) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            BarraSuperiorConMenu(
                rutaActual = rutaActual,
                cargando = cargando,
                onNavegar = ::navegarA,
                onGenerarResumen = mainVm::generarResumen
            )
        },
        bottomBar = {
            NavigationBar(containerColor = SurfaceWhite) {
                destinos.forEach { destino ->
                    val seleccionado = rutaActual == destino.ruta
                    NavigationBarItem(
                        selected = seleccionado,
                        onClick = { navegarA(destino.ruta) },
                        icon = { Icon(destino.icono, contentDescription = destino.etiqueta) },
                        label = {
                            Text(
                                text = destino.etiqueta,
                                fontSize = 11.sp,
                                fontWeight = if (seleccionado) FontWeight.ExtraBold else FontWeight.Medium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = EmeraldBrand,
                            selectedTextColor = EmeraldTextDark,
                            indicatorColor = EmeraldMintBg,
                            unselectedIconColor = StoneMuted,
                            unselectedTextColor = StoneMuted
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            IndicadorProgresoCard(
                cargando = cargando,
                mensajeCarga = mensajeCarga,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            NavHost(
                navController = navController,
                startDestination = Rutas.INICIO,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                enterTransition = { fadeIn(tween(300)) },
                exitTransition = { fadeOut(tween(250)) },
                popEnterTransition = { fadeIn(tween(300)) },
                popExitTransition = { fadeOut(tween(250)) }
            ) {
                composable(Rutas.INICIO) {
                    MainScreen(
                        vm = mainVm,
                        onIrAClientes = { navegarA(Rutas.CLIENTES) },
                        onIrAProductos = { navegarA(Rutas.PRODUCTOS) },
                        onAbrirNuevoPedidoActivity = { onAbrirNuevoPedidoActivity(null, -1) },
                        onAbrirSeguimientoActivity = onAbrirSeguimientoActivity
                    )
                }

                composable(Rutas.CLIENTES) {
                    RegistroScreen(
                        vm = clientesVm,
                        onIrANuevoPedido = {
                            onAbrirNuevoPedidoActivity(clientesVm.clienteExistenteActual?.id, -1)
                        }
                    )
                }

                composable(Rutas.PRODUCTOS) {
                    ConsultaScreen(
                        consultaVm = consultaVm,
                        pedidoVm = nuevoPedidoVm,
                        onAbrirNuevoPedidoConProducto = onAbrirNuevoPedidoActivity,
                        onAbrirSeguimiento = onAbrirSeguimientoActivity
                    )
                }

                composable(Rutas.PEDIDOS) {
                    PedidosScreen(
                        vm = pedidosVm,
                        onAbrirNuevoPedidoActivity = { onAbrirNuevoPedidoActivity(null, -1) },
                        onAbrirSeguimientoActivity = onAbrirSeguimientoActivity
                    )
                }
            }
        }
    }
}
