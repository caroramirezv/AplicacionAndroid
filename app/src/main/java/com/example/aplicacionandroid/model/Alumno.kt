package com.example.aplicacionandroid.model

data class Alumno(
    val id: Int,
    val identificador: String,
    val nombre: String,
    val curso: String
) {
    val iniciales: String
        get() = nombre.trim().split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "?" }
}
