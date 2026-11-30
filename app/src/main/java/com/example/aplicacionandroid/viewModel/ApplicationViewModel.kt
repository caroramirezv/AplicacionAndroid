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
import com.example.aplicacionandroid.model.Alumno
import com.example.aplicacionandroid.model.Aplicacion
import com.example.aplicacionandroid.model.BorradorInstrumento
import com.example.aplicacionandroid.model.Instrumento
import com.example.aplicacionandroid.model.PIE
import com.example.aplicacionandroid.model.RegistroActividad
import kotlinx.coroutines.launch
import retrofit2.Response

private const val SELECT_INSTRUMENTO = "*,preguntas(numero,texto,alternativas,correcta)"
private const val SELECT_APLICACION = "*,respuestas(pregunta_numero,alternativa),alumnos(nombre)"


class ApplicationViewModel : ViewModel() {

    private val api = SupabaseClient.api

    var instrumentos by mutableStateOf<List<Instrumento>>(emptyList())
        private set
    var alumnos by mutableStateOf<List<Alumno>>(emptyList())
        private set
    var aplicaciones by mutableStateOf<List<Aplicacion>>(emptyList())
        private set
    var registro by mutableStateOf<List<RegistroActividad>>(emptyList())
        private set

    var usuario by mutableStateOf("Psicólogo PIE")
        private set
    var correo by mutableStateOf("")
        private set
    var cargando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var alumnoPreseleccionado by mutableStateOf<Int?>(null)

    private fun falla(response: Response<*>): String {
        if (response.code() == 401) Sesion.cerrar()
        return mensajeHttp(response)
    }


    fun iniciarSesion(psicologo: PIE) {
        usuario = psicologo.nombre
        correo = psicologo.correo
        viewModelScope.launch {
            registrar("Inició sesión")
            cargarTodo()
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            registrar("Cerró sesión")
            Sesion.cerrar()
            instrumentos = emptyList()
            alumnos = emptyList()
            aplicaciones = emptyList()
            registro = emptyList()
        }
    }

    private suspend fun registrar(accion: String) {
        try {
            api.registrarActividad(mapOf("p_accion" to accion))
        } catch (e: Exception) {
            // el registro de actividad nunca debe interrumpir lo que el usuario estaba haciendo
        }
    }

    private suspend fun leerInstrumentos() {
        try {
            val response = api.instrumentos(SELECT_INSTRUMENTO, "orden.asc", "numero.asc")
            if (response.isSuccessful) instrumentos = response.body().orEmpty() else error = falla(response)
        } catch (e: Exception) {
            error = mensajeDeError(e)
        }
    }

    private suspend fun leerAlumnos() {
        try {
            val response = api.alumnos("*", "nombre.asc")
            if (response.isSuccessful) alumnos = response.body().orEmpty() else error = falla(response)
        } catch (e: Exception) {
            error = mensajeDeError(e)
        }
    }

    private suspend fun leerAplicaciones() {
        try {
            val response = api.aplicaciones(SELECT_APLICACION, "fecha_creacion.desc")
            if (response.isSuccessful) aplicaciones = response.body().orEmpty() else error = falla(response)
        } catch (e: Exception) {
            error = mensajeDeError(e)
        }
    }

    private suspend fun leerRegistro() {
        try {
            val response = api.registro("fecha,usuario,accion", "fecha.desc", 100)
            if (response.isSuccessful) registro = response.body().orEmpty() else error = falla(response)
        } catch (e: Exception) {
            error = mensajeDeError(e)
        }
    }

    private suspend fun cargarTodo() {
        cargando = true
        leerInstrumentos()
        leerAlumnos()
        leerAplicaciones()
        leerRegistro()
        cargando = false
    }

    fun recargar() {
        viewModelScope.launch { cargarTodo() }
    }

    fun recargarAplicaciones() {
        viewModelScope.launch { leerAplicaciones() }
    }

    fun recargarRegistro() {
        viewModelScope.launch { leerRegistro() }
    }

    fun limpiarError() {
        error = null
    }

    fun obtener(id: Int): Aplicacion? = aplicaciones.firstOrNull { it.id == id }

