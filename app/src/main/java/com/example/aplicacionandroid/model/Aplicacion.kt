package com.example.aplicacionandroid.model

import com.google.gson.annotations.SerializedName

const val LONGITUD_CODIGO = 6
const val VIGENCIA_CODIGO_MS = 2L * 60 * 60 * 1000
data class RespuestaServidor(
    @SerializedName("pregunta_numero") val preguntaNumero: Int,
    val alternativa: Int
)

data class AlumnoRef(val nombre: String?)

data class Aplicacion(
    val id: Int,
    @SerializedName("id_estudiante") val idEstudiante: String,
    val curso: String,
    @SerializedName("instrumento_id") val instrumentoId: String,
    val codigo: String,
    @SerializedName("codigo_generado_en") val codigoGeneradoEnIso: String,
    val estado: EstadoAplicacion,
    @SerializedName("fecha_creacion") val fechaCreacionIso: String,
    @SerializedName("fecha_inicio") val fechaInicioIso: String? = null,
    @SerializedName("fecha_fin") val fechaFinIso: String? = null,
    val puntaje: Int? = null,
    @SerializedName("observacion") val observacionServidor: String? = null,
    @SerializedName("creada_por") val creadaPor: String,
    @SerializedName("alumno_id") val alumnoId: Int? = null,
    @SerializedName("respuestas") val respuestasServidor: List<RespuestaServidor>? = null,
    @SerializedName("alumnos") val alumno: AlumnoRef? = null
) {
    val estudiante: Estudiante get() = Estudiante(idEstudiante, curso)

    val codigoGeneradoEn: Long get() = isoAMillis(codigoGeneradoEnIso)
    val fechaCreacion: Long get() = isoAMillis(fechaCreacionIso)
    val fechaInicio: Long? get() = fechaInicioIso?.let { isoAMillis(it) }
    val fechaFin: Long? get() = fechaFinIso?.let { isoAMillis(it) }

    val observacion: String get() = observacionServidor.orEmpty()
    val alumnoNombre: String get() = alumno?.nombre.orEmpty()

    /** idPregunta -> índice de la alternativa elegida */
    val respuestas: Map<Int, Int>
        get() = respuestasServidor.orEmpty().associate { it.preguntaNumero to it.alternativa }

    val codigoActivo: Boolean
        get() = estado == EstadoAplicacion.PENDIENTE || estado == EstadoAplicacion.EN_DESARROLLO

    val terminada: Boolean
        get() = estado == EstadoAplicacion.FINALIZADA || estado == EstadoAplicacion.REVISADA
    val etiquetaAlumno: String
        get() = alumnoNombre.ifBlank { "Estudiante $idEstudiante" }
}

data class RegistroActividad(
    @SerializedName("fecha") val fechaIso: String,
    val usuario: String,
    val accion: String
) {
    val fecha: Long get() = isoAMillis(fechaIso)
}
