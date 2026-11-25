package com.example.aplicacionandroid.model

data class Aplicacion(
    val id: Int,
    val estudiante: Estudiante,
    val instrumentoId: String,
    val codigo: String,
    val codigoGeneradoEn: Long,
    val estado: EstadoAplicacion = EstadoAplicacion.PENDIENTE,
    val fechaCreacion: Long,
    val fechaInicio: Long? = null,
    val fechaFin: Long? = null,
    val respuestas: Map<Int, Int> = emptyMap(),
    val puntaje: Int? = null,
    val observacion: String = "",
    val creadaPor: String,
    val alumnoId: Int? = null,
    val alumnoNombre: String = ""
) {
    val codigoActivo: Boolean
        get() = estado == EstadoAplicacion.PENDIENTE || estado == EstadoAplicacion.EN_DESARROLLO

    val terminada: Boolean
        get() = estado == EstadoAplicacion.FINALIZADA || estado == EstadoAplicacion.REVISADA
    val etiquetaAlumno: String
        get() = alumnoNombre.ifBlank { "Estudiante ${estudiante.idEstudiante}" }
}

data class RegistroActividad(
    val fecha: Long,
    val usuario: String,
    val accion: String
)
