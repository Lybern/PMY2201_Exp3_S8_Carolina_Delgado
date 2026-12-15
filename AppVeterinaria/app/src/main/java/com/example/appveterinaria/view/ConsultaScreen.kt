package com.example.appveterinaria.view

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.appveterinaria.model.CategoriaProducto
import com.example.appveterinaria.model.Producto
import com.example.appveterinaria.repository.ClienteRepositoryLocal
import com.example.appveterinaria.repository.PedidoRepositoryLocal
import com.example.appveterinaria.repository.ProductoRepositoryLocal
import com.example.appveterinaria.util.clp
import com.example.appveterinaria.view.components.AvisoEstadoAnimado
import com.example.appveterinaria.view.components.ResumenSistemaCard
import com.example.appveterinaria.view.theme.AmberBrand
import com.example.appveterinaria.view.theme.AmberDeep
import com.example.appveterinaria.view.theme.AppVeterinariaTheme
import com.example.appveterinaria.view.theme.BorderWarm
import com.example.appveterinaria.view.theme.CanvasCream
import com.example.appveterinaria.view.theme.EmeraldBrand
import com.example.appveterinaria.view.theme.EmeraldDark
import com.example.appveterinaria.view.theme.EmeraldTextDark
import com.example.appveterinaria.view.theme.StoneDark
import com.example.appveterinaria.view.theme.StoneMuted
import com.example.appveterinaria.view.theme.SurfaceTabTrack
import com.example.appveterinaria.view.theme.SurfaceWarmLow
import com.example.appveterinaria.view.theme.SurfaceWhite
import com.example.appveterinaria.view.theme.TealBadgeBg
import com.example.appveterinaria.view.theme.TealBorder
import com.example.appveterinaria.view.theme.TealBrand
import com.example.appveterinaria.view.theme.TealSoftBg
import com.example.appveterinaria.view.theme.TealTextDark
import com.example.appveterinaria.viewmodel.ConsultaViewModel
import com.example.appveterinaria.viewmodel.RegistroViewModel

