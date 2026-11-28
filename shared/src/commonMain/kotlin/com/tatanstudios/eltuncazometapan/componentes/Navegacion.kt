package com.tatanstudios.eltuncazometapan.componentes

import androidx.navigation.NavController
import com.tatanstudios.eltuncazometapan.model.rutas.Routes

/** Vuelve al menú principal dejando una pila de navegación limpia (ej. después de enviar el pedido). */
fun navegarAlMenuPrincipal(navController: NavController) {
    navController.navigate(Routes.VistaPrincipal.createRoute("menu")) {
        popUpTo(0) { inclusive = true }
        launchSingleTop = true
    }
}
