package com.tatanstudios.eltuncazometapan.vistas.principal.productos

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil3.compose.LocalPlatformContext
import com.tatanstudios.eltuncazometapan.componentes.AvisoEstadoLocal
import com.tatanstudios.eltuncazometapan.componentes.BarraToolbarColor
import com.tatanstudios.eltuncazometapan.componentes.CustomModal1BotonTitulo
import com.tatanstudios.eltuncazometapan.componentes.CustomModal2Botones
import com.tatanstudios.eltuncazometapan.componentes.CustomToasty
import com.tatanstudios.eltuncazometapan.componentes.LoadingModal
import com.tatanstudios.eltuncazometapan.componentes.ToastType
import com.tatanstudios.eltuncazometapan.componentes.navegarAlMenuPrincipal
import com.tatanstudios.eltuncazometapan.extras.TokenManager
import com.tatanstudios.eltuncazometapan.extras.getVersionName
import com.tatanstudios.eltuncazometapan.model.modelos.ModeloInformacionOrdenParaEnviar
import com.tatanstudios.eltuncazometapan.model.modelos.ModeloResumenProductoOrden
import com.tatanstudios.eltuncazometapan.model.rutas.Routes
import com.tatanstudios.eltuncazometapan.resources.*
import com.tatanstudios.eltuncazometapan.ui.theme.AppColors
import com.tatanstudios.eltuncazometapan.viewmodel.EnviarOrdenWhatsappViewModel
import com.tatanstudios.eltuncazometapan.viewmodel.InformacionOrdenParaEnviarViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.gestures.detectTapGestures
import com.tatanstudios.eltuncazometapan.model.modelos.ModeloDireccionesArray
import com.tatanstudios.eltuncazometapan.extras.DireccionesLocal
import com.tatanstudios.eltuncazometapan.extras.CarritoLocal

private val colorFondo = Color(0xFFF6F4FA)
private val colorTexto = Color(0xFF1F1B24)
private val colorAviso = Color(0xFFE65100)
private val colorAvisoFondo = Color(0xFFFFF3E0)
private val colorWhatsapp = Color(0xFF25D366)

