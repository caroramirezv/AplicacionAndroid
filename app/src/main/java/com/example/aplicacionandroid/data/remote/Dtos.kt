package com.example.aplicacionandroid.data.remote

import com.google.gson.annotations.SerializedName

data class AuthLoginRequest(val email: String, val password: String)

data class AuthRefreshRequest(@SerializedName("refresh_token") val refreshToken: String)

data class AuthUserDto(val id: String, val email: String?)

data class AuthResponse(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String?,
    val user: AuthUserDto?
)

data class PerfilDto(val nombre: String)

data class PreguntaDto(
    val numero: Int,
    val texto: String,
    val alternativas: List<String>,
    val correcta: Int?
)

data class InstrumentoDto(
    val id: String,
    val nombre: String,
    val tipo: String,
    val descripcion: String,
    @SerializedName("rango_edad") val rangoEdad: String,
    val instrucciones: String?,
    @SerializedName("minutos_estimados") val minutosEstimados: Int,
    val estado: String,
    @SerializedName("calcula_puntaje") val calculaPuntaje: Boolean,
    val preguntas: List<PreguntaDto>?
)

data class RespuestaDto(
    @SerializedName("pregunta_numero") val preguntaNumero: Int,
    val alternativa: Int
)

data class AplicacionDto(
    val id: Long,
    @SerializedName("id_estudiante") val idEstudiante: String,
    val curso: String,
    @SerializedName("instrumento_id") val instrumentoId: String,
    val codigo: String,
    @SerializedName("codigo_generado_en") val codigoGeneradoEn: String,
    val estado: String,
    @SerializedName("fecha_creacion") val fechaCreacion: String,
    @SerializedName("fecha_inicio") val fechaInicio: String?,
    @SerializedName("fecha_fin") val fechaFin: String?,
    val puntaje: Int?,
    val observacion: String?,
    @SerializedName("creada_por") val creadaPor: String,
    @SerializedName("alumno_id") val alumnoId: Long?,
    val respuestas: List<RespuestaDto>?,
    val alumnos: AlumnoRefDto?
)

data class AlumnoRefDto(val nombre: String?)

data class AlumnoDto(
    val id: Long,
    val identificador: String,
    val nombre: String,
    val curso: String
)

data class RegistroDto(
    val fecha: String,
    val usuario: String,
    val accion: String
)

data class CrearAplicacionRequest(
    @SerializedName("p_alumno_id") val alumnoId: Long,
    @SerializedName("p_instrumento_id") val instrumentoId: String
)

data class GuardarAlumnoRequest(
    @SerializedName("p_identificador") val identificador: String,
    @SerializedName("p_nombre") val nombre: String,
    @SerializedName("p_curso") val curso: String,
    @SerializedName("p_id") val id: Long?
)

data class GuardarInstrumentoRequest(
    @SerializedName("p_nombre") val nombre: String,
    @SerializedName("p_tipo") val tipo: String,
    @SerializedName("p_descripcion") val descripcion: String,
    @SerializedName("p_rango_edad") val rangoEdad: String,
    @SerializedName("p_instrucciones") val instrucciones: String,
    @SerializedName("p_minutos") val minutos: Int,
    @SerializedName("p_estado") val estado: String,
    @SerializedName("p_calcula_puntaje") val calculaPuntaje: Boolean,
    @SerializedName("p_id") val id: String?
)

data class IdTextoRequest(@SerializedName("p_id") val id: String)

data class GuardarPreguntaRequest(
    @SerializedName("p_instrumento_id") val instrumentoId: String,
    @SerializedName("p_texto") val texto: String,
    @SerializedName("p_alternativas") val alternativas: List<String>,
    @SerializedName("p_numero") val numero: Int?,
    @SerializedName("p_correcta") val correcta: Int?
)

data class EliminarPreguntaRequest(
    @SerializedName("p_instrumento_id") val instrumentoId: String,
    @SerializedName("p_numero") val numero: Int
)

data class IdRequest(@SerializedName("p_id") val id: Long)

data class ObservacionRequest(
    @SerializedName("p_id") val id: Long,
    @SerializedName("p_texto") val texto: String
)

data class AccionRequest(@SerializedName("p_accion") val accion: String)

/** El código solo sirve junto al identificador del alumno al que fue asignado. */
data class AccesoRequest(
    @SerializedName("p_codigo") val codigo: String,
    @SerializedName("p_identificador") val identificador: String
)

data class RespuestaRequest(
    @SerializedName("p_codigo") val codigo: String,
    @SerializedName("p_identificador") val identificador: String,
    @SerializedName("p_pregunta") val pregunta: Int,
    @SerializedName("p_alternativa") val alternativa: Int
)

data class FinalizarRequest(
    @SerializedName("p_codigo") val codigo: String,
    @SerializedName("p_identificador") val identificador: String,
    @SerializedName("p_respuestas") val respuestas: Map<String, Int>
)

data class AplicacionEstudianteDto(
    val id: Long,
    @SerializedName("id_estudiante") val idEstudiante: String,
    val nombre: String?,
    val curso: String,
    val estado: String
)

data class PreguntaEstudianteDto(
    val numero: Int,
    val texto: String,
    val alternativas: List<String>
)

data class InstrumentoEstudianteDto(
    val id: String,
    val nombre: String,
    val instrucciones: String?,
    @SerializedName("minutos_estimados") val minutosEstimados: Int,
    val preguntas: List<PreguntaEstudianteDto>
)

data class ValidacionDto(
    val resultado: String,
    val aplicacion: AplicacionEstudianteDto?,
    val respuestas: Map<String, Int>?,
    val instrumento: InstrumentoEstudianteDto?
)
