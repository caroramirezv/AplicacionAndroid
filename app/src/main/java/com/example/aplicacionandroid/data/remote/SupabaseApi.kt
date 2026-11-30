package com.example.aplicacionandroid.data.remote

import com.example.aplicacionandroid.model.Alumno
import com.example.aplicacionandroid.model.Aplicacion
import com.example.aplicacionandroid.model.Instrumento
import com.example.aplicacionandroid.model.RegistroActividad
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Query


typealias Cuerpo = Map<String, Any>

@JvmSuppressWildcards
interface SupabaseApi {

    @Headers("X-Sin-Sesion: 1")
    @POST("auth/v1/token")
    suspend fun login(@Query("grant_type") tipo: String, @Body body: Cuerpo): Response<AuthResponse>

    @GET("rest/v1/perfiles")
    suspend fun perfil(@Query("id") id: String, @Query("select") select: String): Response<List<Perfil>>

    @GET("rest/v1/instrumentos")
    suspend fun instrumentos(
        @Query("select") select: String,
        @Query("order") orden: String,
        @Query("preguntas.order") ordenPreguntas: String
    ): Response<List<Instrumento>>

    @GET("rest/v1/aplicaciones")
    suspend fun aplicaciones(@Query("select") select: String, @Query("order") orden: String): Response<List<Aplicacion>>

    @GET("rest/v1/alumnos")
    suspend fun alumnos(@Query("select") select: String, @Query("order") orden: String): Response<List<Alumno>>

    @GET("rest/v1/registro_actividad")
    suspend fun registro(
        @Query("select") select: String,
        @Query("order") orden: String,
        @Query("limit") limite: Int
    ): Response<List<RegistroActividad>>

    @POST("rest/v1/rpc/crear_aplicacion")
    suspend fun crearAplicacion(@Body body: Cuerpo): Response<List<Aplicacion>>

    @POST("rest/v1/rpc/regenerar_codigo")
    suspend fun regenerarCodigo(@Body body: Cuerpo): Response<List<Aplicacion>>

    @POST("rest/v1/rpc/guardar_observacion")
    suspend fun guardarObservacion(@Body body: Cuerpo): Response<Unit>

    @POST("rest/v1/rpc/marcar_revisada")
    suspend fun marcarRevisada(@Body body: Cuerpo): Response<Unit>

    @POST("rest/v1/rpc/registrar_actividad")
    suspend fun registrarActividad(@Body body: Cuerpo): Response<Unit>

    @POST("rest/v1/rpc/guardar_alumno")
    suspend fun guardarAlumno(@Body body: Cuerpo): Response<List<Alumno>>

    @POST("rest/v1/rpc/eliminar_alumno")
    suspend fun eliminarAlumno(@Body body: Cuerpo): Response<Unit>

    @POST("rest/v1/rpc/guardar_instrumento")
    suspend fun guardarInstrumento(@Body body: Cuerpo): Response<List<Instrumento>>

    @POST("rest/v1/rpc/eliminar_instrumento")
    suspend fun eliminarInstrumento(@Body body: Cuerpo): Response<Unit>

    @POST("rest/v1/rpc/guardar_pregunta")
    suspend fun guardarPregunta(@Body body: Cuerpo): Response<Unit>

    @POST("rest/v1/rpc/eliminar_pregunta")
    suspend fun eliminarPregunta(@Body body: Cuerpo): Response<Unit>

    // ---------- Flujo del alumno (con código + ID, sin cuenta) ----------
    @POST("rest/v1/rpc/estudiante_validar_codigo")
    suspend fun validarCodigo(@Body body: Cuerpo): Response<ValidacionCodigo>

    @POST("rest/v1/rpc/estudiante_iniciar")
    suspend fun iniciar(@Body body: Cuerpo): Response<Unit>

    @POST("rest/v1/rpc/estudiante_guardar_respuesta")
    suspend fun guardarRespuesta(@Body body: Cuerpo): Response<Unit>

    @POST("rest/v1/rpc/estudiante_finalizar")
    suspend fun finalizar(@Body body: Cuerpo): Response<Unit>
}
