package com.example.aplicacionandroid.data.remote

import com.example.aplicacionandroid.model.Alumno
import com.example.aplicacionandroid.model.Aplicacion
import com.example.aplicacionandroid.model.EstadoAplicacion
import com.example.aplicacionandroid.model.EstadoInstrumento
import com.example.aplicacionandroid.model.Estudiante
import com.example.aplicacionandroid.model.Instrumento
import com.example.aplicacionandroid.model.Pregunta
import com.example.aplicacionandroid.model.TipoInstrumento
import java.text.SimpleDateFormat
import java.util.Locale

private val FRACCION = Regex("\\.\\d+")

fun isoAMillis(iso: String): Long {
    val formato = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US)
    return formato.parse(iso.replace(FRACCION, ""))?.time ?: 0L
}

fun estadoAplicacion(valor: String): EstadoAplicacion =
    runCatching { EstadoAplicacion.valueOf(valor) }.getOrDefault(EstadoAplicacion.PENDIENTE)

fun InstrumentoDto.aModelo() = Instrumento(
    id = id,
    nombre = nombre,
    tipo = runCatching { TipoInstrumento.valueOf(tipo) }.getOrDefault(TipoInstrumento.CUESTIONARIO_EDUCATIVO),
    descripcion = descripcion,
    rangoEdad = rangoEdad,
    instrucciones = instrucciones.orEmpty(),
    minutosEstimados = minutosEstimados,
    estado = runCatching { EstadoInstrumento.valueOf(estado) }.getOrDefault(EstadoInstrumento.NO_DISPONIBLE),
    calculaPuntaje = calculaPuntaje,
    preguntas = preguntas.orEmpty().map { Pregunta(it.numero, it.texto, it.alternativas, it.correcta) }
)

fun InstrumentoEstudianteDto.aModelo() = Instrumento(
    id = id,
    nombre = nombre,
    tipo = TipoInstrumento.CUESTIONARIO_EDUCATIVO,
    descripcion = "",
    rangoEdad = "",
    instrucciones = instrucciones.orEmpty(),
    minutosEstimados = minutosEstimados,
    estado = EstadoInstrumento.DISPONIBLE,
    calculaPuntaje = false,
    preguntas = preguntas.map { Pregunta(it.numero, it.texto, it.alternativas) }
)

fun AplicacionDto.aModelo() = Aplicacion(
    id = id.toInt(),
    estudiante = Estudiante(idEstudiante, curso),
    instrumentoId = instrumentoId,
    codigo = codigo,
    codigoGeneradoEn = isoAMillis(codigoGeneradoEn),
    estado = estadoAplicacion(estado),
    fechaCreacion = isoAMillis(fechaCreacion),
    fechaInicio = fechaInicio?.let(::isoAMillis),
    fechaFin = fechaFin?.let(::isoAMillis),
    respuestas = respuestas.orEmpty().associate { it.preguntaNumero to it.alternativa },
    puntaje = puntaje,
    observacion = observacion.orEmpty(),
    creadaPor = creadaPor,
    alumnoId = alumnoId?.toInt(),
    alumnoNombre = alumnos?.nombre.orEmpty()
)

fun AlumnoDto.aModelo() = Alumno(id = id.toInt(), identificador = identificador, nombre = nombre, curso = curso)
