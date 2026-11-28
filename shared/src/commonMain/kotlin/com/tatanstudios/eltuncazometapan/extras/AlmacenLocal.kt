package com.tatanstudios.eltuncazometapan.extras

import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.tatanstudios.eltuncazometapan.model.modelos.ModeloDireccionesArray
import com.tatanstudios.eltuncazometapan.model.modelos.ModeloSeleccionOpcion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/*
 * La app no tiene cuenta de cliente: el carrito y las direcciones se guardan en el teléfono
 * (DataStore, como JSON). El servidor solo calcula precios y arma el mensaje de WhatsApp.
 */

private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

/** Una fila del carrito. Lo que se manda al servidor (sin precios: los calcula él). */
@Serializable
data class ItemCarrito(
    @SerialName("fila") val fila: Int,             // id local de la fila
    @SerialName("producto") val producto: Int,
    @SerialName("cantidad") val cantidad: Int,
    @SerialName("nota") val nota: String? = null,
    @SerialName("opciones") val opciones: String = "", // "idOpcion:cantidad,idOpcion:cantidad"
) {
    /** Opciones guardadas en el formato que usan las pantallas de modificadores. */
    fun seleccion(): List<ModeloSeleccionOpcion> =
        opciones.split(',').mapNotNull { par ->
            val partes = par.trim().split(':')
            val id = partes.getOrNull(0)?.toIntOrNull() ?: return@mapNotNull null
            val cantidad = partes.getOrNull(1)?.toIntOrNull() ?: 1
            if (id > 0 && cantidad > 0) ModeloSeleccionOpcion(idOpcion = id, cantidad = cantidad) else null
        }
}

object CarritoLocal {

    private val KEY = stringPreferencesKey("CARRITO_LOCAL")

    val items: Flow<List<ItemCarrito>> = dataStore.data.map { leer(it[KEY]) }

    private fun leer(texto: String?): List<ItemCarrito> =
        if (texto.isNullOrBlank()) emptyList()
        else runCatching { json.decodeFromString<List<ItemCarrito>>(texto) }.getOrDefault(emptyList())

    private suspend fun guardar(cambio: (List<ItemCarrito>) -> List<ItemCarrito>) {
        dataStore.edit { prefs ->
            val nuevo = cambio(leer(prefs[KEY]))
            prefs[KEY] = json.encodeToString(nuevo)
            EstadoCarrito.cantidad.value = nuevo.sumOf { it.cantidad }
        }
    }

    suspend fun lista(): List<ItemCarrito> = items.first()

    suspend fun fila(fila: Int): ItemCarrito? = lista().firstOrNull { it.fila == fila }

    /** Carrito como JSON para mandarlo al servidor. */
    suspend fun comoJson(): String = json.encodeToString(lista())

    /** Si ya hay una fila igual (mismo producto, opciones y nota) se suma la cantidad. */
    suspend fun agregar(producto: Int, cantidad: Int, nota: String?, opciones: String) = guardar { actual ->
        val notaLimpia = nota?.trim()?.ifBlank { null }
        val igual = actual.firstOrNull { it.producto == producto && it.opciones == opciones && it.nota == notaLimpia }
        if (igual != null) {
            actual.map { if (it.fila == igual.fila) it.copy(cantidad = (it.cantidad + cantidad).coerceAtMost(99)) else it }
        } else {
            val siguiente = (actual.maxOfOrNull { it.fila } ?: 0) + 1
            actual + ItemCarrito(siguiente, producto, cantidad.coerceIn(1, 99), notaLimpia, opciones)
        }
    }

    suspend fun actualizar(fila: Int, cantidad: Int, nota: String?, opciones: String) = guardar { actual ->
        actual.map {
            if (it.fila == fila) it.copy(cantidad = cantidad.coerceIn(1, 99), nota = nota?.trim()?.ifBlank { null }, opciones = opciones)
            else it
        }
    }

    suspend fun quitar(fila: Int) = guardar { actual -> actual.filterNot { it.fila == fila } }

    suspend fun vaciar() = guardar { emptyList() }

    /** Pone el contador del botón del carrito al día (al abrir la app). */
    suspend fun refrescarContador() {
        EstadoCarrito.cantidad.value = lista().sumOf { it.cantidad }
    }
}

object DireccionesLocal {

    private val KEY = stringPreferencesKey("DIRECCIONES_LOCAL")

    val lista: Flow<List<ModeloDireccionesArray>> = dataStore.data.map { leer(it[KEY]) }

    private fun leer(texto: String?): List<ModeloDireccionesArray> =
        if (texto.isNullOrBlank()) emptyList()
        else runCatching { json.decodeFromString<List<ModeloDireccionesArray>>(texto) }.getOrDefault(emptyList())

    private suspend fun guardar(cambio: (List<ModeloDireccionesArray>) -> List<ModeloDireccionesArray>) {
        dataStore.edit { prefs ->
            var nueva = cambio(leer(prefs[KEY]))
            // siempre queda una elegida si hay direcciones
            if (nueva.isNotEmpty() && nueva.none { it.seleccionado == 1 }) {
                nueva = nueva.mapIndexed { i, d -> d.copy(seleccionado = if (i == 0) 1 else 0) }
            }
            prefs[KEY] = json.encodeToString(nueva)
        }
    }

    /** Dirección de entrega elegida (o null si no hay ninguna). */
    suspend fun elegida(): ModeloDireccionesArray? = lista.first().firstOrNull { it.seleccionado == 1 }

    /** La nueva dirección queda como la elegida. */
    suspend fun agregar(nombre: String, telefono: String, direccion: String, referencia: String?) = guardar { actual ->
        val id = (actual.maxOfOrNull { it.id } ?: 0) + 1
        actual.map { it.copy(seleccionado = 0) } + ModeloDireccionesArray(
            id = id,
            nombre = nombre.trim(),
            direccion = direccion.trim(),
            punto_referencia = referencia?.trim()?.ifBlank { null },
            telefono = telefono.trim(),
            seleccionado = 1,
        )
    }

    /** Cambia los datos de una dirección (sigue elegida o no, como estaba). */
    suspend fun actualizar(id: Int, nombre: String, telefono: String, direccion: String, referencia: String?) = guardar { actual ->
        actual.map {
            if (it.id == id) it.copy(
                nombre = nombre.trim(),
                telefono = telefono.trim(),
                direccion = direccion.trim(),
                punto_referencia = referencia?.trim()?.ifBlank { null },
            ) else it
        }
    }

    suspend fun seleccionar(id: Int) = guardar { actual -> actual.map { it.copy(seleccionado = if (it.id == id) 1 else 0) } }

    suspend fun borrar(id: Int) = guardar { actual -> actual.filterNot { it.id == id } }
}
