package com.tatanstudios.eltuncazometapan.vistas.principal

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.tatanstudios.eltuncazometapan.resources.*
import androidx.compose.material.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.tatanstudios.eltuncazometapan.ui.theme.AppColors
import org.jetbrains.compose.resources.stringResource
import com.tatanstudios.eltuncazometapan.model.rutas.Routes
import com.tatanstudios.eltuncazometapan.componentes.ModalIniciarSesion
import com.tatanstudios.eltuncazometapan.componentes.haySesion
import com.tatanstudios.eltuncazometapan.vistas.opciones.menu.MenuPrincipalScreen
import com.tatanstudios.eltuncazometapan.vistas.principal.ordenes.ListadoOrdenesScreen
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.sp
import com.tatanstudios.eltuncazometapan.extras.EstadoCarrito
import androidx.compose.ui.draw.alpha
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PrincipalScreen(navController: NavHostController, selectedScreenVar: String) {
    // ✅ Cambio principal: usar selectedScreenVar directamente como valor inicial
    // sin usar selectedScreenVar como key en rememberSaveable
    var selectedScreen by rememberSaveable { mutableStateOf(selectedScreenVar) }

    // ✅ Agregar LaunchedEffect para sincronizar cuando cambie selectedScreenVar
    LaunchedEffect(selectedScreenVar) {
        selectedScreen = selectedScreenVar
    }

    val scope = rememberCoroutineScope()
    var canClickCart by remember { mutableStateOf(true) }

    // sin sesión, el carrito y las órdenes piden iniciar sesión
    val sesion = haySesion()
    var mensajeIniciarSesion by remember { mutableStateOf<String?>(null) }
    val stringSesionCarrito = stringResource(Res.string.inicia_sesion_para_carrito)
    val stringSesionOrdenes = stringResource(Res.string.inicia_sesion_para_ordenes)

    // solo WhatsApp (modo 2): los pedidos no quedan en el panel, no hay órdenes que mostrar.
    // Mientras carga el menú: carrito a la derecha (bloqueado) y sin botón central.
    // Al cargar se acomoda según el modo del panel: con orden normal / ambas el carrito
    // pasa al centro y aparece "Órdenes"; solo WhatsApp se queda como está.
    val modoPedido by EstadoCarrito.modoPedido.collectAsState()
    val menuCargado by EstadoCarrito.menuCargado.collectAsState()
    val bloqueado = !menuCargado
    val mostrarOrdenes = menuCargado && modoPedido != 2
    val carritoEnBarra = !mostrarOrdenes

    // si se cierra sesión (o el panel cambia a solo WhatsApp) estando en "ordenes", se vuelve al menú
    LaunchedEffect(sesion, menuCargado, modoPedido) {
        val soloWhatsapp = menuCargado && modoPedido == 2
        if ((!sesion || soloWhatsapp) && selectedScreen == "ordenes") selectedScreen = "menu"
    }

    val openCart = {
        if (bloqueado) {
            // aún cargando el menú: no hace nada
        } else if (!sesion) {
            mensajeIniciarSesion = stringSesionCarrito
        } else if (canClickCart) {
            canClickCart = false
            navController.navigate(Routes.VistaCarrito.route) {
                launchSingleTop = true
            }
            scope.launch {
                delay(500)
                canClickCart = true
            }
        }
    }

    // contador de productos en el carrito (se actualiza al cargar el menú)
    val cantidadCarrito by EstadoCarrito.cantidad.collectAsState()
    val contadorCarrito = if (sesion) cantidadCarrito else 0

    Scaffold(
        bottomBar = {
            BottomAppBarWithCart(
                selectedScreen = selectedScreen,
                mostrarOrdenes = mostrarOrdenes,
                carritoEnBarra = carritoEnBarra,
                bloqueado = bloqueado,
                cantidadCarrito = contadorCarrito,
                onMenuClick = { selectedScreen = "menu" },
                onOrdersClick = {
                    if (bloqueado) {
                        // aún cargando el menú: no hace nada
                    } else if (sesion) selectedScreen = "ordenes" else mensajeIniciarSesion = stringSesionOrdenes
                },
                onCartClick = openCart
            )
        },
        floatingActionButton = {
            // solo WhatsApp: el carrito va en la barra (donde estaba "Órdenes"), sin botón central
            if (!carritoEnBarra) Box(Modifier.alpha(if (bloqueado) 0.4f else 1f)) {
                FloatingActionButton(
                    onClick = openCart,
                    backgroundColor = Color.White,
                    elevation = FloatingActionButtonDefaults.elevation(8.dp),
                    shape = CircleShape
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = if (cantidadCarrito > 0) "Carrito, $cantidadCarrito productos" else "Carrito",
                        tint = AppColors.colorAppPrimary
                    )
                }
                BadgeCarrito(
                    cantidad = contadorCarrito,
                    modifier = Modifier.align(Alignment.TopEnd).offset(x = 4.dp, y = (-4).dp)
                )
            }
        },
        floatingActionButtonPosition = FabPosition.Center,
        isFloatingActionButtonDocked = true
    ) { innerPadding ->
        when (selectedScreen) {
            "menu" -> MenuPrincipalScreen(
                navController = navController,
                contentPadding = PaddingValues(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding() + 72.dp
                )
            )
            "ordenes" -> {
                ListadoOrdenesScreen(navController)
            }
        }
    }

    mensajeIniciarSesion?.let { mensaje ->
        ModalIniciarSesion(
            showDialog = true,
            mensaje = mensaje,
            navController = navController,
            onDismiss = { mensajeIniciarSesion = null }
        )
    }
}