@Composable
fun EnviarOrdenScreen(
    navController: NavHostController,
    viewModel: InformacionOrdenParaEnviarViewModel = viewModel { InformacionOrdenParaEnviarViewModel() },
    viewModelWhatsapp: EnviarOrdenWhatsappViewModel = viewModel { EnviarOrdenWhatsappViewModel() },
) {
    val ctx = LocalPlatformContext.current
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current

    val isLoadingWhatsapp by viewModelWhatsapp.isLoading.collectAsState()
    val resultadoWhatsapp by viewModelWhatsapp.resultado.collectAsState()

    // WhatsApp: confirmar antes de abrir y preguntar al volver si ya se envió
    var showModalWhatsapp by remember { mutableStateOf(false) }
    var showModalWhatsappEnviado by remember { mutableStateOf(false) }

    val isLoading by viewModel.isLoading.collectAsState()
    val resultado by viewModel.resultado.collectAsState()
    var info by remember { mutableStateOf<ModeloInformacionOrdenParaEnviar?>(null) }
    var nota by remember { mutableStateOf("") }

    // dirección de entrega elegida (guardada en el teléfono)
    var direccion by remember { mutableStateOf<ModeloDireccionesArray?>(null) }

    // avisos (cerrado, mínimo, etc.)
    var showModalAviso by remember { mutableStateOf(false) }
    var modalTitulo by remember { mutableStateOf("") }
    var modalMensaje by remember { mutableStateOf("") }
    var avisoSinDireccion by remember { mutableStateOf(false) }

    // se recarga al volver (por ejemplo, después de agregar o cambiar la dirección)
    LifecycleResumeEffect(Unit) {
        scope.launch { direccion = DireccionesLocal.elegida() }
        viewModel.informacionOrdenParaEnviarRetrofit()
        onPauseOrDispose { }
    }

    val datos = info
    val localAbierto = datos?.abierto != 0
    val productosOk = datos?.minimo == 1
    val puedeOrdenar = productosOk && localAbierto && direccion != null
    val irADirecciones = {
        navController.navigate(Routes.VistaMisDirecciones.createRoute(0)) { launchSingleTop = true }
    }

    // en iPhone el teclado no trae botón para ocultarse: se cierra con "Listo" o tocando fuera
    val focusManager = LocalFocusManager.current

    Scaffold(
        containerColor = colorFondo,
        topBar = {
            BarraToolbarColor(
                navController,
                stringResource(Res.string.enviar_orden),
                AppColors.colorAppPrimary
            )
        },
        bottomBar = {
            if (datos != null) {
                // los pedidos se envían solo por WhatsApp
                BarraConfirmar(
                    total = "$" + (datos.total ?: ""),
                    habilitado = puedeOrdenar,
                    avisoCerrado = when {
                        !localAbierto -> "El local está cerrado"
                        direccion == null -> "Agrega una dirección de entrega"
                        else -> null
                    },
                    mostrarNormal = false,
                    mostrarWhatsapp = true,
                    onConfirmar = { },
                    onWhatsapp = { focusManager.clearFocus(); showModalWhatsapp = true }
                )
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .pointerInput(Unit) { detectTapGestures { focusManager.clearFocus() } }
        ) {
            if (datos != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // ── estado del local (igual que en el menú) ──
                    if (!datos.estadoTexto.isNullOrBlank()) {
                        AvisoEstadoLocal(
                            abierto = localAbierto,
                            texto = datos.estadoTexto,
                            detalle = if (localAbierto) null else datos.estadoDetalle
                        )
                    }

                    // ── productos que no se pueden pedir (desactivados u opciones que cambiaron) ──
                    if (!productosOk) {
                        AvisoCarrito(
                            mensaje = datos.mensaje ?: "Revisa tu carrito: hay productos que no se pueden pedir.",
                            onRevisar = { navController.popBackStack() }
                        )
                    }

                    // ── resumen del pedido ──
                    Tarjeta(icono = Icons.Filled.ReceiptLong, titulo = stringResource(Res.string.orden_tu_pedido)) {
                        datos.productos.forEachIndexed { i, producto ->
                            if (i > 0) HorizontalDivider(color = Color(0xFFF0EEF4), modifier = Modifier.padding(vertical = 8.dp))
                            FilaResumen(producto)
                        }

                        HorizontalDivider(color = Color(0xFFE3E0EA), modifier = Modifier.padding(top = 12.dp, bottom = 10.dp))

                        // subtotal y envío
                        val cobraEnvio = (datos.envio?.toDoubleOrNull() ?: 0.0) > 0.0
                        FilaMontoOrden(stringResource(Res.string.subtotal), "$" + (datos.subtotal ?: ""))
                        FilaMontoOrden("Envío", if (cobraEnvio) "$" + datos.envio else "Gratis", if (cobraEnvio) colorTexto else AppColors.colorVerde)
                        if (cobraEnvio && !datos.envioTexto.isNullOrBlank()) {
                            Text(
                                text = datos.envioTexto,
                                style = MaterialTheme.typography.bodySmall,
                                color = colorAviso,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                        Spacer(Modifier.height(4.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stringResource(Res.string.total),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colorTexto,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "$" + (datos.total ?: ""),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.colorAppPrimary
                            )
                        }
                    }

                    // ── dirección de entrega (guardada en el teléfono) ──
                    val dir = direccion
                    Tarjeta(
                        icono = Icons.Filled.LocationOn,
                        titulo = stringResource(Res.string.direccion_de_entrega),
                        accion = if (dir != null) stringResource(Res.string.orden_cambiar) else null,
                        onAccion = irADirecciones
                    ) {
                        if (dir == null) {
                            Text(
                                text = "¿A dónde llevamos tu orden?",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Gray
                            )
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = irADirecciones,
                                shape = RoundedCornerShape(26.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AppColors.colorAppPrimary)
                            ) {
                                Text("Agregar dirección", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Text(
                                text = dir.nombre ?: "",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colorTexto
                            )
                            if (!dir.telefono.isNullOrBlank()) {
                                Text(
                                    text = dir.telefono,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.Gray
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = dir.direccion ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colorTexto
                            )
                            if (!dir.punto_referencia.isNullOrBlank()) {
                                Text(
                                    text = stringResource(Res.string.punto_referencia) + ": " + dir.punto_referencia,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                    }

                    // ── nota para la orden ──
                    Tarjeta(icono = Icons.AutoMirrored.Filled.Notes, titulo = stringResource(Res.string.orden_nota_titulo)) {
                        OutlinedTextField(
                            value = nota,
                            onValueChange = { nota = it.take(300) },
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                            placeholder = { Text(stringResource(Res.string.orden_nota_ejemplo), color = Color.Gray) },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AppColors.colorAppPrimary,
                                unfocusedBorderColor = Color(0xFFDAD6E3),
                                cursorColor = AppColors.colorAppPrimary,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                            ),
                            supportingText = {
                                Text(
                                    text = "${nota.length}/300",
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.End,
                                    color = Color.Gray
                                )
                            }
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                }
            }

            // ── modales ──
            if (showModalAviso) {
                CustomModal1BotonTitulo(
                    showModalAviso,
                    modalTitulo,
                    modalMensaje,
                    onDismiss = {
                        showModalAviso = false
                        if (avisoSinDireccion) {
                            avisoSinDireccion = false
                            irADirecciones()
                        }
                    }
                )
            }

            if (showModalWhatsapp) {
                CustomModal2Botones(
                    showDialog = true,
                    titulo = stringResource(Res.string.enviar_por_whatsapp),
                    message = stringResource(Res.string.orden_whatsapp_pregunta),
                    icono = Icons.AutoMirrored.Filled.Send,
                    colorAceptar = colorWhatsapp,
                    onDismiss = { showModalWhatsapp = false },
                    onAccept = {
                        showModalWhatsapp = false
                        val d = direccion
                        if (d == null) irADirecciones() else viewModelWhatsapp.enviarOrdenWhatsappRetrofit(d, nota.trim())
                    },
                    txtBtnAceptar = stringResource(Res.string.si),
                    txtBtnCancelar = stringResource(Res.string.no),
                )
            }

            if (showModalWhatsappEnviado) {
                CustomModal2Botones(
                    showDialog = true,
                    titulo = stringResource(Res.string.orden_whatsapp_enviado_titulo),
                    message = stringResource(Res.string.orden_whatsapp_enviado_mensaje),
                    icono = Icons.Filled.CheckCircle,
                    colorAceptar = colorWhatsapp,
                    onDismiss = { showModalWhatsappEnviado = false },
                    onAccept = {
                        showModalWhatsappEnviado = false
                        // pedido enviado: se vacía el carrito del teléfono y se vuelve al menú
                        scope.launch {
                            CarritoLocal.vaciar()
                            navegarAlMenuPrincipal(navController)
                        }
                    },
                    txtBtnAceptar = stringResource(Res.string.orden_whatsapp_si_enviado),
                    txtBtnCancelar = stringResource(Res.string.orden_whatsapp_no_enviado),
                )
            }

            if (isLoading && datos == null) LoadingModal(isLoading = true)
            if (isLoadingWhatsapp) LoadingModal(isLoading = true)
        }
    }

    val stringError = stringResource(Res.string.error_reintentar_de_nuevo)
    val stringCarritoVacio = stringResource(Res.string.carrito_vacio)

    // ── cargar información ──
    resultado?.getContentIfNotHandled()?.let { result ->
        when (result.success) {
            2 -> info = result
            3 -> {
                // el carrito quedó vacío
                CustomToasty(ctx, stringCarritoVacio, ToastType.INFO)
                navController.popBackStack()
            }
            else -> {
                CustomToasty(ctx, stringError, ToastType.ERROR)
                navController.popBackStack()
            }
        }
    }

    // ── enviar por WhatsApp ──
    val stringErrorWhatsapp = stringResource(Res.string.orden_whatsapp_error_abrir)
    resultadoWhatsapp?.getContentIfNotHandled()?.let { result ->
        when (result.success) {
            1, 2 -> {
                modalTitulo = result.titulo ?: "Local cerrado"
                modalMensaje = result.mensaje ?: "Cerrado"
                showModalAviso = true
                viewModel.informacionOrdenParaEnviarRetrofit()
            }
            3, 4 -> {
                modalTitulo = result.titulo ?: "Nota"
                modalMensaje = result.mensaje ?: ""
                avisoSinDireccion = result.titulo == "Dirección"
                showModalAviso = true
                viewModel.informacionOrdenParaEnviarRetrofit()
            }
            5 -> {
                val url = result.url
                if (url.isNullOrBlank()) {
                    CustomToasty(ctx, stringError, ToastType.ERROR)
                } else {
                    try {
                        uriHandler.openUri(url)
                        // al volver de WhatsApp se pregunta si ya se envió para vaciar el carrito
                        showModalWhatsappEnviado = true
                    } catch (_: Exception) {
                        CustomToasty(ctx, stringErrorWhatsapp, ToastType.ERROR)
                    }
                }
            }
            else -> CustomToasty(ctx, stringError, ToastType.ERROR)
        }
    }

}

// ── piezas de la pantalla ─────────────────────────────────────────────────────

@Composable
private fun Tarjeta(
    icono: ImageVector,
    titulo: String,
    accion: String? = null,
    onAccion: () -> Unit = {},
    contenido: @Composable () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(AppColors.colorAppPrimary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icono, contentDescription = null, tint = AppColors.colorAppPrimary, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colorTexto,
                    modifier = Modifier.weight(1f)
                )
                if (accion != null) {
                    TextButton(onClick = onAccion) {
                        Text(accion, color = AppColors.colorAppPrimary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            contenido()
        }
    }
}

@Composable
private fun FilaResumen(producto: ModeloResumenProductoOrden) {
    Row(verticalAlignment = Alignment.Top) {
        Text(
            text = "${producto.cantidad}x",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = AppColors.colorAppPrimary,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(AppColors.colorAppPrimary.copy(alpha = 0.12f))
                .padding(horizontal = 8.dp, vertical = 2.dp)
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = producto.nombre ?: "",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = colorTexto
            )
            producto.opciones.forEach {
                Text(text = it, style = MaterialTheme.typography.bodySmall, color = Color(0xFF6D6A75))
            }
            if (!producto.nota.isNullOrBlank()) {
                Text(
                    text = stringResource(Res.string.nota) + ": " + producto.nota,
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = FontStyle.Italic,
                    color = Color(0xFF6D6A75)
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = "$" + (producto.total ?: ""),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = colorTexto
        )
    }
}

@Composable
private fun AvisoCarrito(mensaje: String, onRevisar: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colorAvisoFondo),
        border = BorderStroke(1.dp, colorAviso.copy(alpha = 0.35f))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Filled.Info, contentDescription = null, tint = colorAviso)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mensaje,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorTexto
                )
                TextButton(
                    onClick = onRevisar,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                ) {
                    Text("Revisar carrito", color = colorAviso, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun FilaMontoOrden(etiqueta: String, valor: String, colorValor: Color = colorTexto) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(etiqueta, style = MaterialTheme.typography.bodyMedium, color = Color.Gray, modifier = Modifier.weight(1f))
        Text(valor, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = colorValor)
    }
}

@Composable
private fun BarraConfirmar(
    total: String,
    habilitado: Boolean,
    avisoCerrado: String? = null,
    mostrarNormal: Boolean = true,
    mostrarWhatsapp: Boolean = false,
    onConfirmar: () -> Unit,
    onWhatsapp: () -> Unit = {},
) {
    Surface(
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = Color.White,
        shadowElevation = 12.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(Res.string.total_a_pagar),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = total,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colorTexto
                )
            }
            if (avisoCerrado != null) {
                Text(
                    text = avisoCerrado,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFC62828),
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    textAlign = TextAlign.Center
                )
            }
            if (mostrarNormal) {
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onConfirmar,
                    enabled = habilitado,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppColors.colorAppPrimary,
                        contentColor = Color.White,
                        disabledContainerColor = Color(0xFFBDBDBD),
                        disabledContentColor = Color.White
                    )
                ) {
                    Text(
                        text = stringResource(Res.string.confirmar_orden),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }
            }
            if (mostrarWhatsapp) {
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onWhatsapp,
                    enabled = habilitado,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorWhatsapp,
                        contentColor = Color.White,
                        disabledContainerColor = Color(0xFFBDBDBD),
                        disabledContentColor = Color.White
                    )
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(Res.string.enviar_por_whatsapp),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
