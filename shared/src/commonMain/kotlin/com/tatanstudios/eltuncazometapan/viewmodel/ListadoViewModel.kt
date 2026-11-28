package com.tatanstudios.eltuncazometapan.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tatanstudios.eltuncazometapan.extras.Event
import com.tatanstudios.eltuncazometapan.model.modelos.ModeloCarrito
import com.tatanstudios.eltuncazometapan.model.modelos.ModeloInformacionOrdenParaEnviar
import com.tatanstudios.eltuncazometapan.model.modelos.ModeloInformacionProducto
import com.tatanstudios.eltuncazometapan.model.modelos.ModeloInformacionProductoEditar
import com.tatanstudios.eltuncazometapan.model.modelos.ModeloMenuPrincipal
import com.tatanstudios.eltuncazometapan.model.modelos.ModeloOrdenWhatsapp
import com.tatanstudios.eltuncazometapan.model.modelos.ModeloProductos
import com.tatanstudios.eltuncazometapan.network.ApiService
import com.tatanstudios.eltuncazometapan.extras.CarritoLocal
import com.tatanstudios.eltuncazometapan.model.modelos.ModeloDireccionesArray
import com.tatanstudios.eltuncazometapan.model.modelos.ModeloInformacionProductoEditarArray
import com.tatanstudios.eltuncazometapan.componentes.CustomToasty
import com.tatanstudios.eltuncazometapan.componentes.ToastType

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val MENSAJE_ERROR_CONEXION = "No se pudo conectar. Revisa tu internet e intenta de nuevo"

/**
 * Base para todas las peticiones: reemplaza RxJava (Single + Disposable) y LiveData.
 *
 * - [resultado]: respuesta envuelta en [Event] para consumirla una sola vez.
 * - [isLoading]: estado de carga.
 * - Evita peticiones duplicadas mientras una está en curso.
 * - Reintenta ante fallos de red (antes era `.retry()` infinito; ahora con límite y espera).
 * - Si se define [resultadoError], se emite cuando todos los intentos fallan.
 */
