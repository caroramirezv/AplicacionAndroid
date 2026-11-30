package com.example.aplicacionandroid.data.remote

import com.example.aplicacionandroid.model.Instrumento
import com.google.gson.annotations.SerializedName

data class AuthResponse(
    @SerializedName("access_token") val accessToken: String,
    val user: AuthUsuario?
)

data class AuthUsuario(val id: String)

data class Perfil(val nombre: String)

data class DatosAlumnoCodigo(
    val id: Int,
    @SerializedName("id_estudiante") val idEstudiante: String,
    val nombre: String?,
    val curso: String,
    val estado: String
)

data class ValidacionCodigo(
    val resultado: String,
    val aplicacion: DatosAlumnoCodigo?,
    val respuestas: Map<String, Int>?,
    val instrumento: Instrumento?
)
