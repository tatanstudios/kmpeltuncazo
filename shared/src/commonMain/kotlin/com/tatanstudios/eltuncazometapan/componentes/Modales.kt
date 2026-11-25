package com.tatanstudios.eltuncazometapan.componentes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.tatanstudios.eltuncazometapan.ui.theme.AppColors

private val colorTitulo = Color(0xFF1F1B2E)
private val colorMensaje = Color(0xFF5F5B6B)
private val colorBordeCancelar = Color(0xFFDAD7E0)
private val formaBoton = RoundedCornerShape(14.dp)

/**
 * Base de todos los modales de la app: tarjeta blanca redondeada, ícono opcional en un
 * círculo de color, título y mensaje centrados, y uno o dos botones de igual ancho.
 * Si no hay título, el mensaje se muestra como título (los avisos de una sola línea).
 */
@Composable
internal fun ModalBase(
    mensaje: String,
    txtAceptar: String,
    onAceptar: () -> Unit,
    titulo: String? = null,
    icono: ImageVector? = null,
    colorAceptar: Color = AppColors.colorAppPrimary,
    txtCancelar: String? = null,
    onCancelar: () -> Unit = {},
) {
    Dialog(onDismissRequest = { }) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 28.dp, bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (icono != null) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(colorAceptar.copy(alpha = 0.12f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icono,
                            contentDescription = null,
                            tint = colorAceptar,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                }

                val tituloMostrar = titulo ?: mensaje
                Text(
                    text = tituloMostrar,
                    fontSize = 19.sp,
                    lineHeight = 25.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorTitulo,
                    textAlign = TextAlign.Center
                )

                if (titulo != null && mensaje.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = mensaje,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        color = colorMensaje,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // padding horizontal reducido: en iOS el diálogo es más angosto
                    // y con el padding por defecto (24dp) el texto se partía en 2 líneas
                    val paddingBoton = PaddingValues(horizontal = 8.dp, vertical = 12.dp)

                    if (txtCancelar != null) {
                        OutlinedButton(
                            onClick = onCancelar,
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = formaBoton,
                            contentPadding = paddingBoton,
                            border = BorderStroke(1.dp, colorBordeCancelar),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colorMensaje)
                        ) {
                            Text(
                                txtCancelar,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Button(
                        onClick = onAceptar,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = formaBoton,
                        contentPadding = paddingBoton,
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorAceptar,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            txtAceptar,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