abstract class PeticionViewModel<T>(
    private val reintentos: Int = 3,
    private val resultadoError: (() -> T)? = null,
) : ViewModel() {

    protected val api: ApiService get() = ApiService.instance

    private val _resultado = MutableStateFlow<Event<T>?>(null)
    val resultado: StateFlow<Event<T>?> = _resultado.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    /** true si la última petición falló (sin conexión, error del servidor). Sirve para mostrar "Reintentar". */
    private val _fallo = MutableStateFlow(false)
    val fallo: StateFlow<Boolean> = _fallo.asStateFlow()

    private var job: Job? = null

    protected fun ejecutar(llamada: suspend ApiService.() -> T) {
        if (job?.isActive == true) return
        _isLoading.value = true
        _fallo.value = false
        job = viewModelScope.launch {
            try {
                val respuesta = conReintentos { api.llamada() }
                _resultado.value = Event(respuesta)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _fallo.value = true
                if (resultadoError != null) {
                    _resultado.value = Event(resultadoError.invoke())
                } else {
                    // antes el error se perdía y el botón parecía no hacer nada
                    CustomToasty(null, MENSAJE_ERROR_CONEXION, ToastType.ERROR)
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    private suspend fun <R> conReintentos(bloque: suspend () -> R): R {
        var espera = 1_000L
        repeat(reintentos) {
            try {
                return bloque()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                delay(espera)
                espera *= 2
            }
        }
        return bloque()
    }
}

// ============================ MENÚ ============================

class ListadoMenuPrincipal : PeticionViewModel<ModeloMenuPrincipal>() {
    fun listadoMenuPrincipalRetrofit() = ejecutar { listadoMenuPrincipal() }
}

// ============================ DIRECCIONES (en el teléfono) ============================

/** Campos del formulario de nueva dirección (la dirección se guarda en el teléfono). */
class RegistroNuevaDireccionViewModel : ViewModel() {
    private val _nombre = MutableStateFlow("")
    val nombre: StateFlow<String> = _nombre.asStateFlow()

    private val _direccion = MutableStateFlow("")
    val direccion: StateFlow<String> = _direccion.asStateFlow()

    private val _puntoReferencia = MutableStateFlow("")
    val puntoReferencia: StateFlow<String> = _puntoReferencia.asStateFlow()

    private val _telefono = MutableStateFlow("")
    val telefono: StateFlow<String> = _telefono.asStateFlow()

    fun setNombre(nombre: String) { _nombre.value = nombre }
    fun setDireccion(direccion: String) { _direccion.value = direccion }
    fun setPuntoReferencia(puntoReferencia: String) { _puntoReferencia.value = puntoReferencia }
    fun setTelefono(telefono: String) { _telefono.value = telefono }

    /** id de la dirección que se edita; null = dirección nueva. */
    private val _editandoId = MutableStateFlow<Int?>(null)
    val editandoId: StateFlow<Int?> = _editandoId.asStateFlow()

    fun limpiar() {
        _nombre.value = ""; _direccion.value = ""; _puntoReferencia.value = ""; _telefono.value = ""
        _editandoId.value = null
    }

    /** Llena el formulario con una dirección guardada para editarla. */
    fun cargar(direccion: ModeloDireccionesArray) {
        _nombre.value = direccion.nombre ?: ""
        _telefono.value = direccion.telefono ?: ""
        _direccion.value = direccion.direccion ?: ""
        _puntoReferencia.value = direccion.punto_referencia ?: ""
        _editandoId.value = direccion.id
    }
}

// ============================ PRODUCTOS ============================

class ListadoProductosViewModel : PeticionViewModel<ModeloProductos>() {
    fun listadoProductosRetrofit(idcategoria: Int) = ejecutar { listadoProductos(idcategoria) }
}

class InformacionProductoViewModel : PeticionViewModel<ModeloInformacionProducto>() {
    fun informacionProductoRetrofit(idproducto: Int) = ejecutar { informacionProducto(idproducto) }
}

// ============================ CARRITO (en el teléfono) ============================

/** Precios actuales del carrito local, calculados por el servidor (con envío). */
class ListadoCarritoComprasViewModel : PeticionViewModel<ModeloCarrito>() {
    fun listadoCarritoComprasRetrofit() = ejecutar { verCarrito(CarritoLocal.comoJson()) }
}

/**
 * Para editar una fila del carrito: datos actuales del producto (público) + lo que el cliente
 * había elegido (guardado en el teléfono), con la misma forma que usaba la pantalla.
 */
class InformacionProductoEditadoViewModel : PeticionViewModel<ModeloInformacionProductoEditar>(
    resultadoError = { ModeloInformacionProductoEditar(success = 0) },
) {
    fun informacionProductoEditarRetrofit(idfilacarrito: Int) = ejecutar {
        val fila = CarritoLocal.fila(idfilacarrito) ?: return@ejecutar ModeloInformacionProductoEditar(success = 2)
        val info = informacionProducto(fila.producto)
        val p = info.informacionProducto.firstOrNull()
        if (info.success != 1 || p == null) return@ejecutar ModeloInformacionProductoEditar(success = 3)

        ModeloInformacionProductoEditar(
            success = 1,
            producto = ModeloInformacionProductoEditarArray(
                productoID = p.id,
                nombre = p.nombre,
                descripcion = p.descripcion,
                cantidad = fila.cantidad,
                notaProducto = fila.nota,
                imagen = p.imagen,
                precio = p.precio,
                utilizaNota = p.utilizaNota,
                nota = p.nota,
                utilizaImagen = p.utilizaImagen,
            ),
            modificadores = info.modificadores,
            seleccion = fila.seleccion(),
        )
    }
}

class InformacionOrdenParaEnviarViewModel : PeticionViewModel<ModeloInformacionOrdenParaEnviar>() {
    fun informacionOrdenParaEnviarRetrofit() = ejecutar { verOrden(CarritoLocal.comoJson()) }
}

class EnviarOrdenWhatsappViewModel : PeticionViewModel<ModeloOrdenWhatsapp>(reintentos = 1) {
    fun enviarOrdenWhatsappRetrofit(direccion: ModeloDireccionesArray, nota: String?) = ejecutar {
        enviarOrdenWhatsapp(
            carritoJson = CarritoLocal.comoJson(),
            nombre = direccion.nombre ?: "",
            telefono = direccion.telefono ?: "",
            direccion = direccion.direccion ?: "",
            referencia = direccion.punto_referencia,
            nota = nota?.ifBlank { null },
        )
    }
}