@Composable
fun BottomAppBarWithCart(
    selectedScreen: String,
    mostrarOrdenes: Boolean,
    carritoEnBarra: Boolean,
    bloqueado: Boolean,
    cantidadCarrito: Int,
    onMenuClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onCartClick: () -> Unit
) {

    BottomAppBar(
        backgroundColor = Color.Transparent,
        elevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)                     // fondo blanco
            .windowInsetsPadding(WindowInsets.navigationBars) // y lo extiende a la zona del gesto
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onMenuClick() }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val isSelected = selectedScreen == "menu"
                Icon(
                    painter = painterResource(Res.drawable.icono_comida),
                    contentDescription = stringResource(Res.string.menu),
                    tint = if (isSelected)
                        AppColors.colorAppPrimary
                    else
                        Color.Gray
                )
                Text(
                    text = stringResource(Res.string.menu),
                    color = if (isSelected) AppColors.colorAppPrimary else Color.Gray,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
            }

            if (carritoEnBarra) {
                // cargando o solo WhatsApp: el carrito va a la derecha (bloqueado mientras carga)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .alpha(if (bloqueado) 0.4f else 1f)
                        .clickable(enabled = !bloqueado) { onCartClick() }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = if (cantidadCarrito > 0) "Carrito, $cantidadCarrito productos" else "Carrito",
                            tint = Color.Gray
                        )
                        BadgeCarrito(
                            cantidad = cantidadCarrito,
                            modifier = Modifier.align(Alignment.TopEnd).offset(x = 12.dp, y = (-8).dp)
                        )
                    }
                    Text(
                        text = stringResource(Res.string.carrito),
                        color = Color.Gray,
                        fontWeight = FontWeight.Normal
                    )
                }
                return@Row
            }

            Spacer(modifier = Modifier.weight(1f)) // espacio del FAB

            if (!mostrarOrdenes) return@Row

            // mientras carga el menú se ve pero bloqueado (no se puede tocar)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .alpha(if (bloqueado) 0.4f else 1f)
                    .clickable(enabled = !bloqueado) { onOrdersClick() }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val isSelected = selectedScreen == "ordenes"
                Icon(
                    painter = painterResource(Res.drawable.icono_comida),
                    contentDescription = stringResource(Res.string.ordenes),
                    tint = if (isSelected) AppColors.colorAppPrimary else Color.Gray
                )
                Text(
                    text = stringResource(Res.string.ordenes),
                    color = if (isSelected) AppColors.colorAppPrimary else Color.Gray,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

/** Círculo rojo con la cantidad de productos del carrito (no se muestra con 0). */
@Composable
private fun BadgeCarrito(cantidad: Int, modifier: Modifier = Modifier) {
    if (cantidad <= 0) return
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 22.dp, minHeight = 22.dp)
            .clip(CircleShape)
            .background(Color(0xFFE53935))
            .padding(horizontal = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (cantidad > 99) "99+" else cantidad.toString(),
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}



