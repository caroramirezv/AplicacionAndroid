package com.example.aplicacionandroid.data.remote

import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

const val ENCABEZADO_SIN_SESION = "X-Sin-Sesion"

object SupabaseClient {
    val api: SupabaseApi by lazy {
        val http = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val original = chain.request()
                val constructor = original.newBuilder()
                    .removeHeader(ENCABEZADO_SIN_SESION)
                    .header("apikey", SupabaseConfig.CLAVE_PUBLICA)
                val token = Sesion.accessToken
                if (token != null && original.header(ENCABEZADO_SIN_SESION) == null) {
                    constructor.header("Authorization", "Bearer $token")
                }
                chain.proceed(constructor.build())
            }
            .build()

        Retrofit.Builder()
            .baseUrl(SupabaseConfig.URL)
            .client(http)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SupabaseApi::class.java)
    }
}
