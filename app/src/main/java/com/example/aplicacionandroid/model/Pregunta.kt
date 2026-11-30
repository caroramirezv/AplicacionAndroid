package com.example.aplicacionandroid.model

import com.google.gson.annotations.SerializedName

data class Pregunta(
    @SerializedName("numero") val id: Int,
    val texto: String,
    val alternativas: List<String>,
    val correcta: Int? = null
)
