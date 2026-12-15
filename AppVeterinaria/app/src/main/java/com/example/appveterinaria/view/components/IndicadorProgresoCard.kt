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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appveterinaria.view.theme.EmeraldBrand
import com.example.appveterinaria.view.theme.EmeraldMintBg
import com.example.appveterinaria.view.theme.EmeraldSoftBg
import com.example.appveterinaria.view.theme.EmeraldTextDark
import com.example.appveterinaria.view.theme.StoneMuted
import com.example.appveterinaria.view.theme.TealBorder

/**
 * Canal único de notificación de progreso durante operaciones asíncronas.
 */
@Composable
fun IndicadorProgresoCard(
    cargando: Boolean,
    mensajeCarga: String,
    modifier: Modifier = Modifier
) {
    var ultimoMensaje by remember { mutableStateOf("Cargando datos...") }
    if (mensajeCarga.isNotBlank()) {
        ultimoMensaje = mensajeCarga
    }

    AnimatedVisibility(
        visible = cargando,
        enter = fadeIn(animationSpec = tween(250)) + expandVertically(),
        exit = fadeOut(animationSpec = tween(250)) + shrinkVertically(),
        modifier = modifier
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, TealBorder, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = EmeraldMintBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        color = EmeraldBrand,
                        modifier = Modifier.size(28.dp),
                        strokeWidth = 3.dp
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = ultimoMensaje,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldTextDark
                        )
                        Text(
                            text = "Espera un momento por favor. Agradecemos su paciencia.",
                            fontSize = 11.sp,
                            color = StoneMuted
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = EmeraldBrand,
                    trackColor = EmeraldSoftBg
                )
            }
        }
    }
}
