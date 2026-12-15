package com.example.appveterinaria.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appveterinaria.intent.IntentExtras
import com.example.appveterinaria.service.PedidoNotificacionService
import com.example.appveterinaria.util.clp
import com.example.appveterinaria.view.components.AvisoEstadoAnimado
import com.example.appveterinaria.view.components.IndicadorProgresoCard
import com.example.appveterinaria.view.components.ProductoItemCard
import com.example.appveterinaria.view.components.SelectorClienteMascotaCard
import com.example.appveterinaria.view.theme.BorderWarm
import com.example.appveterinaria.view.theme.EmeraldSoftBg
import com.example.appveterinaria.view.theme.EmeraldTextDark
import com.example.appveterinaria.view.theme.StoneDark
import com.example.appveterinaria.view.theme.SurfaceWhite
import com.example.appveterinaria.view.theme.TealBorder
import com.example.appveterinaria.view.theme.TealSoftBg
import com.example.appveterinaria.view.theme.TealTextDark
import com.example.appveterinaria.viewmodel.NuevoPedidoViewModel

/**
 * Interfaz Compose + Material Theme 3 para NuevoPedidoActivity.
 * Implementa el formulario de pedido con OutlinedTextField, validaciones en tiempo real,
 * disparo del Service de notificaciones e Intent implícito para compartir el pedido.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuevoPedidoScreen(
    vm: NuevoPedidoViewModel,
    onVolver: () -> Unit,
    onAbrirSeguimiento: (String) -> Unit
) {
    val context = LocalContext.current
    val clientes by vm.clientes.collectAsState()
    val mascotasPorCliente by vm.mascotasPorCliente.collectAsState()
    val catalogo by vm.catalogoProductos.collectAsState()
    val ultimoPedido = vm.ultimoPedidoConfirmado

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
                        Text("Nuevo Pedido Veterinario", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Activity independiente · Validaciones en tiempo real",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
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
                IndicadorProgresoCard(
                    cargando = vm.cargando,
                    mensajeCarga = vm.mensajeCarga
                )
            }

            item {
                AvisoEstadoAnimado(
                    mensaje = vm.mensajeEstado,
                    esError = vm.esErrorMensaje,
                    onCerrar = vm::limpiarMensaje
                )
            }

            // Tarjeta post-confirmación con Intent implícito (ACTION_SEND) e Intent explícito a Seguimiento
            if (ultimoPedido != null) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, EmeraldSoftBg, RoundedCornerShape(18.dp)),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "COMPROBANTE LISTO · PEDIDO #${ultimoPedido.codigoCorto}",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldTextDark
                            )
                            Text(
                                text = "${ultimoPedido.cliente.nombre} · Total: ${ultimoPedido.total.clp()}",
                                style = MaterialTheme.typography.titleSmall,
                                color = StoneDark
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        IntentExtras.compartirTexto(
                                            context = context,
                                            tituloChooser = "Compartir pedido",
                                            asunto = "Comprobante Pedido #${ultimoPedido.codigoCorto}",
                                            texto = ultimoPedido.resumenParaCompartir()
                                        )
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = "Compartir")
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Compartir", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { onAbrirSeguimiento(ultimoPedido.codigoCorto) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Ver Seguimiento", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            item {
                SelectorClienteMascotaCard(
                    clientes = clientes,
                    mascotasPorCliente = mascotasPorCliente,
                    clienteActual = vm.clienteSeleccionadoPedido,
                    mascotasDelCliente = vm.mascotasDelClientePedido,
                    mascotaActual = vm.mascotaSeleccionadaPedido,
                    onSeleccionarCliente = vm::seleccionarClienteParaPedido,
                    onSeleccionarMascota = vm::seleccionarMascotaParaPedido
                )
            }

            // Formulario de datos del pedido con OutlinedTextField y validaciones en tiempo real
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderWarm, RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "DATOS DEL PEDIDO (VALIDACIÓN EN TIEMPO REAL)",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldTextDark
                        )

                        OutlinedTextField(
                            value = vm.direccionDespacho,
                            onValueChange = vm::onDireccionDespachoChange,
                            label = { Text("Dirección de despacho / atención") },
                            isError = vm.errorDireccion != null,
                            supportingText = {
                                Text(vm.errorDireccion ?: "Mínimo 5 caracteres. Se usará para el despacho.")
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = vm.cantidadRapida,
                            onValueChange = vm::onCantidadRapidaChange,
                            label = { Text("Cantidad por servicio agregado (1 a 10)") },
                            isError = vm.errorCantidadRapida != null,
                            supportingText = {
                                Text(vm.errorCantidadRapida ?: "Cantidad válida: cada toque en 'Agregar' sumará esta cantidad.")
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = vm.observaciones,
                            onValueChange = vm::onObservacionesChange,
                            label = { Text("Observaciones / notas externas (opcional)") },
                            isError = vm.errorObservaciones != null,
                            supportingText = {
                                Text(vm.errorObservaciones ?: "${vm.observaciones.length}/200 caracteres")
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Resumen y botón Confirmar Pedido
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, TealBorder, RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = TealSoftBg)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "RESUMEN DEL PEDIDO (${vm.cantidadCarrito} ítem(s))",
                            style = MaterialTheme.typography.labelMedium,
                            color = TealTextDark
                        )
                        Text(
                            text = "Total con IVA (19%): ${vm.totalCarrito.clp()}",
                            style = MaterialTheme.typography.titleMedium,
                            color = StoneDark
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    vm.confirmarPedido { pedido ->
                                        PedidoNotificacionService.iniciarNotificacionPedido(context, pedido)
                                    }
                                },
                                enabled = vm.formularioPedidoValido && !vm.cargando,
                                modifier = Modifier
                                    .weight(1.4f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Text("Confirmar Pedido", fontWeight = FontWeight.ExtraBold)
                            }
                            OutlinedButton(
                                onClick = vm::vaciarCarrito,
                                enabled = vm.cantidadCarrito > 0 && !vm.cargando,
                                modifier = Modifier
                                    .weight(0.8f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Vaciar", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Selecciona servicios o productos del catálogo",
                    style = MaterialTheme.typography.titleSmall,
                    color = StoneDark
                )
            }

            items(catalogo, key = { it.id }) { producto ->
                ProductoItemCard(
                    producto = producto,
                    cantidad = vm.carrito[producto] ?: 0,
                    onAgregar = { vm.agregarProductoConCantidadRapida(producto) },
                    onQuitar = { vm.quitarProducto(producto) }
                )
            }
        }
    }
}