/**
 * Pantalla de consulta de Productos y creación de Pedidos.
 * - ConsultaViewModel gestiona el catálogo, la búsqueda por texto y el filtro por categoría.
 * - RegistroViewModel gestiona la selección de cliente/mascota, carrito y confirmación del pedido.
 * La vista no filtra ni calcula: solo muestra estado y envía eventos (KISS).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConsultaScreen(
    consultaVm: ConsultaViewModel = viewModel {
        ConsultaViewModel(ProductoRepositoryLocal)
    },
    registroVm: RegistroViewModel = viewModel {
        RegistroViewModel(ClienteRepositoryLocal, PedidoRepositoryLocal)
    },
    onIrAPedidos: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var menuClienteExpandido by remember { mutableStateOf(false) }
    var menuMascotaExpandido by remember { mutableStateOf(false) }

    val clienteActual = registroVm.clienteSeleccionadoPedido
    val mascotasDelCliente = registroVm.mascotasDelClientePedido
    val mascotaActual = registroVm.mascotaSeleccionadaPedido

    val coloresSelector = OutlinedTextFieldDefaults.colors(
        focusedTextColor = StoneDark,
        unfocusedTextColor = StoneDark,
        focusedContainerColor = SurfaceWhite,
        unfocusedContainerColor = SurfaceWarmLow,
        focusedBorderColor = EmeraldBrand,
        unfocusedBorderColor = BorderWarm,
        focusedLabelColor = EmeraldTextDark,
        unfocusedLabelColor = StoneMuted
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasCream),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Productos y Servicios",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = StoneDark
            )
            Text(
                text = "${consultaVm.productos.size} producto(s) disponibles · Selecciona cliente, mascota y servicios.",
                fontSize = 12.sp,
                color = StoneMuted
            )
        }

        // Selección de Cliente y Mascota para el pedido
        item {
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
                        text = "ASIGNACIÓN DEL PEDIDO",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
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
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Seleccionar cliente",
                                    tint = EmeraldBrand
                                )
                            },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuClienteExpandido)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                            shape = RoundedCornerShape(14.dp),
                            colors = coloresSelector
                        )

                        ExposedDropdownMenu(
                            expanded = menuClienteExpandido,
                            onDismissRequest = { menuClienteExpandido = false }
                        ) {
                            registroVm.clientes.forEach { cliente ->
                                val cantMascotas = registroVm.mascotasPorCliente[cliente.id]?.size ?: 0
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(
                                                text = cliente.nombre,
                                                fontWeight = FontWeight.Bold,
                                                color = StoneDark
                                            )
                                            Text(
                                                text = "${cliente.correo} · $cantMascotas mascota(s)",
                                                fontSize = 11.sp,
                                                color = StoneMuted
                                            )
                                        }
                                    },
                                    onClick = {
                                        registroVm.seleccionarClienteParaPedido(cliente.id)
                                        menuClienteExpandido = false
                                    }
                                )
                            }
                        }
                    }

                    ExposedDropdownMenuBox(
                        expanded = menuMascotaExpandido,
                        onExpandedChange = {
                            if (mascotasDelCliente.isNotEmpty()) {
                                menuMascotaExpandido = it
                            }
                        }
                    ) {
                        OutlinedTextField(
                            value = mascotaActual?.let { "${it.nombre} (${it.especie} · ${it.raza})" }
                                ?: "Sin mascotas registradas para este cliente",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Mascota del cliente") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = "Seleccionar mascota",
                                    tint = AmberDeep
                                )
                            },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuMascotaExpandido)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                            shape = RoundedCornerShape(14.dp),
                            colors = coloresSelector
                        )

                        ExposedDropdownMenu(
                            expanded = menuMascotaExpandido,
                            onDismissRequest = { menuMascotaExpandido = false }
                        ) {
                            mascotasDelCliente.forEach { mascota ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "${mascota.nombre} · ${mascota.especie} (${mascota.edad} años)",
                                            fontWeight = FontWeight.SemiBold,
                                            color = StoneDark
                                        )
                                    },
                                    onClick = {
                                        registroVm.seleccionarMascotaParaPedido(mascota.id)
                                        menuMascotaExpandido = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Tarjeta de orden / carrito actual
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, TealBorder, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = TealSoftBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "ORDEN ACTUAL (${registroVm.cantidadCarrito} ítems)",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TealTextDark
                    )
                    Text(
                        text = "Total (IVA 19% incluido): ${registroVm.totalCarrito.clp()}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = StoneDark
                    )
                    if (clienteActual != null) {
                        Text(
                            text = "Para: ${clienteActual.nombre}" +
                                (mascotaActual?.let { " · Mascota: ${it.nombre}" } ?: ""),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = EmeraldTextDark
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1.5f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (!registroVm.cargando && registroVm.cantidadCarrito > 0) {
                                        Brush.horizontalGradient(listOf(EmeraldDark, EmeraldBrand, TealBrand))
                                    } else {
                                        Brush.horizontalGradient(listOf(BorderWarm, BorderWarm))
                                    }
                                )
                                .clickable(enabled = !registroVm.cargando && registroVm.cantidadCarrito > 0) {
                                    registroVm.confirmarPedido()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (registroVm.cargando) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Text(
                                        text = "Procesando...",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                            } else {
                                Text(
                                    text = "+ Confirmar Pedido",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (registroVm.cantidadCarrito > 0) Color.White else StoneMuted
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = registroVm::vaciarCarrito,
                            enabled = registroVm.cantidadCarrito > 0 && !registroVm.cargando,
                            modifier = Modifier
                                .weight(0.8f)
                                .height(46.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = "Vaciar",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = StoneDark
                            )
                        }
                    }
                }
            }
        }

        item {
            AvisoEstadoAnimado(
                mensaje = registroVm.mensajeEstado,
                esError = registroVm.esErrorMensaje,
                onCerrar = registroVm::limpiarMensaje,
                textoAccion = if (!registroVm.esErrorMensaje && registroVm.mensajeEstado.startsWith("Pedido")) {
                    "Ver seguimiento de Pedidos →"
                } else {
                    null
                },
                onAccion = onIrAPedidos
            )
        }

        // Buscador conectado a ConsultaViewModel (flujo unidireccional)
        item {
            OutlinedTextField(
                value = consultaVm.textoBusqueda,
                onValueChange = consultaVm::onBusquedaChange,
                label = { Text("Buscar producto o categoría") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Buscar",
                        tint = EmeraldBrand
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = coloresSelector,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Chips de filtro por categoría conectados a ConsultaViewModel
        item {
            val opcionesCategoria: List<Pair<CategoriaProducto?, String>> =
                listOf(null to "Todos") + CategoriaProducto.entries.map { it to it.titulo }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                opcionesCategoria.forEach { (categoria, titulo) ->
                    val activa = consultaVm.categoriaActiva == categoria
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (activa) StoneDark else SurfaceTabTrack)
                            .border(1.dp, BorderWarm, RoundedCornerShape(50))
                            .clickable { consultaVm.onCategoriaChange(categoria) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = titulo,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (activa) SurfaceWhite else StoneMuted
                        )
                    }
                }
            }
        }

        // Lista de productos ya filtrada por ConsultaViewModel
        item {
            Crossfade(
                targetState = consultaVm.productos,
                animationSpec = tween(durationMillis = 250),
                label = "crossfadeProductos"
            ) { productosVisibles ->
                if (productosVisibles.isEmpty()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderWarm, RoundedCornerShape(20.dp)),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
                    ) {
                        Text(
                            text = "No hay productos que coincidan con \"${consultaVm.textoBusqueda}\".",
                            fontSize = 13.sp,
                            color = StoneMuted,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        productosVisibles.forEach { producto ->
                            ProductoItem(
                                producto = producto,
                                cantidad = registroVm.carrito[producto] ?: 0,
                                onAgregar = { registroVm.agregarProducto(producto) },
                                onQuitar = { registroVm.quitarProducto(producto) }
                            )
                        }
                    }
                }
            }
        }

        item {
            ResumenSistemaCard(
                totalClientes = registroVm.totalClientes,
                totalMascotas = registroVm.totalMascotas,
                totalPedidos = registroVm.totalPedidos,
                ultimoCliente = registroVm.ultimoCliente
            )
        }
    }
}

@Composable
fun ProductoItem(
    producto: Producto,
    cantidad: Int,
    onAgregar: () -> Unit,
    onQuitar: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderWarm, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .background(TealBadgeBg, RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = producto.categoria.titulo.uppercase(),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TealTextDark
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = producto.nombre,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = StoneDark
                )
                Text(
                    text = producto.precio.clp(),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AmberDeep
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (cantidad > 0) {
                    OutlinedButton(
                        onClick = onQuitar,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("-", fontWeight = FontWeight.ExtraBold, color = StoneDark)
                    }
                    Text(
                        text = "x$cantidad",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AmberBrand
                    )
                }
                Button(
                    onClick = onAgregar,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldBrand),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Agregar",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ConsultaScreenPreview() {
    AppVeterinariaTheme {
        ConsultaScreen(
            consultaVm = ConsultaViewModel(ProductoRepositoryLocal),
            registroVm = RegistroViewModel(ClienteRepositoryLocal, PedidoRepositoryLocal)
        )
    }
}
