package com.example.appveterinaria.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appveterinaria.intent.IntentExtras
import com.example.appveterinaria.provider.PedidosContract
import com.example.appveterinaria.provider.PedidosDatabaseHelper
import com.example.appveterinaria.receiver.MonitorSistema
import com.example.appveterinaria.service.PedidoNotificacionService
import com.example.appveterinaria.view.components.AvisoEstadoAnimado
import com.example.appveterinaria.view.components.BannerSistemaCard
import com.example.appveterinaria.view.components.FiltroTab
import com.example.appveterinaria.view.components.IndicadorProgresoCard
import com.example.appveterinaria.view.components.PedidoExpandibleCard
import com.example.appveterinaria.view.theme.BorderWarm
import com.example.appveterinaria.view.theme.StoneDark
import com.example.appveterinaria.view.theme.StoneMuted
import com.example.appveterinaria.view.theme.SurfaceTabTrack
import com.example.appveterinaria.view.theme.SurfaceWarmLow
import com.example.appveterinaria.view.theme.SurfaceWhite
import com.example.appveterinaria.view.theme.TealTextDark
import com.example.appveterinaria.viewmodel.PedidosViewModel

/**
 * Interfaz Compose + Material Theme 3 para SeguimientoPedidosActivity.
 * Reúne:
 * - LazyColumn dinámico con actualización, cancelación y compartición de pedidos.
 * - Monitor en tiempo real de BroadcastReceiver y PedidoNotificacionService.
 * - Consulta y exportación en vivo desde PedidosContentProvider (`content://...`).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeguimientoPedidosScreen(
    vm: PedidosViewModel,
    onVolver: () -> Unit,
    onAbrirNuevoPedido: () -> Unit
) {
    val context = LocalContext.current
    val todos by vm.pedidos.collectAsState()
    val filtro by vm.filtroPedidos.collectAsState()
    val filtrados by vm.pedidosFiltrados.collectAsState()
    val enCurso by vm.cantidadEnCurso.collectAsState()
    val completados by vm.cantidadCompletados.collectAsState()
    val cancelados by vm.cantidadCancelados.collectAsState()
    val estadoSistema by MonitorSistema.estado.collectAsState()

    var previewProvider by remember { mutableStateOf("") }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite),
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                title = {
                    Column {
                        Text("Seguimiento de Pedidos", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "LazyColumn · Service · Provider · Receiver",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onAbrirNuevoPedido) {
                        Icon(Icons.Default.Add, contentDescription = "Nuevo pedido")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                IndicadorProgresoCard(cargando = vm.cargando, mensajeCarga = vm.mensajeCarga)
            }

            item {
                BannerSistemaCard(
                    estado = estadoSistema,
                    mostrarHistorial = true,
                    onSincronizarAhora = {
                        PedidoNotificacionService.iniciarSincronizacion(context, "SeguimientoPedidosActivity")
                    }
                )
            }

            // Tarjeta demostrativa del Content Provider real (contentResolver.query)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderWarm, RoundedCornerShape(18.dp)),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "CONTENT PROVIDER · ${PedidosContract.CONTENT_URI}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TealTextDark
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val (count, reporte) = PedidosDatabaseHelper.exportarDesdeContentProvider(context)
                                    previewProvider = reporte
                                    vm.mostrarAvisoExterno("ContentProvider devolvió $count pedido(s) mediante ContentResolver.")
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Consultar Provider", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = {
                                    val (_, reporte) = PedidosDatabaseHelper.exportarDesdeContentProvider(context)
                                    previewProvider = reporte
                                    IntentExtras.compartirTexto(
                                        context = context,
                                        tituloChooser = "Exportar pedidos desde ContentProvider",
                                        asunto = "Exportación Pedidos AppVeterinaria",
                                        texto = reporte
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = "Exportar")
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Exportar", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        AnimatedVisibility(visible = previewProvider.isNotBlank()) {
                            Text(
                                text = previewProvider,
                                fontSize = 11.sp,
                                color = StoneDark,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(SurfaceWarmLow, RoundedCornerShape(10.dp))
                                    .padding(10.dp)
                            )
                        }
                    }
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
                    FiltroTab("Todos (${todos.size})", filtro == "TODOS", { vm.onFiltroPedidosChange("TODOS") }, Modifier.weight(1f))
                    FiltroTab("Activos ($enCurso)", filtro == "ACTIVOS", { vm.onFiltroPedidosChange("ACTIVOS") }, Modifier.weight(1f))
                    FiltroTab("Listos ($completados)", filtro == "COMPLETADOS", { vm.onFiltroPedidosChange("COMPLETADOS") }, Modifier.weight(1f))
                    FiltroTab("Cancel ($cancelados)", filtro == "CANCELADOS", { vm.onFiltroPedidosChange("CANCELADOS") }, Modifier.weight(1f))
                }
            }

            if (filtrados.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderWarm, RoundedCornerShape(20.dp)),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
                    ) {
                        Text(
                            text = "No existen pedidos en esta categoría.",
                            style = MaterialTheme.typography.bodySmall,
                            color = StoneMuted,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                items(filtrados, key = { it.id }) { pedido ->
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
                                tituloChooser = "Compartir comprobante",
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
}
