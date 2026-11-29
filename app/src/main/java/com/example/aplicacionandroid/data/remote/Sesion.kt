package com.example.aplicacionandroid.data.remote

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object Sesion {
    @Volatile
    var accessToken: String? = null
        private set

    @Volatile
    var refreshToken: String? = null
        private set

    @Volatile
    var correo: String? = null
        private set

    private val _activa = MutableStateFlow(false)
    val activa: StateFlow<Boolean> = _activa.asStateFlow()

    fun guardar(access: String, refresh: String?, correoUsuario: String? = correo) {
        accessToken = access
        refreshToken = refresh
        correo = correoUsuario
        _activa.value = true
    }

    fun cerrar() {
        accessToken = null
        refreshToken = null
        correo = null
        _activa.value = false
    }
}
