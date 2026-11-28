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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.tatanstudios.eltuncazometapan.ui.theme.AppColors
import org.jetbrains.compose.resources.stringResource
import com.tatanstudios.eltuncazometapan.model.rutas.Routes
import com.tatanstudios.eltuncazometapan.vistas.opciones.menu.MenuPrincipalScreen
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.sp
import com.tatanstudios.eltuncazometapan.extras.EstadoCarrito
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Pantalla principal: menú con barra inferior (Menú / Carrito).
 * Sin cuenta de cliente ni órdenes: el pedido se envía por WhatsApp desde el carrito.
 */
@Composable
fun PrincipalScreen(navController: NavHostController) {
    val scope = rememberCoroutineScope()
    var canClickCart by remember { mutableStateOf(true) }

    val openCart = {
        if (canClickCart) {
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

    // contador de productos del carrito (guardado en el teléfono)
    val cantidadCarrito by EstadoCarrito.cantidad.collectAsState()

    Scaffold(
        bottomBar = {
            BottomAppBarWithCart(
                cantidadCarrito = cantidadCarrito,
                onCartClick = openCart
            )
        }
    ) { innerPadding ->
        MenuPrincipalScreen(
            navController = navController,
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding() + 72.dp
            )
        )
    }
}

@Composable
fun BottomAppBarWithCart(
    cantidadCarrito: Int,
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
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = painterResource(Res.drawable.icono_comida),
                    contentDescription = stringResource(Res.string.menu),
                    tint = AppColors.colorAppPrimary
                )
                Text(
                    text = stringResource(Res.string.menu),
                    color = AppColors.colorAppPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onCartClick() }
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