    fun guardarAlumno(id: Int?, identificador: String, nombre: String, curso: String, onFin: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                val cuerpo = buildMap<String, Any> {
                    put("p_identificador", identificador.trim())
                    put("p_nombre", nombre.trim())
                    put("p_curso", curso.trim())
                    if (id != null) put("p_id", id)   // sin p_id = alumno nuevo
                }
                val response = api.guardarAlumno(cuerpo)
                if (response.isSuccessful) {
                    leerAlumnos()
                    if (id != null) leerAplicaciones()   // el curso o el ID pudieron cambiar en sus aplicaciones
                    onFin(null)
                } else {
                    onFin(falla(response))
                }
            } catch (e: Exception) {
                onFin(mensajeDeError(e))
            }
        }
    }

    fun eliminarAlumno(id: Int, onFin: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                val response = api.eliminarAlumno(mapOf("p_id" to id))
                if (response.isSuccessful) {
                    leerAlumnos()
                    onFin(null)
                } else {
                    onFin(falla(response))
                }
            } catch (e: Exception) {
                onFin(mensajeDeError(e))
            }
        }
    }

    fun guardarInstrumento(b: BorradorInstrumento, onFin: (String?, String?) -> Unit) {
        viewModelScope.launch {
            try {
                val cuerpo = buildMap<String, Any> {
                    put("p_nombre", b.nombre.trim())
                    put("p_tipo", b.tipo.name)
                    put("p_descripcion", b.descripcion.trim())
                    put("p_rango_edad", b.rangoEdad.trim())
                    put("p_instrucciones", b.instrucciones.trim())
                    put("p_minutos", b.minutos)
                    put("p_estado", b.estado.name)
                    put("p_calcula_puntaje", b.calculaPuntaje)
                    if (b.id != null) put("p_id", b.id)   // sin p_id = instrumento nuevo
                }
                val response = api.guardarInstrumento(cuerpo)
                val guardado = response.body()?.firstOrNull()
                if (response.isSuccessful && guardado != null) {
                    leerInstrumentos()
                    onFin(guardado.id, null)
                } else {
                    onFin(null, if (response.isSuccessful) "No se pudo guardar el instrumento" else falla(response))
                }
            } catch (e: Exception) {
                onFin(null, mensajeDeError(e))
            }
        }
    }

    fun eliminarInstrumento(id: String, onFin: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                val response = api.eliminarInstrumento(mapOf("p_id" to id))
                if (response.isSuccessful) {
                    leerInstrumentos()
                    onFin(null)
                } else {
                    onFin(falla(response))
                }
            } catch (e: Exception) {
                onFin(mensajeDeError(e))
            }
        }
    }

    fun guardarPregunta(
        instrumentoId: String,
        numero: Int?,
        texto: String,
        alternativas: List<String>,
        correcta: Int?,
        onFin: (String?) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val cuerpo = buildMap<String, Any> {
                    put("p_instrumento_id", instrumentoId)
                    put("p_texto", texto.trim())
                    put("p_alternativas", alternativas.map { it.trim() })
                    if (numero != null) put("p_numero", numero)       // sin número = pregunta nueva
                    if (correcta != null) put("p_correcta", correcta) // sin correcta = escala
                }
                val response = api.guardarPregunta(cuerpo)
                if (response.isSuccessful) {
                    leerInstrumentos()
                    onFin(null)
                } else {
                    onFin(falla(response))
                }
            } catch (e: Exception) {
                onFin(mensajeDeError(e))
            }
        }
    }

    fun eliminarPregunta(instrumentoId: String, numero: Int, onFin: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                val response = api.eliminarPregunta(mapOf("p_instrumento_id" to instrumentoId, "p_numero" to numero))
                if (response.isSuccessful) {
                    leerInstrumentos()
                    onFin(null)
                } else {
                    onFin(falla(response))
                }
            } catch (e: Exception) {
                onFin(mensajeDeError(e))
            }
        }
    }

    fun crearAplicacion(
        alumnoId: Int,
        instrumentoId: String,
        onResultado: (Aplicacion?, String?) -> Unit
    ) {
        val alumno = alumnos.firstOrNull { it.id == alumnoId }
        val instrumento = instrumentos.firstOrNull { it.id == instrumentoId }?.takeIf { it.asignable }
        if (alumno == null || instrumento == null) {
            onResultado(null, null)
            return
        }
        viewModelScope.launch {
            try {
                val response = api.crearAplicacion(
                    mapOf("p_alumno_id" to alumno.id, "p_instrumento_id" to instrumento.id)
                )
                val nueva = response.body()?.firstOrNull()
                if (response.isSuccessful && nueva != null) {
                    leerAplicaciones()
                    onResultado(aplicaciones.firstOrNull { it.id == nueva.id } ?: nueva, null)
                } else {
                    onResultado(null, if (response.isSuccessful) null else falla(response))
                }
            } catch (e: Exception) {
                onResultado(null, mensajeDeError(e))
            }
        }
    }

    fun registrarConsulta(id: Int) {
        viewModelScope.launch { registrar("Consultó la aplicación #$id") }
    }

    fun regenerarCodigo(id: Int) {
        viewModelScope.launch {
            try {
                val response = api.regenerarCodigo(mapOf("p_id" to id))
                if (response.isSuccessful) leerAplicaciones() else error = falla(response)
            } catch (e: Exception) {
                error = mensajeDeError(e)
            }
        }
    }

    fun guardarObservacion(id: Int, texto: String, onTerminado: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            try {
                val response = api.guardarObservacion(mapOf("p_id" to id, "p_texto" to texto))
                if (response.isSuccessful) {
                    leerAplicaciones()
                    onTerminado(true)
                } else {
                    error = falla(response)
                    onTerminado(false)
                }
            } catch (e: Exception) {
                error = mensajeDeError(e)
                onTerminado(false)
            }
        }
    }

    fun marcarRevisada(id: Int) {
        viewModelScope.launch {
            try {
                val response = api.marcarRevisada(mapOf("p_id" to id))
                if (response.isSuccessful) leerAplicaciones() else error = falla(response)
            } catch (e: Exception) {
                error = mensajeDeError(e)
            }
        }
    }
}
