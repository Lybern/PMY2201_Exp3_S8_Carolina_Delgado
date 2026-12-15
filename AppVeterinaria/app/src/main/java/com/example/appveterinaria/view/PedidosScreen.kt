package com.example.appveterinaria.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appveterinaria.intent.IntentExtras
import com.example.appveterinaria.provider.PedidosDatabaseHelper
import com.example.appveterinaria.service.PedidoNotificacionService
import com.example.appveterinaria.view.components.AvisoEstadoAnimado
import com.example.appveterinaria.view.components.FiltroTab
import com.example.appveterinaria.view.components.PedidoExpandibleCard
import com.example.appveterinaria.view.theme.BorderWarm
import com.example.appveterinaria.view.theme.StoneMuted
import com.example.appveterinaria.view.theme.SurfaceTabTrack
import com.example.appveterinaria.view.theme.SurfaceWhite
import com.example.appveterinaria.viewmodel.PedidosViewModel

/**
 * Pantalla de listado dinámico de pedidos con LazyColumn real (`items(pedidosFiltrados, key = ...)`).
 * Conectada a PedidosViewModel (StateFlow reactivo) e integrada con Service, ContentProvider e Intents implícitos.
 */
@Composable
fun PedidosScreen(
    vm: PedidosViewModel,
    onAbrirNuevoPedidoActivity: () -> Unit = {},
    onAbrirSeguimientoActivity: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val todosPedidos by vm.pedidos.collectAsState()
    val filtroActual by vm.filtroPedidos.collectAsState()
    val pedidosFiltrados by vm.pedidosFiltrados.collectAsState()
    val enCurso by vm.cantidadEnCurso.collectAsState()
    val completados by vm.cantidadCompletados.collectAsState()
    val cancelados by vm.cantidadCancelados.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Gestión de Pedidos",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Lista dinámica (LazyColumn): actualiza, cancela, comparte o exporta vía Content Provider.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onAbrirNuevoPedidoActivity,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Nuevo pedido")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Nuevo Pedido", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = {
                        val (cantidad, reporte) = PedidosDatabaseHelper.exportarDesdeContentProvider(context)
                        vm.mostrarAvisoExterno("ContentProvider consultado: $cantidad pedido(s) listos para compartir.")
                        IntentExtras.compartirTexto(
                            context = context,
                            tituloChooser = "Exportar pedidos (ContentProvider)",
                            asunto = "Listado de Pedidos - AppVeterinaria",
                            texto = reporte
                        )
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Exportar")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Exportar Provider", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onAbrirSeguimientoActivity,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Abrir SeguimientoPedidosActivity (Pantalla completa) →", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        item {
            AvisoEstadoAnimado(
                mensaje = vm.mensajeEstado,
                esError = vm.esErrorMensaje,
                onCerrar = vm::limpiarMensaje
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceTabTrack, RoundedCornerShape(16.dp))
                    .border(1.dp, BorderWarm, RoundedCornerShape(16.dp))
                    .padding(5.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FiltroTab(
                    texto = "Todos (${todosPedidos.size})",
                    activo = filtroActual == "TODOS",
                    onClick = { vm.onFiltroPedidosChange("TODOS") },
                    modifier = Modifier.weight(1f)
                )
                FiltroTab(
                    texto = "Activos ($enCurso)",
                    activo = filtroActual == "ACTIVOS",
                    onClick = { vm.onFiltroPedidosChange("ACTIVOS") },
                    modifier = Modifier.weight(1f)
                )
                FiltroTab(
                    texto = "Listos ($completados)",
                    activo = filtroActual == "COMPLETADOS",
                    onClick = { vm.onFiltroPedidosChange("COMPLETADOS") },
                    modifier = Modifier.weight(1f)
                )
                FiltroTab(
                    texto = "Cancel ($cancelados)",
                    activo = filtroActual == "CANCELADOS",
                    onClick = { vm.onFiltroPedidosChange("CANCELADOS") },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (pedidosFiltrados.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderWarm, RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
                ) {
                    Text(
                        text = "No hay pedidos registrados en esta categoría.",
                        style = MaterialTheme.typography.bodySmall,
                        color = StoneMuted,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            items(pedidosFiltrados, key = { it.id }) { pedido ->
                PedidoExpandibleCard(
                    pedido = pedido,
                    cargando = vm.cargando,
                    destacado = vm.pedidoDestacadoId == pedido.id,
                    onAvanzarEstado = {
                        vm.avanzarEstadoPedido(pedido.id) { actualizado ->
                            PedidoNotificacionService.iniciarNotificacionPedido(context, actualizado)
                        }
                    },
                    onCancelarPedido = {
                        vm.cancelarPedido(pedido.id) { cancelado ->
                            PedidoNotificacionService.iniciarNotificacionPedido(context, cancelado)
                        }
                    },
                    onCompartirPedido = {
                        IntentExtras.compartirTexto(
                            context = context,
                            tituloChooser = "Compartir comprobante de pedido",
                            asunto = "Pedido #${pedido.codigoCorto} - AppVeterinaria",
                            texto = pedido.resumenParaCompartir()
                        )
                    },
                    onLlamarCliente = { IntentExtras.llamarCliente(context, pedido.cliente.telefono) }
                )
            }
        }
    }
}
