package com.example.appveterinaria.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appveterinaria.model.CategoriaProducto
import com.example.appveterinaria.service.PedidoNotificacionService
import com.example.appveterinaria.util.clp
import com.example.appveterinaria.view.components.AvisoEstadoAnimado
import com.example.appveterinaria.view.components.ProductoItemCard
import com.example.appveterinaria.view.components.SelectorClienteMascotaCard
import com.example.appveterinaria.view.theme.BorderWarm
import com.example.appveterinaria.view.theme.EmeraldTextDark
import com.example.appveterinaria.view.theme.StoneDark
import com.example.appveterinaria.view.theme.StoneMuted
import com.example.appveterinaria.view.theme.SurfaceTabTrack
import com.example.appveterinaria.view.theme.SurfaceWhite
import com.example.appveterinaria.view.theme.TealBorder
import com.example.appveterinaria.view.theme.TealSoftBg
import com.example.appveterinaria.view.theme.TealTextDark
import com.example.appveterinaria.viewmodel.ConsultaViewModel
import com.example.appveterinaria.viewmodel.NuevoPedidoViewModel

/**
 * Pantalla de Catálogo de Productos y Servicios.
 * Permite buscar/filtrar (ConsultaViewModel), armar un pedido rápido o navegar con Intent explícito
 * a NuevoPedidoActivity enviando el producto y cliente seleccionados.
 */
@Composable
fun ConsultaScreen(
    consultaVm: ConsultaViewModel,
    pedidoVm: NuevoPedidoViewModel,
    onAbrirNuevoPedidoConProducto: (clienteId: String?, productoId: Int) -> Unit = { _, _ -> },
    onAbrirSeguimiento: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clientes by pedidoVm.clientes.collectAsState()
    val mascotasPorCliente by pedidoVm.mascotasPorCliente.collectAsState()
    val clienteActual = pedidoVm.clienteSeleccionadoPedido
    val mascotaActual = pedidoVm.mascotaSeleccionadaPedido

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Productos y Servicios",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "${consultaVm.productos.size} servicio(s) disponibles · Agrega al carrito o abre el formulario dedicado.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            SelectorClienteMascotaCard(
                clientes = clientes,
                mascotasPorCliente = mascotasPorCliente,
                clienteActual = clienteActual,
                mascotasDelCliente = pedidoVm.mascotasDelClientePedido,
                mascotaActual = mascotaActual,
                onSeleccionarCliente = pedidoVm::seleccionarClienteParaPedido,
                onSeleccionarMascota = pedidoVm::seleccionarMascotaParaPedido
            )
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, TealBorder, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = TealSoftBg)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "ORDEN RÁPIDA (${pedidoVm.cantidadCarrito} ítems)",
                        style = MaterialTheme.typography.labelMedium,
                        color = TealTextDark
                    )
                    Text(
                        text = "Total (IVA 19% incluido): ${pedidoVm.totalCarrito.clp()}",
                        style = MaterialTheme.typography.titleMedium,
                        color = StoneDark
                    )
                    if (clienteActual != null) {
                        Text(
                            text = "Para: ${clienteActual.nombre}" + (mascotaActual?.let { " · ${it.nombre}" } ?: ""),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = EmeraldTextDark
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                pedidoVm.confirmarPedido { pedidoConfirmado ->
                                    PedidoNotificacionService.iniciarNotificacionPedido(context, pedidoConfirmado)
                                }
                            },
                            enabled = pedidoVm.cantidadCarrito > 0 && !pedidoVm.cargando,
                            modifier = Modifier.weight(1.4f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Confirmar aquí", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        OutlinedButton(
                            onClick = pedidoVm::vaciarCarrito,
                            enabled = pedidoVm.cantidadCarrito > 0 && !pedidoVm.cargando,
                            modifier = Modifier.weight(0.8f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Vaciar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            AvisoEstadoAnimado(
                mensaje = pedidoVm.mensajeEstado,
                esError = pedidoVm.esErrorMensaje,
                onCerrar = pedidoVm::limpiarMensaje,
                textoAccion = if (!pedidoVm.esErrorMensaje && pedidoVm.mensajeEstado.startsWith("Pedido")) {
                    "Abrir SeguimientoPedidosActivity →"
                } else {
                    null
                },
                onAccion = onAbrirSeguimiento
            )
        }

        item {
            OutlinedTextField(
                value = consultaVm.textoBusqueda,
                onValueChange = consultaVm::onBusquedaChange,
                label = { Text("Buscar producto o categoría") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            val opcionesCategoria: List<Pair<CategoriaProducto?, String>> =
                listOf(null to "Todos") + CategoriaProducto.entries.map { it to it.titulo }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                opcionesCategoria.forEach { (categoria, titulo) ->
                    val activa = consultaVm.categoriaActiva == categoria
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (activa) StoneDark else SurfaceTabTrack)
                            .border(1.dp, BorderWarm, RoundedCornerShape(50))
                            .clickable { consultaVm.onCategoriaChange(categoria) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = titulo,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (activa) SurfaceWhite else StoneMuted
                        )
                    }
                }
            }
        }

        if (consultaVm.productos.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderWarm, RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
                ) {
                    Text(
                        text = "No hay productos que coincidan con \"${consultaVm.textoBusqueda}\".",
                        style = MaterialTheme.typography.bodySmall,
                        color = StoneMuted,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            items(consultaVm.productos, key = { it.id }) { producto ->
                ProductoItemCard(
                    producto = producto,
                    cantidad = pedidoVm.carrito[producto] ?: 0,
                    onAgregar = { pedidoVm.agregarProducto(producto) },
                    onQuitar = { pedidoVm.quitarProducto(producto) },
                    onArmarEnActivity = {
                        onAbrirNuevoPedidoConProducto(clienteActual?.id, producto.id)
                    }
                )
            }
        }
    }
}
