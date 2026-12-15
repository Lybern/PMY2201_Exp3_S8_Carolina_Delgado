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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.appveterinaria.repository.ClienteRepositoryLocal
import com.example.appveterinaria.repository.PedidoRepositoryLocal
import com.example.appveterinaria.view.components.AvisoEstadoAnimado
import com.example.appveterinaria.view.components.ResumenSistemaCard
import com.example.appveterinaria.view.theme.AmberTextDark
import com.example.appveterinaria.view.theme.AppVeterinariaTheme
import com.example.appveterinaria.view.theme.BorderWarm
import com.example.appveterinaria.view.theme.CanvasCream
import com.example.appveterinaria.view.theme.EmeraldBrand
import com.example.appveterinaria.view.theme.EmeraldTextDark
import com.example.appveterinaria.view.theme.StoneDark
import com.example.appveterinaria.view.theme.StoneMuted
import com.example.appveterinaria.view.theme.SurfaceTabTrack
import com.example.appveterinaria.view.theme.SurfaceWarmLow
import com.example.appveterinaria.view.theme.SurfaceWhite
import com.example.appveterinaria.viewmodel.RegistroViewModel

/**
 * Pantalla de registro de Clientes y Mascotas conectada a RegistroViewModel.
 * Todo el estado de los campos y la lógica de validación/guardado viven en el ViewModel (KISS).
 * Las transiciones de entrada/salida de la pantalla las maneja exclusivamente NavHost.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen(
    vm: RegistroViewModel = viewModel {
        RegistroViewModel(ClienteRepositoryLocal, PedidoRepositoryLocal)
    },
    onIrAProductos: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var menuDuenoExpandido by remember { mutableStateOf(false) }

    val coloresCampo = OutlinedTextFieldDefaults.colors(
        focusedTextColor = StoneDark,
        unfocusedTextColor = StoneDark,
        focusedContainerColor = SurfaceWhite,
        unfocusedContainerColor = SurfaceWarmLow,
        focusedBorderColor = EmeraldBrand,
        unfocusedBorderColor = BorderWarm,
        focusedLabelColor = EmeraldTextDark,
        unfocusedLabelColor = StoneMuted
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasCream)
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Gestión de Clientes",
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = StoneDark
        )
        Text(
            text = "Registra un nuevo dueño o agrega una mascota adicional a un cliente ya registrado.",
            fontSize = 12.sp,
            color = StoneMuted
        )

        ResumenSistemaCard(
            totalClientes = vm.totalClientes,
            totalMascotas = vm.totalMascotas,
            totalPedidos = vm.totalPedidos,
            ultimoCliente = vm.ultimoCliente
        )

        // Selector de modo: Nuevo dueño vs Dueño existente
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceTabTrack, RoundedCornerShape(16.dp))
                .border(1.dp, BorderWarm, RoundedCornerShape(16.dp))
                .padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                "nuevo" to "Nuevo dueño",
                "existente" to "Dueño existente"
            ).forEach { (clave, etiqueta) ->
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

        // Sección condicional para nuevo dueño
        AnimatedVisibility(
            visible = vm.modoRegistro == "nuevo",
            enter = fadeIn(tween(250)) + expandVertically(),
            exit = fadeOut(tween(200)) + shrinkVertically()
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderWarm, RoundedCornerShape(22.dp)),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "👤 DATOS DEL DUEÑO (NUEVO CLIENTE)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldTextDark
                    )

                    OutlinedTextField(
                        value = vm.nombreDueno,
                        onValueChange = vm::onNombreDuenoChange,
                        label = { Text("Nombre completo") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = coloresCampo,
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = vm.correo,
                        onValueChange = vm::onCorreoChange,
                        label = { Text("Correo electrónico") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = coloresCampo,
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = vm.telefono,
                        onValueChange = vm::onTelefonoChange,
                        label = { Text("Teléfono") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = coloresCampo,
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = vm.direccion,
                        onValueChange = vm::onDireccionChange,
                        label = { Text("Dirección") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = coloresCampo,
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = vm.contrasenia,
                        onValueChange = vm::onContraseniaChange,
                        label = { Text("Contraseña (mín. 4 caracteres)") },
                        supportingText = {
                            Text(
                                text = "Tu contraseña se guarda de forma segura.",
                                fontSize = 10.sp,
                                color = StoneMuted
                            )
                        },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = coloresCampo,
                        singleLine = true
                    )
                }
            }
        }

        // Sección condicional para dueño ya registrado
        AnimatedVisibility(
            visible = vm.modoRegistro == "existente",
            enter = fadeIn(tween(250)) + expandVertically(),
            exit = fadeOut(tween(200)) + shrinkVertically()
        ) {
            val clienteActual = vm.clienteExistenteActual
            val cantidadMascotasDueno = vm.mascotasPorCliente[vm.clienteExistenteId]?.size ?: 0

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderWarm, RoundedCornerShape(22.dp)),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "👤 SELECCIONAR DUEÑO REGISTRADO",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldTextDark
                    )

                    ExposedDropdownMenuBox(
                        expanded = menuDuenoExpandido,
                        onExpandedChange = { menuDuenoExpandido = it }
                    ) {
                        OutlinedTextField(
                            value = clienteActual?.let { "${it.nombre} (${it.correo})" }
                                ?: "Sin clientes registrados",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Dueño existente") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Cliente",
                                    tint = EmeraldBrand
                                )
                            },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuDuenoExpandido)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                            shape = RoundedCornerShape(14.dp),
                            colors = coloresCampo
                        )

                        ExposedDropdownMenu(
                            expanded = menuDuenoExpandido,
                            onDismissRequest = { menuDuenoExpandido = false }
                        ) {
                            vm.clientes.forEach { cliente ->
                                val totalM = vm.mascotasPorCliente[cliente.id]?.size ?: 0
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(
                                                text = cliente.nombre,
                                                fontWeight = FontWeight.Bold,
                                                color = StoneDark
                                            )
                                            Text(
                                                text = "${cliente.correo} · $totalM mascota(s)",
                                                fontSize = 11.sp,
                                                color = StoneMuted
                                            )
                                        }
                                    },
                                    onClick = {
                                        vm.onClienteExistenteChange(cliente.id)
                                        menuDuenoExpandido = false
                                    }
                                )
                            }
                        }
                    }

                    if (clienteActual != null) {
                        Text(
                            text = "${clienteActual.nombre} tiene $cantidadMascotasDueno mascota(s) registrada(s). La nueva mascota se agregará a su ficha.",
                            fontSize = 11.sp,
                            color = EmeraldTextDark,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Datos de la mascota
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderWarm, RoundedCornerShape(22.dp)),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "🐾 DATOS DE LA MASCOTA",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AmberTextDark
                )

                OutlinedTextField(
                    value = vm.nombreMascota,
                    onValueChange = vm::onNombreMascotaChange,
                    label = { Text("Nombre de la mascota") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = coloresCampo,
                    singleLine = true
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceTabTrack, RoundedCornerShape(14.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Perro", "Gato", "Otro").forEach { opcion ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (vm.especie == opcion) StoneDark else Color.Transparent)
                                .clickable { vm.onEspecieChange(opcion) }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = opcion,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (vm.especie == opcion) SurfaceWhite else StoneMuted
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = vm.raza,
                        onValueChange = vm::onRazaChange,
                        label = { Text("Raza") },
                        modifier = Modifier.weight(1.4f),
                        shape = RoundedCornerShape(14.dp),
                        colors = coloresCampo,
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = vm.edad,
                        onValueChange = vm::onEdadChange,
                        label = { Text("Edad") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = coloresCampo,
                        singleLine = true
                    )
                }
            }
        }

        AvisoEstadoAnimado(
            mensaje = vm.mensajeEstado,
            esError = vm.esErrorMensaje,
            onCerrar = vm::limpiarMensaje,
            textoAccion = if (!vm.esErrorMensaje && vm.mensajeEstado.isNotBlank()) "Ir a Productos y Pedidos →" else null,
            onAccion = onIrAProductos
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
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldBrand)
            ) {
                Text(
                    text = if (vm.modoRegistro == "nuevo") "Registrar Cliente" else "Agregar Mascota",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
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
                Text(
                    text = "Limpiar",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = StoneDark
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegistroScreenPreview() {
    AppVeterinariaTheme {
        RegistroScreen(
            vm = RegistroViewModel(ClienteRepositoryLocal, PedidoRepositoryLocal)
        )
    }
}
