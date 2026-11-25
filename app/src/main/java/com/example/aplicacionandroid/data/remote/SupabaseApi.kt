package com.example.aplicacionandroid.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Query

interface SupabaseApi {

    @Headers("X-Sin-Sesion: 1")
    @POST("auth/v1/token")
    suspend fun loginAuth(
        @Query("grant_type") tipo: String,
        @Body body: AuthLoginRequest
    ): AuthResponse

    @Headers("X-Sin-Sesion: 1")
    @POST("auth/v1/token")
    suspend fun refrescar(
        @Query("grant_type") tipo: String,
        @Body body: AuthRefreshRequest
    ): AuthResponse

    @GET("rest/v1/perfiles")
    suspend fun perfil(
        @Query("id") id: String,
        @Query("select") select: String
    ): List<PerfilDto>

    @GET("rest/v1/instrumentos")
    suspend fun instrumentos(
        @Query("select") select: String,
        @Query("order") orden: String,
        @Query("preguntas.order") ordenPreguntas: String
    ): List<InstrumentoDto>

    @GET("rest/v1/aplicaciones")
    suspend fun aplicaciones(
        @Query("select") select: String,
        @Query("order") orden: String
    ): List<AplicacionDto>

    @GET("rest/v1/alumnos")
    suspend fun alumnos(
        @Query("select") select: String,
        @Query("order") orden: String
    ): List<AlumnoDto>

    @GET("rest/v1/registro_actividad")
    suspend fun registro(
        @Query("select") select: String,
        @Query("order") orden: String,
        @Query("limit") limite: Int
    ): List<RegistroDto>

    @POST("rest/v1/rpc/crear_aplicacion")
    suspend fun crearAplicacion(@Body body: CrearAplicacionRequest): List<AplicacionDto>

    @POST("rest/v1/rpc/guardar_alumno")
    suspend fun guardarAlumno(@Body body: GuardarAlumnoRequest): List<AlumnoDto>

    @POST("rest/v1/rpc/eliminar_alumno")
    suspend fun eliminarAlumno(@Body body: IdRequest)

    @POST("rest/v1/rpc/guardar_instrumento")
    suspend fun guardarInstrumento(@Body body: GuardarInstrumentoRequest): List<InstrumentoDto>

    @POST("rest/v1/rpc/eliminar_instrumento")
    suspend fun eliminarInstrumento(@Body body: IdTextoRequest)

    @POST("rest/v1/rpc/guardar_pregunta")
    suspend fun guardarPregunta(@Body body: GuardarPreguntaRequest)

    @POST("rest/v1/rpc/eliminar_pregunta")
    suspend fun eliminarPregunta(@Body body: EliminarPreguntaRequest)

    @POST("rest/v1/rpc/regenerar_codigo")
    suspend fun regenerarCodigo(@Body body: IdRequest): List<AplicacionDto>

    @POST("rest/v1/rpc/guardar_observacion")
    suspend fun guardarObservacion(@Body body: ObservacionRequest)

    @POST("rest/v1/rpc/marcar_revisada")
    suspend fun marcarRevisada(@Body body: IdRequest)

    @POST("rest/v1/rpc/registrar_actividad")
    suspend fun registrarActividad(@Body body: AccionRequest)

    @POST("rest/v1/rpc/estudiante_validar_codigo")
    suspend fun validarCodigo(@Body body: AccesoRequest): ValidacionDto

    @POST("rest/v1/rpc/estudiante_iniciar")
    suspend fun iniciar(@Body body: AccesoRequest)

    @POST("rest/v1/rpc/estudiante_guardar_respuesta")
    suspend fun guardarRespuesta(@Body body: RespuestaRequest)

    @POST("rest/v1/rpc/estudiante_finalizar")
    suspend fun finalizar(@Body body: FinalizarRequest)
}
