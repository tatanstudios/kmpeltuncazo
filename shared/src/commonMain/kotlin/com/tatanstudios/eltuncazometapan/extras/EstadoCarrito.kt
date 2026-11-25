package com.tatanstudios.eltuncazometapan.extras

import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Cantidad de productos en el carrito, para el contador del botón del carrito.
 * Se actualiza cada vez que se carga el menú (al abrir la app y al volver a él).
 */
object EstadoCarrito {
    val cantidad = MutableStateFlow(0)

    /**
     * Cómo se envían los pedidos según el panel: 1 = solo orden normal, 2 = solo WhatsApp,
     * 3 = ambas. Con 2 no hay órdenes que ver, así que se oculta el botón "Órdenes".
     */
    val modoPedido = MutableStateFlow(1)
}
