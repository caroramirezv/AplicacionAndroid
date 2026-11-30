package com.example.aplicacionandroid.data.remote

import com.google.gson.JsonParser
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import retrofit2.Response

private fun mensajeDelServidor(respuesta: Response<*>): String? =
    try {
        val cuerpo = respuesta.errorBody()?.string().orEmpty()
        JsonParser.parseString(cuerpo).asJsonObject.get("message")?.asString
    } catch (e: Exception) {
        null
    }

fun mensajeHttp(respuesta: Response<*>): String = when (respuesta.code()) {
    401 -> "Tu sesión expiró. Vuelve a iniciar sesión."
    403 -> "No tienes permisos para realizar esta acción."
    400 -> mensajeDelServidor(respuesta) ?: "La solicitud no es válida."
    else -> "Error del servidor (${respuesta.code()})."
}

fun mensajeDeError(error: Exception): String = when (error) {
    is UnknownHostException, is ConnectException, is SocketTimeoutException ->
        "No se pudo conectar con el servidor. Revisa tu conexión a internet."
    else -> "Error de conexión: ${error.localizedMessage ?: "inesperado"}"
}
