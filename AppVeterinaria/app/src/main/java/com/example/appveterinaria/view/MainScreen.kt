package com.example.appveterinaria.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appveterinaria.R
import com.example.appveterinaria.intent.IntentExtras
import com.example.appveterinaria.receiver.MonitorSistema
import com.example.appveterinaria.service.PedidoNotificacionService
import com.example.appveterinaria.view.components.AccesosRapidosInicio
import com.example.appveterinaria.view.components.AnimacionVeterinariaLottie
import com.example.appveterinaria.view.components.AvisoEstadoAnimado
import com.example.appveterinaria.view.components.BannerSistemaCard
import com.example.appveterinaria.view.components.ClienteResumenCard
import com.example.appveterinaria.view.components.ConsultaItemCard
import com.example.appveterinaria.view.components.FiltroTab
import com.example.appveterinaria.view.components.MascotaItemCard
import com.example.appveterinaria.view.components.RecomendacionesCard
import com.example.appveterinaria.view.components.ResumenSistemaCard
import com.example.appveterinaria.view.theme.AmberBorder
import com.example.appveterinaria.view.theme.AmberGold
import com.example.appveterinaria.view.theme.AmberSoftBg
import com.example.appveterinaria.view.theme.AmberTextDark
import com.example.appveterinaria.view.theme.BorderWarm
import com.example.appveterinaria.view.theme.SurfaceTabTrack
import com.example.appveterinaria.viewmodel.MainViewModel

/**
 * Pantalla principal (Inicio y Resumen) conectada reactivamente a MainViewModel mediante StateFlow.
 * No conoce implementaciones concretas de repositorio ni requiere refrescos manuales.
 */
@Composable
fun MainScreen(
    vm: MainViewModel,
    onIrAClientes: () -> Unit = {},
    onIrAProductos: () -> Unit = {},
    onAbrirNuevoPedidoActivity: () -> Unit = {},
    onAbrirSeguimientoActivity: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clientes by vm.clientes.collectAsState()
    val mascotas by vm.mascotas.collectAsState()
    val mascotasPorCliente by vm.mascotasPorCliente.collectAsState()
    val consultas by vm.consultas.collectAsState()
    val resumen by vm.resumen.collectAsState()
    val estadoSistema by MonitorSistema.estado.collectAsState()

    var pantallaVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { pantallaVisible = true }

    AnimatedVisibility(
        visible = pantallaVisible,
        enter = fadeIn(tween(500)) + slideInVertically(tween(400)) { it / 18 },
        exit = fadeOut(tween(250)),
        modifier = modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Encabezado con Image (logotipo vectorial), Text de resumen y animación Lottie
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_logo_veterinaria),
                        contentDescription = "Logotipo Clínica Veterinaria",
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Clínica Veterinaria",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Gestión integral de dueños, mascotas y pedidos con Android UI",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(contentAlignment = Alignment.BottomEnd) {
                        AnimacionVeterinariaLottie(modifier = Modifier.size(56.dp))
                        Box(
                            modifier = Modifier
                                .background(
                                    Brush.horizontalGradient(listOf(AmberSoftBg, AmberBorder)),
                                    RoundedCornerShape(50)
                                )
                                .border(1.dp, AmberGold, RoundedCornerShape(50))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "${consultas.size} citas",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AmberTextDark
                            )
                        }
                    }
                }
            }

            // Estado en tiempo real de BroadcastReceiver (Wi-Fi / Modo avión) y Service
            item {
                BannerSistemaCard(
                    estado = estadoSistema,
                    onSincronizarAhora = {
                        PedidoNotificacionService.iniciarSincronizacion(context, "Panel Principal")
                    }
                )
            }

            item {
                AvisoEstadoAnimado(
                    mensaje = vm.mensajeEstado,
                    esError = vm.esErrorMensaje,
                    onCerrar = vm::limpiarMensaje
                )
            }

            // Botones principales de navegación hacia Activities y secciones
            item {
                AccesosRapidosInicio(
                    totalPedidos = resumen.totalPedidos,
                    onIrAClientes = onIrAClientes,
                    onIrAProductos = onIrAProductos,
                    onAbrirNuevoPedidoActivity = onAbrirNuevoPedidoActivity,
                    onAbrirSeguimientoActivity = onAbrirSeguimientoActivity
                )
            }

            item {
                ResumenSistemaCard(
                    totalClientes = resumen.totalClientes,
                    totalMascotas = resumen.totalMascotas,
                    totalPedidos = resumen.totalPedidos,
                    ultimoCliente = resumen.ultimoCliente,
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
                        texto = "Clientes (${clientes.size})",
                        activo = vm.seccionActiva == "clientes",
                        onClick = { vm.onSeccionChange("clientes") },
                        modifier = Modifier.weight(1f)
                    )
                    FiltroTab(
                        texto = "Mascotas (${mascotas.size})",
                        activo = vm.seccionActiva == "mascotas",
                        onClick = { vm.onSeccionChange("mascotas") },
                        modifier = Modifier.weight(1f)
                    )
                    FiltroTab(
                        texto = "Consultas (${consultas.size})",
                        activo = vm.seccionActiva == "consultas",
                        onClick = { vm.onSeccionChange("consultas") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Crossfade(
                    targetState = vm.seccionActiva,
                    animationSpec = tween(durationMillis = 280),
                    label = "crossfadeSeccionInicio"
                ) { tab ->
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        when (tab) {
                            "clientes" -> clientes.forEach { cliente ->
                                ClienteResumenCard(
                                    cliente = cliente,
                                    mascotasDelDueno = mascotasPorCliente[cliente.id].orEmpty(),
                                    onLlamarCliente = { tel -> IntentExtras.llamarCliente(context, tel) }
                                )
                            }

                            "mascotas" -> mascotas.forEach { mascota ->
                                MascotaItemCard(mascota = mascota)
                            }

                            "consultas" -> consultas.forEach { consulta ->
                                ConsultaItemCard(consulta = consulta)
                            }
                        }
                    }
                }
            }

            item { RecomendacionesCard() }
        }
    }
}
