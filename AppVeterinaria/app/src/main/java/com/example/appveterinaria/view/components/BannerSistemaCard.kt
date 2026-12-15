package com.example.appveterinaria.view.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appveterinaria.receiver.EstadoSistemaUi
import com.example.appveterinaria.view.theme.AmberBorder
import com.example.appveterinaria.view.theme.AmberSoftBg
import com.example.appveterinaria.view.theme.AmberTextDark
import com.example.appveterinaria.view.theme.EmeraldBrand
import com.example.appveterinaria.view.theme.EmeraldMintBg
import com.example.appveterinaria.view.theme.EmeraldSoftBg
import com.example.appveterinaria.view.theme.EmeraldTextDark
import com.example.appveterinaria.view.theme.ErrorBorder
import com.example.appveterinaria.view.theme.ErrorRed
import com.example.appveterinaria.view.theme.ErrorSoftBg
import com.example.appveterinaria.view.theme.ErrorTextDark
import com.example.appveterinaria.view.theme.TealBorder
import com.example.appveterinaria.view.theme.TealSoftBg
import com.example.appveterinaria.view.theme.TealTextDark

/**
 * Tarjeta reactiva que muestra en pantalla el estado en vivo del BroadcastReceiver
 * (Wi-Fi / Modo avión / Batería) y del Service en segundo plano (PedidoNotificacionService).
 */
@Composable
fun BannerSistemaCard(
    estado: EstadoSistemaUi,
    onSincronizarAhora: () -> Unit,
    mostrarHistorial: Boolean = false,
    modifier: Modifier = Modifier
) {
    val hayAlerta = estado.modoAvionActivo || !estado.wifiConectado || estado.bateriaBaja
    val fondo = when {
        estado.modoAvionActivo -> ErrorSoftBg
        hayAlerta -> AmberSoftBg
        else -> EmeraldMintBg
    }
    val borde = when {
        estado.modoAvionActivo -> ErrorBorder
        hayAlerta -> AmberBorder
        else -> EmeraldSoftBg
    }
    val colorTexto = when {
        estado.modoAvionActivo -> ErrorTextDark
        hayAlerta -> AmberTextDark
        else -> EmeraldTextDark
    }
    val icono = if (hayAlerta) Icons.Default.Warning else Icons.Default.CheckCircle
    val colorIcono = when {
        estado.modoAvionActivo -> ErrorRed
        hayAlerta -> AmberTextDark
        else -> EmeraldBrand
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, borde, RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = fondo)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = "Estado de conectividad del sistema",
                    tint = colorIcono,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (estado.modoAvionActivo) {
                            "BROADCAST RECEIVER · MODO AVIÓN ACTIVO"
                        } else if (estado.wifiConectado) {
                            "BROADCAST RECEIVER · WI-FI CONECTADO"
                        } else {
                            "BROADCAST RECEIVER · MODO LOCAL"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = colorTexto
                    )
                    Text(
                        text = estado.ultimoEventoSistema,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorTexto
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TealSoftBg, RoundedCornerShape(12.dp))
                    .border(1.dp, TealBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Estado del servicio",
                        tint = TealTextDark,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = estado.ultimoEventoServicio,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TealTextDark
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                OutlinedButton(
                    onClick = onSincronizarAhora,
                    enabled = !estado.servicioEnEjecucion,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Sincronizar",
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (estado.servicioEnEjecucion) "Sync..." else "Sync",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            AnimatedVisibility(visible = mostrarHistorial && estado.historialEventos.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "BITÁCORA RECIENTE (SERVICE + RECEIVER)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    estado.historialEventos.take(4).forEach { linea ->
                        Text(
                            text = "• $linea",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
