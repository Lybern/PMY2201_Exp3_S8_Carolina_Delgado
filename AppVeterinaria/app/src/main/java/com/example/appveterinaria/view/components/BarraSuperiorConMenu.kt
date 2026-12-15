package com.example.appveterinaria.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appveterinaria.view.navigation.Rutas
import com.example.appveterinaria.view.theme.BorderWarm
import com.example.appveterinaria.view.theme.EmeraldBrand
import com.example.appveterinaria.view.theme.EmeraldMintBg
import com.example.appveterinaria.view.theme.EmeraldTextDark
import com.example.appveterinaria.view.theme.StoneDark
import com.example.appveterinaria.view.theme.StoneMuted
import com.example.appveterinaria.view.theme.SurfaceWhite

private data class OpcionMenuSuperior(
    val ruta: String,
    val titulo: String,
    val icono: ImageVector
)

/**
 * Barra superior con menú desplegable (DropdownMenu) e indicador visual de sección activa.
 * Se eliminó la barra lineal duplicada para mantener un solo canal de progreso (IndicadorProgresoCard).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraSuperiorConMenu(
    rutaActual: String?,
    cargando: Boolean,
    onNavegar: (String) -> Unit,
    onGenerarResumen: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpandido by remember { mutableStateOf(false) }

    val opciones = remember {
        listOf(
            OpcionMenuSuperior(Rutas.INICIO, "Inicio y Resumen", Icons.Default.Home),
            OpcionMenuSuperior(Rutas.CLIENTES, "Gestión de Clientes", Icons.Default.Person),
            OpcionMenuSuperior(Rutas.PRODUCTOS, "Productos y Servicios", Icons.Default.ShoppingCart),
            OpcionMenuSuperior(Rutas.PEDIDOS, "Gestión de Pedidos", Icons.AutoMirrored.Filled.List)
        )
    }

    Column(modifier = modifier.fillMaxWidth()) {
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = SurfaceWhite,
                titleContentColor = StoneDark,
                actionIconContentColor = StoneDark
            ),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(EmeraldMintBg, RoundedCornerShape(12.dp))
                            .border(1.5.dp, EmeraldBrand, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🐾", fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "CLÍNICA VETERINARIA",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldTextDark,
                            letterSpacing = 0.6.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = Rutas.tituloParaRuta(rutaActual),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = StoneMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            },
            actions = {
                IconButton(
                    onClick = onGenerarResumen,
                    enabled = !cargando
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Generar resumen del sistema",
                        tint = if (cargando) StoneMuted else EmeraldTextDark
                    )
                }

                Box {
                    IconButton(onClick = { menuExpandido = true }) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Abrir menú de navegación",
                            tint = StoneDark
                        )
                    }

                    DropdownMenu(
                        expanded = menuExpandido,
                        onDismissRequest = { menuExpandido = false },
                        modifier = Modifier
                            .background(SurfaceWhite)
                            .border(1.dp, BorderWarm, RoundedCornerShape(12.dp))
                    ) {
                        opciones.forEach { opcion ->
                            val seleccionada = rutaActual == opcion.ruta
                            DropdownMenuItem(
                                modifier = if (seleccionada) {
                                    Modifier.background(EmeraldMintBg)
                                } else {
                                    Modifier
                                },
                                text = {
                                    Text(
                                        text = opcion.titulo,
                                        fontWeight = if (seleccionada) FontWeight.ExtraBold else FontWeight.Medium,
                                        color = if (seleccionada) EmeraldTextDark else StoneDark
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = opcion.icono,
                                        contentDescription = opcion.titulo,
                                        tint = if (seleccionada) EmeraldBrand else StoneMuted
                                    )
                                },
                                trailingIcon = if (seleccionada) {
                                    {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Sección activa",
                                            tint = EmeraldBrand,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                } else {
                                    null
                                },
                                onClick = {
                                    menuExpandido = false
                                    onNavegar(opcion.ruta)
                                }
                            )
                        }

                        HorizontalDivider(color = BorderWarm)

                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Generar Resumen",
                                    fontWeight = FontWeight.SemiBold,
                                    color = EmeraldTextDark
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Generar resumen",
                                    tint = EmeraldBrand
                                )
                            },
                            enabled = !cargando,
                            onClick = {
                                menuExpandido = false
                                onGenerarResumen()
                            }
                        )
                    }
                }
            }
        )

        HorizontalDivider(thickness = 1.dp, color = BorderWarm)
    }
}
