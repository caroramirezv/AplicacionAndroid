package com.example.aplicacionandroid.viewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplicacionandroid.data.remote.Sesion
import com.example.aplicacionandroid.data.repository.AplicacionRepository
import com.example.aplicacionandroid.data.repository.mensajeDeError
import com.example.aplicacionandroid.model.Alumno
import com.example.aplicacionandroid.model.Aplicacion
import com.example.aplicacionandroid.model.BorradorInstrumento
import com.example.aplicacionandroid.model.PIE
import kotlinx.coroutines.launch

class ApplicationViewModel : ViewModel() {

    private val repo = AplicacionRepository.instancia

    val aplicaciones = repo.aplicaciones
    val registro = repo.registro
    val instrumentos = repo.instrumentos
    val alumnos = repo.alumnos

    var usuario by mutableStateOf("Psicólogo PIE")
        private set
    var correo by mutableStateOf("")
        private set
    var cargando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    var alumnoPreseleccionado by mutableStateOf<Int?>(null)

    fun iniciarSesion(psicologo: PIE) {
        usuario = psicologo.nombre
        correo = psicologo.correo
        viewModelScope.launch {
            repo.registrar("Inició sesión")
            cargarTodo()
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            repo.registrar("Cerró sesión")
            Sesion.cerrar()
            repo.limpiarCache()
        }
    }

    fun recargar() {
        viewModelScope.launch { cargarTodo() }
    }

    fun recargarAplicaciones() {
        viewModelScope.launch {
            repo.cargarAplicaciones().onFailure { error = mensajeDeError(it) }
        }
    }

    fun recargarRegistro() {
        viewModelScope.launch {
            repo.cargarRegistro().onFailure { error = mensajeDeError(it) }
        }
    }

    private suspend fun cargarTodo() {
        cargando = true
        val resultados = listOf(
            repo.cargarInstrumentos(),
            repo.cargarAlumnos(),
            repo.cargarAplicaciones(),
            repo.cargarRegistro()
        )
        cargando = false
        resultados.firstOrNull { it.isFailure }?.exceptionOrNull()?.let { error = mensajeDeError(it) }
    }

    fun limpiarError() {
        error = null
    }

    fun guardarAlumno(id: Int?, identificador: String, nombre: String, curso: String, onFin: (String?) -> Unit) {
        viewModelScope.launch {
            val r = repo.guardarAlumno(id, identificador, nombre, curso)
            onFin(r.exceptionOrNull()?.let { mensajeDeError(it) })
        }
    }

    fun eliminarAlumno(id: Int, onFin: (String?) -> Unit) {
        viewModelScope.launch {
            val r = repo.eliminarAlumno(id)
            onFin(r.exceptionOrNull()?.let { mensajeDeError(it) })
        }
    }


    fun guardarInstrumento(borrador: BorradorInstrumento, onFin: (String?, String?) -> Unit) {
        viewModelScope.launch {
            val r = repo.guardarInstrumento(borrador)
            onFin(r.getOrNull(), r.exceptionOrNull()?.let { mensajeDeError(it) })
        }
    }

    fun eliminarInstrumento(id: String, onFin: (String?) -> Unit) {
        viewModelScope.launch {
            val r = repo.eliminarInstrumento(id)
            onFin(r.exceptionOrNull()?.let { mensajeDeError(it) })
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
            val r = repo.guardarPregunta(instrumentoId, numero, texto, alternativas, correcta)
            onFin(r.exceptionOrNull()?.let { mensajeDeError(it) })
        }
    }

    fun eliminarPregunta(instrumentoId: String, numero: Int, onFin: (String?) -> Unit) {
        viewModelScope.launch {
            val r = repo.eliminarPregunta(instrumentoId, numero)
            onFin(r.exceptionOrNull()?.let { mensajeDeError(it) })
        }
    }


    fun crearAplicacion(
        alumnoId: Int,
        instrumentoId: String,
        onResultado: (Aplicacion?, String?) -> Unit
    ) {
        val alumno: Alumno? = repo.buscarAlumno(alumnoId)
        val instrumento = repo.buscarInstrumento(instrumentoId)?.takeIf { it.asignable }
        if (alumno == null || instrumento == null) {
            onResultado(null, null)
            return
        }
        viewModelScope.launch {
            val resultado = repo.crear(alumno, instrumento)
            onResultado(resultado.getOrNull(), resultado.exceptionOrNull()?.let { mensajeDeError(it) })
        }
    }

    fun registrarConsulta(id: Int) {
        viewModelScope.launch { repo.registrar("Consultó la aplicación #$id") }
    }

    fun regenerarCodigo(id: Int) {
        viewModelScope.launch {
            repo.regenerarCodigo(id).onFailure { error = mensajeDeError(it) }
        }
    }

    fun guardarObservacion(id: Int, texto: String, onTerminado: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val resultado = repo.guardarObservacion(id, texto)
            resultado.onFailure { error = mensajeDeError(it) }
            onTerminado(resultado.isSuccess)
        }
    }

    fun marcarRevisada(id: Int) {
        viewModelScope.launch {
            repo.marcarRevisada(id).onFailure { error = mensajeDeError(it) }
        }
    }

    fun obtener(id: Int): Aplicacion? = repo.obtener(id)
}
