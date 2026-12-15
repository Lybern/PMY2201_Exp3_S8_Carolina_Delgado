package com.example.appveterinaria.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appveterinaria.model.Cliente
import com.example.appveterinaria.model.Mascota
import com.example.appveterinaria.view.theme.AmberTextDark
import com.example.appveterinaria.view.theme.BorderWarm
import com.example.appveterinaria.view.theme.EmeraldBrand
import com.example.appveterinaria.view.theme.EmeraldTextDark
import com.example.appveterinaria.view.theme.StoneDark
import com.example.appveterinaria.view.theme.StoneMuted
import com.example.appveterinaria.view.theme.SurfaceTabTrack
import com.example.appveterinaria.view.theme.SurfaceWhite

/**
 * Tarjetas modulares del formulario de Clientes y Mascotas con validación en tiempo real.
 */
@Composable
fun FormularioNuevoDuenoCard(
    nombreDueno: String,
    errorNombre: String?,
    onNombreChange: (String) -> Unit,
    correo: String,
    errorCorreo: String?,
    onCorreoChange: (String) -> Unit,
    telefono: String,
    errorTelefono: String?,
    onTelefonoChange: (String) -> Unit,
    direccion: String,
    onDireccionChange: (String) -> Unit,
    contrasenia: String,
    errorContrasenia: String?,
    onContraseniaChange: (String) -> Unit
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
                text = "DATOS DEL DUEÑO (NUEVO CLIENTE)",
                style = MaterialTheme.typography.labelMedium,
                color = EmeraldTextDark
            )

            OutlinedTextField(
                value = nombreDueno,
                onValueChange = onNombreChange,
                label = { Text("Nombre completo") },
                isError = errorNombre != null,
                supportingText = errorNombre?.let { msg -> { Text(msg) } },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = correo,
                onValueChange = onCorreoChange,
                label = { Text("Correo electrónico") },
                isError = errorCorreo != null,
                supportingText = errorCorreo?.let { msg -> { Text(msg) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = telefono,
                onValueChange = onTelefonoChange,
                label = { Text("Teléfono") },
                isError = errorTelefono != null,
                supportingText = errorTelefono?.let { msg -> { Text(msg) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = direccion,
                onValueChange = onDireccionChange,
                label = { Text("Dirección") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = contrasenia,
                onValueChange = onContraseniaChange,
                label = { Text("Contraseña (mín. 4 caracteres)") },
                isError = errorContrasenia != null,
                supportingText = {
                    Text(errorContrasenia ?: "Tu contraseña se almacena protegida con hash SHA-256.")
                },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectorDuenoExistenteCard(
    clientes: List<Cliente>,
    mascotasPorCliente: Map<String, List<Mascota>>,
    clienteActual: Cliente?,
    onSeleccionarCliente: (String) -> Unit
) {
    var menuExpandido by remember { mutableStateOf(false) }
    val cantidadMascotas = clienteActual?.let { mascotasPorCliente[it.id]?.size } ?: 0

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
                text = "SELECCIONAR DUEÑO REGISTRADO",
                style = MaterialTheme.typography.labelMedium,
                color = EmeraldTextDark
            )

            ExposedDropdownMenuBox(
                expanded = menuExpandido,
                onExpandedChange = { menuExpandido = it }
            ) {
                OutlinedTextField(
                    value = clienteActual?.let { "${it.nombre} (${it.correo})" } ?: "Sin clientes registrados",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Dueño existente") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Cliente", tint = EmeraldBrand) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuExpandido) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                    shape = RoundedCornerShape(14.dp)
                )

                ExposedDropdownMenu(
                    expanded = menuExpandido,
                    onDismissRequest = { menuExpandido = false }
                ) {
                    clientes.forEach { cliente ->
                        val totalM = mascotasPorCliente[cliente.id]?.size ?: 0
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(cliente.nombre, fontWeight = FontWeight.Bold, color = StoneDark)
                                    Text("${cliente.correo} · $totalM mascota(s)", fontSize = 11.sp, color = StoneMuted)
                                }
                            },
                            onClick = {
                                onSeleccionarCliente(cliente.id)
                                menuExpandido = false
                            }
                        )
                    }
                }
            }

            if (clienteActual != null) {
                Text(
                    text = "${clienteActual.nombre} tiene $cantidadMascotas mascota(s) registrada(s).",
                    style = MaterialTheme.typography.bodySmall,
                    color = EmeraldTextDark
                )
            }
        }
    }
}

@Composable
fun FormularioMascotaCard(
    nombreMascota: String,
    errorNombreMascota: String?,
    onNombreMascotaChange: (String) -> Unit,
    especie: String,
    onEspecieChange: (String) -> Unit,
    raza: String,
    onRazaChange: (String) -> Unit,
    edad: String,
    errorEdad: String?,
    onEdadChange: (String) -> Unit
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
                text = "DATOS DE LA MASCOTA",
                style = MaterialTheme.typography.labelMedium,
                color = AmberTextDark
            )

            OutlinedTextField(
                value = nombreMascota,
                onValueChange = onNombreMascotaChange,
                label = { Text("Nombre de la mascota") },
                isError = errorNombreMascota != null,
                supportingText = errorNombreMascota?.let { msg -> { Text(msg) } },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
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
                            .background(if (especie == opcion) StoneDark else Color.Transparent)
                            .clickable { onEspecieChange(opcion) }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = opcion,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (especie == opcion) SurfaceWhite else StoneMuted
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = raza,
                    onValueChange = onRazaChange,
                    label = { Text("Raza") },
                    modifier = Modifier.weight(1.3f),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = edad,
                    onValueChange = onEdadChange,
                    label = { Text("Edad") },
                    isError = errorEdad != null,
                    supportingText = errorEdad?.let { msg -> { Text(msg) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )
            }
        }
    }
}
