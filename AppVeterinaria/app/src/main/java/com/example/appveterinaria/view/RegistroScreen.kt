package com.example.appveterinaria.view

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appveterinaria.view.components.AvisoEstadoAnimado
import com.example.appveterinaria.view.components.FormularioMascotaCard
import com.example.appveterinaria.view.components.FormularioNuevoDuenoCard
import com.example.appveterinaria.view.components.SelectorDuenoExistenteCard
import com.example.appveterinaria.view.theme.BorderWarm
import com.example.appveterinaria.view.theme.StoneDark
import com.example.appveterinaria.view.theme.StoneMuted
import com.example.appveterinaria.view.theme.SurfaceTabTrack
import com.example.appveterinaria.view.theme.SurfaceWhite
import com.example.appveterinaria.viewmodel.ClientesViewModel

/**
 * Pantalla modular de registro de Clientes y Mascotas conectada a ClientesViewModel.
 * Incluye validaciones en tiempo real por campo y cero acoplamiento con repositorios concretos.
 */
@Composable
fun RegistroScreen(
    vm: ClientesViewModel,
    onIrANuevoPedido: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val clientes by vm.clientes.collectAsState()
    val mascotasPorCliente by vm.mascotasPorCliente.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Gestión de Clientes",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Registra un nuevo dueño o agrega una mascota adicional (${clientes.size} cliente(s) activos).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceTabTrack, RoundedCornerShape(16.dp))
                .border(1.dp, BorderWarm, RoundedCornerShape(16.dp))
                .padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("nuevo" to "Nuevo dueño", "existente" to "Dueño existente").forEach { (clave, etiqueta) ->
                val activo = vm.modoRegistro == clave
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (activo) StoneDark else Color.Transparent)
                        .clickable { vm.onModoRegistroChange(clave) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = etiqueta,
                        fontSize = 12.sp,
                        fontWeight = if (activo) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = if (activo) SurfaceWhite else StoneMuted
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = vm.modoRegistro == "nuevo",
            enter = fadeIn(tween(250)) + expandVertically(),
            exit = fadeOut(tween(200)) + shrinkVertically()
        ) {
            FormularioNuevoDuenoCard(
                nombreDueno = vm.nombreDueno,
                errorNombre = vm.errorNombreDueno,
                onNombreChange = vm::onNombreDuenoChange,
                correo = vm.correo,
                errorCorreo = vm.errorCorreo,
                onCorreoChange = vm::onCorreoChange,
                telefono = vm.telefono,
                errorTelefono = vm.errorTelefono,
                onTelefonoChange = vm::onTelefonoChange,
                direccion = vm.direccion,
                onDireccionChange = vm::onDireccionChange,
                contrasenia = vm.contrasenia,
                errorContrasenia = vm.errorContrasenia,
                onContraseniaChange = vm::onContraseniaChange
            )
        }

        AnimatedVisibility(
            visible = vm.modoRegistro == "existente",
            enter = fadeIn(tween(250)) + expandVertically(),
            exit = fadeOut(tween(200)) + shrinkVertically()
        ) {
            SelectorDuenoExistenteCard(
                clientes = clientes,
                mascotasPorCliente = mascotasPorCliente,
                clienteActual = vm.clienteExistenteActual,
                onSeleccionarCliente = vm::onClienteExistenteChange
            )
        }

        FormularioMascotaCard(
            nombreMascota = vm.nombreMascota,
            errorNombreMascota = vm.errorNombreMascota,
            onNombreMascotaChange = vm::onNombreMascotaChange,
            especie = vm.especie,
            onEspecieChange = vm::onEspecieChange,
            raza = vm.raza,
            onRazaChange = vm::onRazaChange,
            edad = vm.edad,
            errorEdad = vm.errorEdad,
            onEdadChange = vm::onEdadChange
        )

        AvisoEstadoAnimado(
            mensaje = vm.mensajeEstado,
            esError = vm.esErrorMensaje,
            onCerrar = vm::limpiarMensaje,
            textoAccion = if (!vm.esErrorMensaje && vm.mensajeEstado.isNotBlank()) "Crear pedido en NuevoPedidoActivity →" else null,
            onAccion = onIrANuevoPedido
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = vm::guardarRegistro,
                enabled = !vm.cargando,
                modifier = Modifier
                    .weight(1.5f)
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(
                    text = if (vm.modoRegistro == "nuevo") "Registrar Cliente" else "Agregar Mascota",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            OutlinedButton(
                onClick = vm::limpiarFormulario,
                enabled = !vm.cargando,
                modifier = Modifier
                    .weight(0.9f)
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Limpiar", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
