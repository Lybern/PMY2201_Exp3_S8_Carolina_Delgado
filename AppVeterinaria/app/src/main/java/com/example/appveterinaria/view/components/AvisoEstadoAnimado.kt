package com.example.appveterinaria.view.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appveterinaria.view.theme.AmberDeep
import com.example.appveterinaria.view.theme.EmeraldBrand
import com.example.appveterinaria.view.theme.EmeraldMintBg
import com.example.appveterinaria.view.theme.EmeraldSoftBg
import com.example.appveterinaria.view.theme.EmeraldTextDark
import com.example.appveterinaria.view.theme.ErrorBorder
import com.example.appveterinaria.view.theme.ErrorRed
import com.example.appveterinaria.view.theme.ErrorSoftBg
import com.example.appveterinaria.view.theme.ErrorTextDark

/**
 * Canal único de retroalimentación (éxito o error) con transición suave Fade In / Fade Out.
 */
@Composable
fun AvisoEstadoAnimado(
    mensaje: String,
    esError: Boolean,
    onCerrar: () -> Unit,
    textoAccion: String? = null,
    onAccion: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val fondo = if (esError) ErrorSoftBg else EmeraldMintBg
    val borde = if (esError) ErrorBorder else EmeraldSoftBg
    val colorTexto = if (esError) ErrorTextDark else EmeraldTextDark
    val colorIcono = if (esError) ErrorRed else EmeraldBrand
    val icono = if (esError) Icons.Default.Warning else Icons.Default.CheckCircle

    AnimatedVisibility(
        visible = mensaje.isNotBlank(),
        enter = fadeIn(animationSpec = tween(300)) + expandVertically(),
        exit = fadeOut(animationSpec = tween(250)) + shrinkVertically(),
        modifier = modifier
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, borde, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = fondo)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = icono,
                        contentDescription = if (esError) "Alerta" else "Confirmación",
                        tint = colorIcono,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = mensaje,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorTexto,
                        lineHeight = 17.sp,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onCerrar,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar aviso",
                            tint = colorTexto,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                if (!esError && textoAccion != null && onAccion != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onAccion,
                        colors = ButtonDefaults.buttonColors(containerColor = AmberDeep),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = textoAccion,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
