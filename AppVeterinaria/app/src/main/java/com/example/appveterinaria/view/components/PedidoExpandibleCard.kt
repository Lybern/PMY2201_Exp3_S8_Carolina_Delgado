package com.example.appveterinaria.view.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appveterinaria.model.EstadoPedido
import com.example.appveterinaria.model.Pedido
import com.example.appveterinaria.util.clp
import com.example.appveterinaria.view.theme.AmberBorder
import com.example.appveterinaria.view.theme.AmberSoftBg
import com.example.appveterinaria.view.theme.AmberTextDark
import com.example.appveterinaria.view.theme.BorderWarm
import com.example.appveterinaria.view.theme.EmeraldBrand
import com.example.appveterinaria.view.theme.EmeraldMintBg
import com.example.appveterinaria.view.theme.EmeraldSoftBg
import com.example.appveterinaria.view.theme.EmeraldTextDark
import com.example.appveterinaria.view.theme.ErrorBorder
import com.example.appveterinaria.view.theme.ErrorRed
import com.example.appveterinaria.view.theme.ErrorSoftBg
import com.example.appveterinaria.view.theme.ErrorTextDark
import com.example.appveterinaria.view.theme.StoneDark
import com.example.appveterinaria.view.theme.StoneMuted
import com.example.appveterinaria.view.theme.SurfaceTabTrack
import com.example.appveterinaria.view.theme.SurfaceWarmLow
import com.example.appveterinaria.view.theme.SurfaceWhite
import com.example.appveterinaria.view.theme.TealBorder
import com.example.appveterinaria.view.theme.TealBrand
import com.example.appveterinaria.view.theme.TealCyan
import com.example.appveterinaria.view.theme.TealLight
import com.example.appveterinaria.view.theme.TealTextDark

/**
 * Elemento de LazyColumn para cada pedido registrado.
 * Muestra título (nombre del cliente y código), descripción breve (estado y mascota),
 * botones directos para actualizar estado, cancelar pedido y compartir mediante Intent implícito.
 */
@Composable
fun PedidoExpandibleCard(
    pedido: Pedido,
    cargando: Boolean,
    destacado: Boolean = false,
    onAvanzarEstado: () -> Unit,
    onCancelarPedido: () -> Unit,
    onCompartirPedido: () -> Unit,
    onLlamarCliente: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expandido by rememberSaveable(pedido.id) { mutableStateOf(destacado) }

    val avanceAnimado by animateFloatAsState(
        targetValue = pedido.progreso,
        animationSpec = tween(durationMillis = 450),
        label = "avancePedido_${pedido.id}"
    )

    val completado = pedido.estado == EstadoPedido.COMPLETADO
    val cancelado = pedido.estado == EstadoPedido.CANCELADO
    val badgeBg = when {
        cancelado -> ErrorSoftBg
        completado -> EmeraldMintBg
        else -> AmberSoftBg
    }
    val badgeBorder = when {
        cancelado -> ErrorBorder
        completado -> EmeraldSoftBg
        else -> AmberBorder
    }
    val badgeText = when {
        cancelado -> ErrorTextDark
        completado -> EmeraldTextDark
        else -> AmberTextDark
    }
    val bordeCard = if (destacado) EmeraldBrand else if (cancelado) ErrorBorder else TealBorder

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(if (destacado) 2.dp else 1.dp, bordeCard, RoundedCornerShape(22.dp))
            .clickable { expandido = !expandido },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = if (destacado) 5.dp else 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(
                        if (cancelado) {
                            Brush.horizontalGradient(listOf(ErrorRed, ErrorBorder))
                        } else {
                            Brush.horizontalGradient(listOf(TealBrand, TealCyan, TealLight))
                        }
                    )
            )

            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = pedido.cliente.nombre,
                            style = MaterialTheme.typography.titleMedium,
                            color = StoneDark
                        )
                        Text(
                            text = "Pedido #${pedido.codigoCorto}" +
                                (pedido.mascota?.let { " · Mascota: ${it.nombre}" } ?: ""),
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldTextDark
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .background(if (cancelado) ErrorRed else TealBrand, RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = pedido.total.clp(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                        IconButton(onClick = onCompartirPedido, modifier = Modifier.size(34.dp)) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Compartir pedido",
                                tint = TealTextDark,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(onClick = onLlamarCliente, modifier = Modifier.size(34.dp)) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "Llamar cliente",
                                tint = EmeraldBrand,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(badgeBg, RoundedCornerShape(50))
                            .border(1.dp, badgeBorder, RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        val textoEstado = if (cancelado) {
                            "Cancelado"
                        } else {
                            "${pedido.estado.etiqueta} (${pedido.estado.etapa}/${EstadoPedido.TOTAL_ETAPAS})"
                        }
                        Text(textoEstado, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = badgeText)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (expandido) "Ocultar" else "Ver detalle",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TealTextDark
                        )
                        Icon(
                            imageVector = if (expandido) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = "Alternar detalle",
                            tint = TealTextDark,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = { avanceAnimado },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50)),
                    color = when {
                        cancelado -> ErrorRed
                        completado -> EmeraldBrand
                        else -> TealBrand
                    },
                    trackColor = SurfaceTabTrack
                )

                // Botones directos de acción (Actualizar / Cancelar) exigidos por la pauta
                if (pedido.estado.puedeAvanzar) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onAvanzarEstado,
                            enabled = !cargando,
                            modifier = Modifier.weight(1.3f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text(
                                text = "Avanzar a ${pedido.estado.siguiente().etiqueta}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        OutlinedButton(
                            onClick = onCancelarPedido,
                            enabled = !cargando,
                            modifier = Modifier.weight(0.9f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Cancelar",
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Cancelar", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                AnimatedVisibility(
                    visible = expandido,
                    enter = fadeIn(tween(250)) + expandVertically(),
                    exit = fadeOut(tween(200)) + shrinkVertically()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .background(SurfaceWarmLow, RoundedCornerShape(14.dp))
                            .border(1.dp, BorderWarm, RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (pedido.direccionDespacho.isNotBlank()) {
                            Text(
                                text = "Dirección: ${pedido.direccionDespacho}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = StoneDark
                            )
                        }
                        if (pedido.observaciones.isNotBlank()) {
                            Text(
                                text = "Notas: ${pedido.observaciones}",
                                fontSize = 11.sp,
                                color = StoneMuted
                            )
                        }
                        HorizontalDivider(color = BorderWarm, modifier = Modifier.padding(vertical = 2.dp))
                        pedido.productos.forEach { prod ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("• ${prod.nombre}", fontSize = 12.sp, color = StoneDark, modifier = Modifier.weight(1f))
                                Text(prod.precio.clp(), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = StoneDark)
                            }
                        }
                        HorizontalDivider(color = BorderWarm, modifier = Modifier.padding(vertical = 2.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Subtotal / IVA (19%)", fontSize = 11.sp, color = StoneMuted)
                            Text("${pedido.subtotal.clp()} + ${pedido.iva.clp()}", fontSize = 11.sp, color = StoneDark)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total a pagar", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = StoneDark)
                            Text(pedido.total.clp(), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldTextDark)
                        }
                    }
                }
            }
        }
    }
}
