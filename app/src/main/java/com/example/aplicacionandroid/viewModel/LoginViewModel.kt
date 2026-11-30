package com.example.aplicacionandroid.viewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplicacionandroid.data.remote.Sesion
import com.example.aplicacionandroid.data.remote.SupabaseClient
import com.example.aplicacionandroid.data.remote.mensajeDeError
import com.example.aplicacionandroid.data.remote.mensajeHttp
import com.example.aplicacionandroid.model.PIE
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {

    private val api = SupabaseClient.api

    var correo by mutableStateOf("")
    var contrasena by mutableStateOf("")
    var errorMessage by mutableStateOf<String?>(null)
    var cargando by mutableStateOf(false)
        private set

    fun onLoginClicked(onSuccess: (PIE) -> Unit) {
        if (cargando) return
        if (correo.isBlank() || contrasena.isBlank()) {
            errorMessage = "Completa todos los campos"
            return
        }
        viewModelScope.launch {
            cargando = true
            errorMessage = null
            try {
                val email = correo.trim().lowercase()

                    val response = api.login("password", mapOf("email" to email, "password" to contrasena))
                val auth = response.body()

                if (response.isSuccessful && auth != null) {
                    Sesion.guardar(auth.accessToken, email)

                    val respuestaPerfil = api.perfil("eq.${auth.user?.id ?: ""}", "nombre")
                    val perfil = respuestaPerfil.body()?.firstOrNull()

                    if (respuestaPerfil.isSuccessful && perfil != null) {
                        limpiar()
                        onSuccess(PIE(nombre = perfil.nombre, correo = email))
                    } else {
                        Sesion.cerrar()
                        errorMessage = "Esta cuenta no tiene permisos de psicólogo."
                    }
                } else if (response.code() == 400 || response.code() == 401 || response.code() == 422) {
                    errorMessage = "Credenciales incorrectas"
                } else {
                    errorMessage = mensajeHttp(response)
                }
            } catch (e: Exception) {
                Sesion.cerrar()
                errorMessage = mensajeDeError(e)
            } finally {
                cargando = false
            }
        }
    }

    fun limpiar() {
        correo = ""
        contrasena = ""
        errorMessage = null
    }
}
