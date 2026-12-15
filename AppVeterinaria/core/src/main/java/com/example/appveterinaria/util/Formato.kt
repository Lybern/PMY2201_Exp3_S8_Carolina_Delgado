package com.example.appveterinaria.util

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToLong

private val LOCALE_CHILE: Locale = Locale.forLanguageTag("es-CL")

fun Int.clp(): String {
    val formato = NumberFormat.getNumberInstance(LOCALE_CHILE)
    return "$ ${formato.format(this)}"
}

fun Double.clp(): String {
    val formato = NumberFormat.getNumberInstance(LOCALE_CHILE)
    return "$ ${formato.format(this.roundToLong())}"
}
