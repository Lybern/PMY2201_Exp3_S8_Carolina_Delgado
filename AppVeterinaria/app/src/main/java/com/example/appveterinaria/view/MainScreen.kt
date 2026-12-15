package com.example.appveterinaria.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.appveterinaria.model.Cliente
import com.example.appveterinaria.model.Consulta
import com.example.appveterinaria.model.Mascota
import com.example.appveterinaria.repository.ClienteRepositoryLocal
import com.example.appveterinaria.repository.PedidoRepositoryLocal
import com.example.appveterinaria.util.clp
import com.example.appveterinaria.view.components.AnimacionVeterinariaLottie
import com.example.appveterinaria.view.components.AvisoEstadoAnimado
import com.example.appveterinaria.view.components.ResumenSistemaCard
import com.example.appveterinaria.view.theme.AmberBorder
import com.example.appveterinaria.view.theme.AmberBrand
import com.example.appveterinaria.view.theme.AmberCreamBg
import com.example.appveterinaria.view.theme.AmberDeep
import com.example.appveterinaria.view.theme.AmberGold
import com.example.appveterinaria.view.theme.AmberSoftBg
import com.example.appveterinaria.view.theme.AmberTextDark
import com.example.appveterinaria.view.theme.AppVeterinariaTheme
import com.example.appveterinaria.view.theme.BorderWarm
import com.example.appveterinaria.view.theme.CanvasCream
import com.example.appveterinaria.view.theme.EmeraldBrand
import com.example.appveterinaria.view.theme.EmeraldDark
import com.example.appveterinaria.view.theme.EmeraldMintBg
import com.example.appveterinaria.view.theme.EmeraldSoftBg
import com.example.appveterinaria.view.theme.EmeraldTextDark
import com.example.appveterinaria.view.theme.StoneDark
import com.example.appveterinaria.view.theme.StoneMuted
import com.example.appveterinaria.view.theme.SurfaceTabTrack
import com.example.appveterinaria.view.theme.SurfaceWarmLow
import com.example.appveterinaria.view.theme.SurfaceWhite
import com.example.appveterinaria.view.theme.TealBadgeBg
import com.example.appveterinaria.view.theme.TealBorder
import com.example.appveterinaria.view.theme.TealBrand
import com.example.appveterinaria.view.theme.TealCyan
import com.example.appveterinaria.view.theme.TealLight
import com.example.appveterinaria.view.theme.TealSoftBg
import com.example.appveterinaria.view.theme.TealTextDark
import com.example.appveterinaria.viewmodel.MainViewModel

/**
 * Pantalla principal (Inicio y Resumen) conectada a MainViewModel.
 * Sigue el principio KISS: solo lee el estado del ViewModel y envía eventos.
 */
@Composable
fun MainScreen(
    vm: MainViewModel = viewModel {
        MainViewModel(ClienteRepositoryLocal, PedidoRepositoryLocal)
    },
    onIrAClientes: () -> Unit = {},
    onIrAProductos: () -> Unit = {},
    onIrAPedidos: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Animación Fade In al abrir la pantalla principal + refresco desde repositorios compartidos
    var pantallaVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        vm.refrescarDatos()
        pantallaVisible = true
    }

    AnimatedVisibility(
        visible = pantallaVisible,
        enter = fadeIn(animationSpec = tween(durationMillis = 600)) +
            slideInVertically(animationSpec = tween(durationMillis = 450)) { it / 16 },
        exit = fadeOut(animationSpec = tween(durationMillis = 300)),
        modifier = modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(CanvasCream),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnimacionVeterinariaLottie(
                        modifier = Modifier.size(84.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Panel Principal",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = StoneDark
                        )
                        Text(
                            text = "Dueños, mascotas, consultas y pedidos",
                            fontSize = 12.sp,
                            color = StoneMuted,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(listOf(AmberSoftBg, AmberBorder)),
                                RoundedCornerShape(50)
                            )
                            .border(1.dp, AmberGold, RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "● ${vm.consultas.size} citas",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AmberTextDark
                        )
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
                ResumenSistemaCard(
                    totalClientes = vm.totalClientes,
                    totalMascotas = vm.totalMascotas,
                    totalPedidos = vm.totalPedidos,
                    ultimoCliente = vm.ultimoCliente,
                    cargando = vm.cargando,
                    onGenerarResumen = vm::generarResumen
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
                        texto = "Clientes (${vm.clientes.size})",
                        activo = vm.seccionActiva == "clientes",
                        onClick = { vm.onSeccionChange("clientes") },
                        modifier = Modifier.weight(1f)
                    )
                    FiltroTab(
                        texto = "Mascotas (${vm.mascotas.size})",
                        activo = vm.seccionActiva == "mascotas",
                        onClick = { vm.onSeccionChange("mascotas") },
                        modifier = Modifier.weight(1f)
                    )
                    FiltroTab(
                        texto = "Consultas (${vm.consultas.size})",
                        activo = vm.seccionActiva == "consultas",
                        onClick = { vm.onSeccionChange("consultas") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Crossfade(
                    targetState = vm.seccionActiva,
                    animationSpec = tween(durationMillis = 300),
                    label = "crossfadeSeccionInicio"
                ) { tab ->
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        when (tab) {
                            "clientes" -> {
                                vm.clientes.forEach { cliente ->
                                    ClienteResumenCard(
                                        cliente = cliente,
                                        mascotasDelDueno = vm.mascotasPorCliente[cliente.id].orEmpty()
                                    )
                                }
                            }
                            "mascotas" -> {
                                vm.mascotas.forEach { mascota ->
                                    MascotaItemCard(mascota = mascota)
                                }
                            }
                            "consultas" -> {
                                vm.consultas.forEach { consulta ->
                                    ConsultaItemCard(consulta = consulta)
                                }
                            }
                        }
                    }
                }
            }

            item {
                RecomendacionesCard()
            }

            item {
                AccesosRapidosInicio(
                    totalPedidos = vm.totalPedidos,
                    onIrAClientes = onIrAClientes,
                    onIrAProductos = onIrAProductos,
                    onIrAPedidos = onIrAPedidos
                )
            }
        }
    }
}

