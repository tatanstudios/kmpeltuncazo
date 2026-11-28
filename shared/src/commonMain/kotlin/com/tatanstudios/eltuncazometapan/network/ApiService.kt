package com.tatanstudios.eltuncazometapan.network

import com.tatanstudios.eltuncazometapan.model.modelos.ModeloCarrito
import com.tatanstudios.eltuncazometapan.model.modelos.ModeloInformacionOrdenParaEnviar
import com.tatanstudios.eltuncazometapan.model.modelos.ModeloInformacionProducto
import com.tatanstudios.eltuncazometapan.model.modelos.ModeloMenuPrincipal
import com.tatanstudios.eltuncazometapan.model.modelos.ModeloOrdenWhatsapp
import com.tatanstudios.eltuncazometapan.model.modelos.ModeloProductos
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.forms.submitForm
import io.ktor.http.ParametersBuilder
import io.ktor.http.parameters

/**
 * Endpoints de la API Laravel (routes/api.php). Todos son POST form-urlencoded,
 * igual que en la versión Retrofit, pero como funciones suspend multiplataforma.
 */
class ApiService(private val client: HttpClient = createHttpClient()) {

    private suspend inline fun <reified T> post(
        path: String,
        crossinline campos: ParametersBuilder.() -> Unit,
    ): T = client.submitForm(url = path, formParameters = parameters { campos() }).body()

    /** Retrofit omitía los @Field con valor null; replicamos ese comportamiento. */
    private fun ParametersBuilder.opcional(nombre: String, valor: String?) {
        if (valor != null) append(nombre, valor)
    }

    // ---------------- MENÚ Y PRODUCTOS (públicos) ----------------

    /** La API pide "id" aunque ya no hay clientes: se manda 0. */
    suspend fun listadoMenuPrincipal(id: String = "0"): ModeloMenuPrincipal =
        post("cliente/lista/servicios-bloque") { append("id", id) }

    suspend fun listadoProductos(idcategoria: Int): ModeloProductos =
        post("cliente/servicios/listado/menu") { append("categoria", idcategoria.toString()) }

    suspend fun informacionProducto(idproducto: Int): ModeloInformacionProducto =
        post("cliente/informacion/producto") { append("productoid", idproducto.toString()) }

    // ---------------- PEDIDO POR WHATSAPP (sin cuenta) ----------------
    // El carrito vive en el teléfono y se manda como JSON; el servidor calcula precios y envío.

    suspend fun verCarrito(carritoJson: String): ModeloCarrito =
        post("publico/carrito/ver") { append("carrito", carritoJson) }

    suspend fun verOrden(carritoJson: String): ModeloInformacionOrdenParaEnviar =
        post("publico/orden/ver") { append("carrito", carritoJson) }

    suspend fun enviarOrdenWhatsapp(
        carritoJson: String,
        nombre: String,
        telefono: String,
        direccion: String,
        referencia: String?,
        nota: String?,
    ): ModeloOrdenWhatsapp = post("publico/orden/whatsapp") {
        append("carrito", carritoJson)
        append("nombre", nombre)
        append("telefono", telefono)
        append("direccion", direccion)
        opcional("referencia", referencia)
        opcional("nota", nota)
    }

    companion object {
        /** Instancia única compartida por toda la app (como RetrofitBuilder.getApiService()). */
        val instance: ApiService by lazy { ApiService() }
    }
}

