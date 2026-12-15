package com.example.appveterinaria.view.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appveterinaria.model.Cliente
import com.example.appveterinaria.model.Mascota
import com.example.appveterinaria.view.theme.AmberDeep
import com.example.appveterinaria.view.theme.BorderWarm
import com.example.appveterinaria.view.theme.EmeraldBrand
import com.example.appveterinaria.view.theme.EmeraldTextDark
import com.example.appveterinaria.view.theme.StoneDark
import com.example.appveterinaria.view.theme.StoneMuted
import com.example.appveterinaria.view.theme.SurfaceWhite

/**
 * Selector reutilizable de Cliente y Mascota compartido por ConsultaScreen y NuevoPedidoScreen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectorClienteMascotaCard(
    clientes: List<Cliente>,
    mascotasPorCliente: Map<String, List<Mascota>>,
    clienteActual: Cliente?,
    mascotasDelCliente: List<Mascota>,
    mascotaActual: Mascota?,
    onSeleccionarCliente: (String) -> Unit,
    onSeleccionarMascota: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var menuClienteExpandido by remember { mutableStateOf(false) }
    var menuMascotaExpandido by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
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
                text = "ASIGNACIÓN DEL PEDIDO",
                style = MaterialTheme.typography.labelMedium,
                color = EmeraldTextDark
            )

            ExposedDropdownMenuBox(
                expanded = menuClienteExpandido,
                onExpandedChange = { menuClienteExpandido = it }
            ) {
                OutlinedTextField(
                    value = clienteActual?.nombre ?: "Sin clientes registrados",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Cliente") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Cliente", tint = EmeraldBrand) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuClienteExpandido) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                    shape = RoundedCornerShape(14.dp)
                )

                ExposedDropdownMenu(
                    expanded = menuClienteExpandido,
                    onDismissRequest = { menuClienteExpandido = false }
                ) {
                    clientes.forEach { cliente ->
                        val cantMascotas = mascotasPorCliente[cliente.id]?.size ?: 0
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(cliente.nombre, fontWeight = FontWeight.Bold, color = StoneDark)
                                    Text("${cliente.correo} · $cantMascotas mascota(s)", fontSize = 11.sp, color = StoneMuted)
                                }
                            },
                            onClick = {
                                onSeleccionarCliente(cliente.id)
                                menuClienteExpandido = false
                            }
                        )
                    }
                }
            }

            ExposedDropdownMenuBox(
                expanded = menuMascotaExpandido,
                onExpandedChange = {
                    if (mascotasDelCliente.isNotEmpty()) menuMascotaExpandido = it
                }
            ) {
                OutlinedTextField(
                    value = mascotaActual?.let { "${it.nombre} (${it.especie} · ${it.raza})" }
                        ?: "Sin mascotas registradas",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Mascota del cliente") },
                    leadingIcon = { Icon(Icons.Default.Favorite, contentDescription = "Mascota", tint = AmberDeep) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuMascotaExpandido) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                    shape = RoundedCornerShape(14.dp)
                )

                ExposedDropdownMenu(
                    expanded = menuMascotaExpandido,
                    onDismissRequest = { menuMascotaExpandido = false }
                ) {
                    mascotasDelCliente.forEach { mascota ->
                        DropdownMenuItem(
                            text = { Text("${mascota.nombre} · ${mascota.especie} (${mascota.edad} años)", color = StoneDark) },
                            onClick = {
                                onSeleccionarMascota(mascota.id)
                                menuMascotaExpandido = false
                            }
                        )
                    }
                }
            }
        }
    }
}
