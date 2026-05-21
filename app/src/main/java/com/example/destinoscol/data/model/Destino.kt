package com.example.destinoscol.data.model
import kotlinx.serialization.Serializable

@Serializable
data class Destino(

    val id: String? = null,

    val nombre: String = "",

    val departamento: String = "",

    val latitud: Double = 0.0,

    val longitud: Double = 0.0
)