package com.example.appveterinaria.view.components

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appveterinaria.model.Cliente
import com.example.appveterinaria.model.Consulta
import com.example.appveterinaria.model.Mascota
import com.example.appveterinaria.util.clp
import com.example.appveterinaria.view.theme.AmberBorder
import com.example.appveterinaria.view.theme.AmberBrand
import com.example.appveterinaria.view.theme.AmberCreamBg
import com.example.appveterinaria.view.theme.AmberDeep
import com.example.appveterinaria.view.theme.AmberGold
import com.example.appveterinaria.view.theme.AmberSoftBg
import com.example.appveterinaria.view.theme.AmberTextDark
import com.example.appveterinaria.view.theme.BorderWarm
import com.example.appveterinaria.view.theme.EmeraldBrand
import com.example.appveterinaria.view.theme.EmeraldDark
import com.example.appveterinaria.view.theme.EmeraldMintBg
import com.example.appveterinaria.view.theme.EmeraldSoftBg
import com.example.appveterinaria.view.theme.EmeraldTextDark
import com.example.appveterinaria.view.theme.StoneDark
import com.example.appveterinaria.view.theme.StoneMuted
import com.example.appveterinaria.view.theme.SurfaceWarmLow
import com.example.appveterinaria.view.theme.SurfaceWhite
import com.example.appveterinaria.view.theme.TealBadgeBg
import com.example.appveterinaria.view.theme.TealBorder
import com.example.appveterinaria.view.theme.TealBrand
import com.example.appveterinaria.view.theme.TealCyan
import com.example.appveterinaria.view.theme.TealLight
import com.example.appveterinaria.view.theme.TealSoftBg
import com.example.appveterinaria.view.theme.TealTextDark

/**
 * Componentes modulares de la pantalla principal (MainScreen).
 * Extraídos para mantener las pantallas breves, legibles y fáciles de mantener.
 */
@Composable
fun FiltroTab(
    texto: String,
    activo: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (activo) MaterialTheme.colorScheme.onBackground else Color.Transparent)
            .clickable { onClick() }
            .padding(vertical = 9.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = texto,
            fontSize = 11.sp,
            fontWeight = if (activo) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = if (activo) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun AccesosRapidosInicio(
    totalPedidos: Int,
    onIrAClientes: () -> Unit,
    onIrAProductos: () -> Unit,
    onAbrirNuevoPedidoActivity: () -> Unit,
    onAbrirSeguimientoActivity: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onAbrirNuevoPedidoActivity,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Nuevo Pedido", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            }

            Button(
                onClick = onAbrirSeguimientoActivity,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text("Seguimiento ($totalPedidos)", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onIrAClientes,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("+ Cliente / Mascota", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = onIrAProductos,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Ver Catálogo", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun RecomendacionesCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, AmberBorder, RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = AmberSoftBg)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .background(SurfaceWhite, CircleShape)
                    .border(1.dp, AmberGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("!", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = AmberDeep)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Recomendaciones para tu visita:",
                    style = MaterialTheme.typography.titleSmall,
                    color = StoneDark
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Recuerda traer la cartilla de vacunación y llevar a tus mascotas con correa o en transportín seguro.",
                    fontSize = 11.sp,
                    color = AmberTextDark,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
fun ClienteResumenCard(
    cliente: Cliente,
    mascotasDelDueno: List<Mascota>,
    onLlamarCliente: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, EmeraldSoftBg, RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(Brush.horizontalGradient(listOf(EmeraldDark, EmeraldBrand, TealBrand)))
            )
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(cliente.nombre, style = MaterialTheme.typography.titleMedium, color = StoneDark)
                        Text(cliente.correo, style = MaterialTheme.typography.bodySmall, color = EmeraldTextDark)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .background(EmeraldMintBg, RoundedCornerShape(50))
                                .border(1.dp, EmeraldSoftBg, RoundedCornerShape(50))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${mascotasDelDueno.size} mascota${if (mascotasDelDueno.size == 1) "" else "s"}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = EmeraldTextDark
                            )
                        }
                        IconButton(onClick = { onLlamarCliente(cliente.telefono) }) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "Llamar a ${cliente.nombre}",
                                tint = EmeraldBrand
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceWarmLow, RoundedCornerShape(12.dp))
                        .border(1.dp, BorderWarm, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    val nombresMascotas = if (mascotasDelDueno.isEmpty()) {
                        "Sin mascotas asociadas"
                    } else {
                        mascotasDelDueno.joinToString(", ") { "${it.nombre} (${it.especie})" }
                    }
                    Column {
                        Text(
                            text = "${cliente.direccion} · ${cliente.telefono}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = StoneDark
                        )
                        Text("Mascotas: $nombresMascotas", fontSize = 11.sp, color = StoneMuted)
                    }
                }
            }
        }
    }
}

@Composable
fun MascotaItemCard(mascota: Mascota) {
    val esGato = mascota.especie.equals("Gato", ignoreCase = true)
    val accentColors = if (esGato) listOf(TealBrand, TealCyan, TealLight) else listOf(AmberBrand, AmberDeep, AmberGold)
    val avatarBg = if (esGato) TealBadgeBg else AmberSoftBg
    val badgeText = if (esGato) TealTextDark else AmberTextDark
    val borderColor = if (esGato) TealBorder else AmberBorder

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(Brush.horizontalGradient(accentColors))
            )
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(avatarBg, RoundedCornerShape(14.dp))
                        .border(1.dp, borderColor, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mascota.especie.take(3).uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = badgeText
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(mascota.nombre, style = MaterialTheme.typography.titleMedium, color = StoneDark)
                    Text("${mascota.edad} años · ${mascota.raza}", fontSize = 12.sp, color = StoneMuted)
                    Text("Dueño: ${mascota.dueno.nombre}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = badgeText)
                }
            }
        }
    }
}

@Composable
fun ConsultaItemCard(consulta: Consulta) {
    val esGato = consulta.mascota.especie.equals("Gato", ignoreCase = true)
    val boxBg = if (esGato) TealSoftBg else AmberCreamBg
    val borderColor = if (esGato) TealBorder else AmberBorder
    val pillBg = if (esGato) TealBrand else AmberBrand
    val titleColor = if (esGato) TealTextDark else AmberTextDark

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(boxBg, RoundedCornerShape(50))
                        .border(1.dp, borderColor, RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(consulta.estado, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = titleColor)
                }
                Box(
                    modifier = Modifier
                        .background(pillBg, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(consulta.costo.clp(), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("${consulta.mascota.nombre} · ${consulta.mascota.raza}", style = MaterialTheme.typography.titleMedium, color = StoneDark)
            Text(consulta.motivo, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = titleColor)
            Spacer(modifier = Modifier.height(6.dp))
            Text("${consulta.veterinario} · Dueño: ${consulta.mascota.dueno.nombre}", fontSize = 11.sp, color = StoneMuted)
        }
    }
}
