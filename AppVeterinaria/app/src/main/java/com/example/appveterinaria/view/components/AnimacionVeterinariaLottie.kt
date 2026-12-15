package com.example.appveterinaria.view.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.appveterinaria.R

/**
 * Reproduce la animación vectorial Lottie desde res/raw/anim_veterinaria.json.
 */
@Composable
fun AnimacionVeterinariaLottie(
    modifier: Modifier = Modifier
) {
    val composicion by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.anim_veterinaria)
    )
    val progreso by animateLottieCompositionAsState(
        composition = composicion,
        iterations = LottieConstants.IterateForever
    )

    LottieAnimation(
        composition = composicion,
        progress = { progreso },
        modifier = modifier
    )
}
