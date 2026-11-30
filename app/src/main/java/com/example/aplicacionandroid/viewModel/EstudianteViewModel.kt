package com.example.aplicacionandroid.viewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplicacionandroid.data.remote.SupabaseClient
import com.example.aplicacionandroid.data.remote.ValidacionCodigo
import com.example.aplicacionandroid.data.remote.mensajeDeError
import com.example.aplicacionandroid.data.remote.mensajeHttp
import com.example.aplicacionandroid.model.Instrumento
import com.example.aplicacionandroid.model.LONGITUD_CODIGO
import kotlinx.coroutines.launch

class EstudianteViewModel : ViewModel() {

    private val api = SupabaseClient.api

    var identificador by mutableStateOf("")
    var codigo by mutableStateOf("")
    var error by mutableStateOf<String?>(null)

    var cargando by mutableStateOf(false)
        private set
    var instrumento by mutableStateOf<Instrumento?>(null)
        private set
    var aplicacionId by mutableStateOf<Int?>(null)
        private set
    var indice by mutableIntStateOf(0)
        private set
    val respuestas = mutableStateMapOf<Int, Int>()

    var nombreAlumno by mutableStateOf("")
        private set
    var identificadorAlumno by mutableStateOf("")
        private set
    var cursoAlumno by mutableStateOf("")
        private set

    var terminado by mutableStateOf(false)
        private set

    private var codigoActivo = ""

    val autenticado: Boolean get() = instrumento != null && codigoActivo.isNotEmpty()

    fun ingresar(onOk: () -> Unit) {
        if (cargando) return
        if (identificador.isBlank()) {
            error = "Ingresa tu ID de estudiante"
            return
        }
        if (codigo.length < LONGITUD_CODIGO) {
            error = "Ingresa el código de $LONGITUD_CODIGO caracteres"
            return
        }
        viewModelScope.launch {
            cargando = true
            error = null
            try {
                val response = api.validarCodigo(
                    mapOf("p_codigo" to codigo.trim(), "p_identificador" to identificador.trim())
                )
                val validacion = response.body()
                if (response.isSuccessful && validacion != null) {
                    when (validacion.resultado) {
                        "VALIDO" -> {
                            cargar(validacion)
                            if (error == null) onOk()
                        }
                        "NO_COINCIDE" -> error = "Ese código no corresponde a este ID de estudiante"
                        "EXPIRADO" -> error = "El código venció. Pide uno nuevo al psicólogo."
                        "YA_USADO" -> error = "Este código ya fue utilizado."
                        else -> error = "Código no válido"
                    }
                } else {
                    error = mensajeHttp(response)
                }
            } catch (e: Exception) {
                error = mensajeDeError(e)
            } finally {
                cargando = false
            }
        }
    }

    private fun cargar(validacion: ValidacionCodigo) {
        val inst = validacion.instrumento
        val datos = validacion.aplicacion
        if (inst == null || datos == null) {
            error = "Código no válido"
            return
        }
        instrumento = inst
        aplicacionId = datos.id
        codigoActivo = codigo.trim().uppercase()
        identificadorAlumno = datos.idEstudiante
        cursoAlumno = datos.curso
        nombreAlumno = datos.nombre.orEmpty()
        terminado = false
        respuestas.clear()
        validacion.respuestas.orEmpty().forEach { (pregunta, alternativa) ->
            respuestas[pregunta.toInt()] = alternativa
        }
        val primeraSinResponder = inst.preguntas.indexOfFirst { it.id !in respuestas }
        indice = if (primeraSinResponder >= 0) primeraSinResponder else 0
    }

    private fun cuerpoAcceso() = mapOf("p_codigo" to codigoActivo, "p_identificador" to identificadorAlumno)

    fun comenzar() {
        if (!autenticado) return
        viewModelScope.launch {
            try {
                api.iniciar(cuerpoAcceso())
            } catch (e: Exception) {
            }
        }
    }

    fun seleccionar(preguntaId: Int, alternativa: Int) {
        if (!autenticado) return
        respuestas[preguntaId] = alternativa
        viewModelScope.launch {
            try {
                val response = api.guardarRespuesta(
                    cuerpoAcceso() + mapOf("p_pregunta" to preguntaId, "p_alternativa" to alternativa)
                )
                error = if (response.isSuccessful) null
                else "No se pudo guardar tu respuesta. Revisa tu conexión; se reenviará al finalizar."
            } catch (e: Exception) {
                error = "No se pudo guardar tu respuesta. Revisa tu conexión; se reenviará al finalizar."
            }
        }
    }

    fun siguiente() {
        val total = instrumento?.preguntas?.size ?: return
        if (indice < total - 1) indice++
    }

    fun anterior() {
        if (indice > 0) indice--
    }

    val completo: Boolean
        get() = instrumento?.preguntas?.all { it.id in respuestas } == true

    fun finalizar(onOk: () -> Unit) {
        if (cargando || !completo || !autenticado) return
        viewModelScope.launch {
            cargando = true
            error = null
            try {
                 val todas = respuestas.toMap().mapKeys { it.key.toString() }
                val response = api.finalizar(cuerpoAcceso() + mapOf("p_respuestas" to todas))
                if (response.isSuccessful) {
                    terminado = true
                    onOk()
                } else {
                    error = mensajeHttp(response)
                }
            } catch (e: Exception) {
                error = mensajeDeError(e)
            } finally {
                cargando = false
            }
        }
    }
    fun reiniciar() {
        identificador = ""
        codigo = ""
        error = null
        cargando = false
        instrumento = null
        aplicacionId = null
        codigoActivo = ""
        identificadorAlumno = ""
        cursoAlumno = ""
        nombreAlumno = ""
        terminado = false
        indice = 0
        respuestas.clear()
    }
}
