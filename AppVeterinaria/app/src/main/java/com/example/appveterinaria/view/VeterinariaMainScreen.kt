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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.appveterinaria.repository.ClienteRepositoryLocal
import com.example.appveterinaria.repository.PedidoRepositoryLocal
import com.example.appveterinaria.repository.ProductoRepositoryLocal
import com.example.appveterinaria.view.components.BarraSuperiorConMenu
import com.example.appveterinaria.view.components.IndicadorProgresoCard
import com.example.appveterinaria.view.navigation.Rutas
import com.example.appveterinaria.view.theme.CanvasCream
import com.example.appveterinaria.view.theme.EmeraldBrand
import com.example.appveterinaria.view.theme.EmeraldMintBg
import com.example.appveterinaria.view.theme.EmeraldTextDark
import com.example.appveterinaria.view.theme.StoneMuted
import com.example.appveterinaria.view.theme.SurfaceWhite
import com.example.appveterinaria.viewmodel.ConsultaViewModel
import com.example.appveterinaria.viewmodel.MainViewModel
import com.example.appveterinaria.viewmodel.RegistroViewModel

private data class DestinoNavegacion(
    val ruta: String,
    val etiqueta: String,
    val icono: ImageVector
)

/**
 * Contenedor raíz de navegación.
 * Es el único lugar donde se eligen las implementaciones concretas de repositorio
 * (`...RepositoryLocal`) al crear cada ViewModel mediante `viewModel { ... }` (DIP).
 */
@Composable
fun VeterinariaMainScreen(
    modifier: Modifier = Modifier,
    mainVm: MainViewModel = viewModel {
        MainViewModel(ClienteRepositoryLocal, PedidoRepositoryLocal)
    },
    registroVm: RegistroViewModel = viewModel {
        RegistroViewModel(ClienteRepositoryLocal, PedidoRepositoryLocal)
    },
    consultaVm: ConsultaViewModel = viewModel {
        ConsultaViewModel(ProductoRepositoryLocal)
    }
) {
    val navController = rememberNavController()
    val entradaActual by navController.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route ?: Rutas.INICIO

    val cargando = mainVm.cargando || registroVm.cargando
    val mensajeCarga = if (mainVm.cargando) mainVm.mensajeCarga else registroVm.mensajeCarga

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
        registroVm.limpiarMensaje()
        mainVm.refrescarDatos()
        registroVm.refrescarDatos()
        navController.navigate(ruta) {
            popUpTo(navController.graph.startDestinationId) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = CanvasCream,
        topBar = {
            BarraSuperiorConMenu(
                rutaActual = rutaActual,
                cargando = cargando,
                onNavegar = { destino -> navegarA(destino) },
                onGenerarResumen = { mainVm.generarResumen() }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = SurfaceWhite) {
                destinos.forEach { destino ->
                    val seleccionado = rutaActual == destino.ruta
                    NavigationBarItem(
                        selected = seleccionado,
                        onClick = { navegarA(destino.ruta) },
                        icon = {
                            Icon(
                                imageVector = destino.icono,
                                contentDescription = destino.etiqueta
                            )
                        },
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
            // Canal único de progreso para operaciones asíncronas
            IndicadorProgresoCard(
                cargando = cargando,
                mensajeCarga = mensajeCarga,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // NavHost gestiona en exclusiva las transiciones Fade In / Fade Out entre pantallas
            NavHost(
                navController = navController,
                startDestination = Rutas.INICIO,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                enterTransition = { fadeIn(animationSpec = tween(durationMillis = 350)) },
                exitTransition = { fadeOut(animationSpec = tween(durationMillis = 300)) },
                popEnterTransition = { fadeIn(animationSpec = tween(durationMillis = 350)) },
                popExitTransition = { fadeOut(animationSpec = tween(durationMillis = 300)) }
            ) {
                composable(Rutas.INICIO) {
                    MainScreen(
                        vm = mainVm,
                        onIrAClientes = { navegarA(Rutas.CLIENTES) },
                        onIrAProductos = { navegarA(Rutas.PRODUCTOS) },
                        onIrAPedidos = { navegarA(Rutas.PEDIDOS) }
                    )
                }

                composable(Rutas.CLIENTES) {
                    RegistroScreen(
                        vm = registroVm,
                        onIrAProductos = { navegarA(Rutas.PRODUCTOS) }
                    )
                }

                composable(Rutas.PRODUCTOS) {
                    ConsultaScreen(
                        consultaVm = consultaVm,
                        registroVm = registroVm,
                        onIrAPedidos = { navegarA(Rutas.PEDIDOS) }
                    )
                }

                composable(Rutas.PEDIDOS) {
                    PedidosScreen(
                        vm = registroVm,
                        onNuevoPedidoParaCliente = { clienteId ->
                            registroVm.seleccionarClienteParaPedido(clienteId)
                            navegarA(Rutas.PRODUCTOS)
                        }
                    )
                }
            }
        }
    }
}
