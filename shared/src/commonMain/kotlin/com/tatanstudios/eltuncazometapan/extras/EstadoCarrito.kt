package com.tatanstudios.eltuncazometapan.extras

import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Cantidad de productos en el carrito (guardado en el teléfono), para el contador del botón.
 * La actualiza [CarritoLocal] cada vez que cambia el carrito.
 */
object EstadoCarrito {
    val cantidad = MutableStateFlow(0)
}
