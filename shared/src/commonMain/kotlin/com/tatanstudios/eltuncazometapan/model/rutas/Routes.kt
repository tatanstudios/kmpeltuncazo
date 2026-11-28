package com.tatanstudios.eltuncazometapan.model.rutas

/** Pantallas de la app (sin cuenta de cliente: menú, productos, carrito, direcciones y envío por WhatsApp). */
sealed class Routes(val route: String) {

    object VistaPrincipal : Routes("principal/{selectedScreenVar}") {
        fun createRoute(selectedScreenVar: String) = "principal/$selectedScreenVar"
    }

    // VISTA MIS DIRECCIONES (guardadas en el teléfono)
    object VistaMisDirecciones : Routes("vistaMisDirecciones/{estadoBoton}") {
        fun createRoute(estadoBoton: Int) = "vistaMisDirecciones/$estadoBoton"
    }

    // VISTA LISTADO PRODUCTOS
    object VistaListadoProductos : Routes("vistaListadoProductos/{idcategoria}") {
        fun createRoute(idcategoria: Int) = "vistaListadoProductos/$idcategoria"
    }

    // VISTA INFORMACION DE UN PRODUCTO
    object VistaInformacionProducto : Routes("vistaInformacionProducto/{idproducto}") {
        fun createRoute(idproducto: Int) = "vistaInformacionProducto/$idproducto"
    }

    // VISTA CARRITO COMPRAS
    object VistaCarrito : Routes("carrito")

    // VISTA PARA EDITAR PRODUCTO (fila del carrito local)
    object VistaEditarProducto : Routes("vistaInformacionProductoEditar/{idfilacarrito}") {
        fun createRoute(idfilacarrito: Int) = "vistaInformacionProductoEditar/$idfilacarrito"
    }

    // VISTA PARA ENVIAR LA ORDEN POR WHATSAPP
    object VistaEnviarOrden : Routes("vistaEnviarOrden")
}
