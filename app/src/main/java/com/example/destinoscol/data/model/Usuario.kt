package com.example.destinoscol.data.model

import kotlinx.serialization.Serializable


@Serializable
data class Usuario(
    val id: String? = null,
    val nombres: String = "",
    val apellidos: String = "",
    val correo: String = "",
    val foto_url: String? = null,   // ← AGREGA ESTO
    val rol: String = "viajero"
)