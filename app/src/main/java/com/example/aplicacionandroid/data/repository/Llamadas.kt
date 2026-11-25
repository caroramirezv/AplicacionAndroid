package com.example.aplicacionandroid.data.repository

import com.example.aplicacionandroid.data.remote.AuthRefreshRequest
import com.example.aplicacionandroid.data.remote.Sesion
import com.example.aplicacionandroid.data.remote.SupabaseApi
import com.google.gson.JsonParser
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlin.coroutines.cancellation.CancellationException
import retrofit2.HttpException

class SinPermisoException : Exception("La cuenta no tiene perfil de psicólogo")

internal suspend fun <T> llamar(api: SupabaseApi, bloque: suspend () -> T): Result<T> =
    try {
        Result.success(conRefresco(api, bloque))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

private suspend fun <T> conRefresco(api: SupabaseApi, bloque: suspend () -> T): T =
    try {
        bloque()
    } catch (e: HttpException) {
        val refresh = Sesion.refreshToken
        if (e.code() == 401 && refresh != null && refrescar(api, refresh)) bloque() else throw e
    }

private suspend fun refrescar(api: SupabaseApi, refresh: String): Boolean =
    try {
        val nueva = api.refrescar("refresh_token", AuthRefreshRequest(refresh))
        Sesion.guardar(nueva.accessToken, nueva.refreshToken ?: refresh)
        true
    } catch (e: HttpException) {
        Sesion.cerrar()
        false
    }

private fun mensajeDelServidor(error: HttpException): String? =
    runCatching {
        val cuerpo = error.response()?.errorBody()?.string().orEmpty()
        JsonParser.parseString(cuerpo).asJsonObject.get("message")?.asString
    }.getOrNull()

fun mensajeDeError(error: Throwable): String = when (error) {
    is SinPermisoException -> "Esta cuenta no tiene permisos de psicólogo."
    is UnknownHostException, is ConnectException, is SocketTimeoutException ->
        "No se pudo conectar con el servidor. Revisa tu conexión a internet."
    is HttpException -> when (error.code()) {
        401 -> "Tu sesión expiró. Cierra sesión y vuelve a ingresar."
        403 -> "No tienes permisos para realizar esta acción."
        400 -> mensajeDelServidor(error) ?: "La solicitud no es válida."
        else -> "Error del servidor (${error.code()})."
    }
    else -> "Ocurrió un error inesperado."
}