@Composable
private fun RecomendacionesCard() {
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
                Text(
                    text = "!",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AmberDeep
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Recomendaciones para tu visita:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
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
private fun AccesosRapidosInicio(
    totalPedidos: Int,
    onIrAClientes: () -> Unit,
    onIrAProductos: () -> Unit,
    onIrAPedidos: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(listOf(EmeraldDark, EmeraldBrand, TealBrand))
                    )
                    .clickable { onIrAClientes() }
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+ Cliente / Mascota",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(listOf(AmberBrand, AmberDeep))
                    )
                    .clickable { onIrAProductos() }
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+ Nuevo Pedido",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(TealSoftBg)
                .border(1.dp, TealBorder, RoundedCornerShape(16.dp))
                .clickable { onIrAPedidos() }
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Ver seguimiento de pedidos ($totalPedidos) →",
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TealTextDark
            )
        }
    }
}

@Composable
private fun FiltroTab(
    texto: String,
    activo: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (activo) StoneDark else Color.Transparent)
            .clickable { onClick() }
            .padding(vertical = 9.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = texto,
            fontSize = 11.sp,
            fontWeight = if (activo) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = if (activo) SurfaceWhite else StoneMuted
        )
    }
}

@Composable
private fun ClienteResumenCard(
    cliente: Cliente,
    mascotasDelDueno: List<Mascota>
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
                        Text(
                            text = cliente.nombre,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = StoneDark
                        )
                        Text(
                            text = cliente.correo,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = EmeraldTextDark
                        )
                    }
                    Box(
                        modifier = Modifier
                            .background(EmeraldMintBg, RoundedCornerShape(50))
                            .border(1.dp, EmeraldSoftBg, RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "🐾 ${mascotasDelDueno.size} mascota${if (mascotasDelDueno.size == 1) "" else "s"}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldTextDark
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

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
                            text = "📍 ${cliente.direccion}  •  📞 ${cliente.telefono}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = StoneDark
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Mascotas: $nombresMascotas",
                            fontSize = 11.sp,
                            color = StoneMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MascotaItemCard(mascota: Mascota) {
    val esGato = mascota.especie.equals("Gato", ignoreCase = true)
    val accentColors = if (esGato) listOf(TealBrand, TealCyan, TealLight) else listOf(AmberBrand, AmberDeep, AmberGold)
    val avatarBg = if (esGato) TealBadgeBg else AmberSoftBg
    val badgeText = if (esGato) TealTextDark else AmberTextDark
    val borderColor = if (esGato) TealBorder else AmberBorder

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(Brush.horizontalGradient(accentColors))
            )

            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(avatarBg, RoundedCornerShape(16.dp))
                            .border(1.dp, borderColor, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = if (esGato) "🐱" else "🐕", fontSize = 24.sp)
                            Text(
                                text = mascota.especie.uppercase(),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black,
                                color = badgeText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = mascota.nombre,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = StoneDark
                        )
                        Text(
                            text = "${mascota.edad} años · ${mascota.raza}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = StoneMuted
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Dueño: ${mascota.dueno.nombre}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceWarmLow, RoundedCornerShape(12.dp))
                        .border(1.dp, BorderWarm, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "📍 ${mascota.dueno.direccion}  •  📞 ${mascota.dueno.telefono}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = StoneDark
                    )
                }
            }
        }
    }
}

@Composable
private fun ConsultaItemCard(consulta: Consulta) {
    val esGato = consulta.mascota.especie.equals("Gato", ignoreCase = true)
    val accentColors = if (esGato) listOf(TealBrand, TealCyan, TealLight) else listOf(AmberBrand, AmberDeep, AmberGold)
    val boxBg = if (esGato) TealSoftBg else AmberCreamBg
    val borderColor = if (esGato) TealBorder else AmberBorder
    val pillBg = if (esGato) TealBrand else AmberBrand
    val titleColor = if (esGato) TealTextDark else AmberTextDark

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(Brush.horizontalGradient(accentColors))
            )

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
                        Text(
                            text = "✓ ${consulta.estado}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = titleColor
                        )
                    }
                    Box(
                        modifier = Modifier
                            .background(pillBg, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = consulta.costo.clp(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "${consulta.mascota.nombre} · ${consulta.mascota.raza}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = StoneDark
                )
                Text(
                    text = consulta.motivo,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = titleColor
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(EmeraldMintBg, RoundedCornerShape(12.dp))
                        .border(1.dp, EmeraldSoftBg, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = consulta.veterinario,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = StoneDark
                        )
                        Text(
                            text = "Dueño: ${consulta.mascota.dueno.nombre}",
                            fontSize = 11.sp,
                            color = StoneMuted
                        )
                    }
                    Text(
                        text = "✓ Asignada",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldTextDark
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    AppVeterinariaTheme {
        MainScreen(
            vm = MainViewModel(ClienteRepositoryLocal, PedidoRepositoryLocal)
        )
    }
}
