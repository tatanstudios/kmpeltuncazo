package com.tatanstudios.eltuncazometapan.vistas.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.savedstate.read
import com.tatanstudios.eltuncazometapan.extras.CarritoLocal
import com.tatanstudios.eltuncazometapan.extras.TokenManager
import com.tatanstudios.eltuncazometapan.extras.migrarPreferenciasAntiguas
import com.tatanstudios.eltuncazometapan.model.rutas.Routes
import com.tatanstudios.eltuncazometapan.vistas.opciones.direcciones.MisDireccionesScreen
import com.tatanstudios.eltuncazometapan.vistas.principal.PrincipalScreen
import com.tatanstudios.eltuncazometapan.vistas.principal.carrito.CarritoComprasScreen
import com.tatanstudios.eltuncazometapan.vistas.principal.carrito.EditarProductoScreen
import com.tatanstudios.eltuncazometapan.vistas.principal.productos.ElegirProductoScreen
import com.tatanstudios.eltuncazometapan.vistas.principal.productos.EnviarOrdenScreen
import com.tatanstudios.eltuncazometapan.vistas.principal.productos.ListadoProductosScreen
import kotlinx.coroutines.flow.first


// *** RUTAS DE NAVEGACION ***
// La app no tiene cuenta de cliente: abre en el menú, el carrito y las direcciones se guardan
// en el teléfono y el pedido se envía por WhatsApp.
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    var preferenciasListas by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        migrarPreferenciasAntiguas()
        // quien venía de la versión con cuenta: se cierra esa sesión (también en OneSignal)
        if (TokenManager.idUsuario.first().isNotEmpty() || TokenManager.token.first().isNotEmpty()) {
            TokenManager.deletePreferences()
        }
        CarritoLocal.refrescarContador()
        preferenciasListas = true
    }

    if (!preferenciasListas) {
        Box(modifier = Modifier.fillMaxSize().background(Color.White))
        return
    }

    NavHost(navController = navController, startDestination = Routes.VistaPrincipal.route) {

        // PRINCIPAL
        composable(
            route = Routes.VistaPrincipal.route, // "principal/{selectedScreenVar}"
            arguments = listOf(
                navArgument("selectedScreenVar") {
                    type = NavType.StringType
                    defaultValue = "menu"
                }
            )
        ) {
            PrincipalScreen(navController = navController)
        }

        // VISTA MIS DIRECCIONES
        composable(
            route = Routes.VistaMisDirecciones.route,
            arguments = listOf(navArgument("estadoBoton") { type = NavType.IntType })
        ) { backStackEntry ->
            val estadoBoton = backStackEntry.arguments?.read { getIntOrNull("estadoBoton") } ?: 0
            MisDireccionesScreen(navController = navController, estadoBotonAtras = estadoBoton)
        }

        // VISTA LISTADO DE PRODUCTOS
        composable(
            route = Routes.VistaListadoProductos.route,
            arguments = listOf(navArgument("idcategoria") { type = NavType.IntType })
        ) { backStackEntry ->
            val idCategoria = backStackEntry.arguments?.read { getIntOrNull("idcategoria") } ?: 0
            ListadoProductosScreen(navController = navController, idCategoria = idCategoria)
        }

        // VISTA INFORMACION PRODUCTO
        composable(Routes.VistaInformacionProducto.route) { backStackEntry ->
            val idproducto = backStackEntry.arguments?.read { getStringOrNull("idproducto") }?.toIntOrNull() ?: 0
            ElegirProductoScreen(navController = navController, idProducto = idproducto)
        }

        // VISTA CARRITO DE COMPRAS
        composable(Routes.VistaCarrito.route) { CarritoComprasScreen(navController) }

        // VISTA EDITAR UNA FILA DEL CARRITO
        composable(Routes.VistaEditarProducto.route) { backStackEntry ->
            val idfilaCarrito = backStackEntry.arguments?.read { getStringOrNull("idfilacarrito") }?.toIntOrNull() ?: 0
            EditarProductoScreen(navController = navController, idfilaCarrito)
        }

        // VISTA ENVIAR ORDEN (WhatsApp)
        composable(Routes.VistaEnviarOrden.route) { EnviarOrdenScreen(navController) }
    }
}
