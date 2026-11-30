package com.example.aplicacionandroid.model

import java.text.SimpleDateFormat
import java.util.Locale

private val FRACCION = Regex("\\.\\d+")

fun isoAMillis(iso: String): Long {
    val formato = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US)
    return formato.parse(iso.replace(FRACCION, ""))?.time ?: 0L
}
