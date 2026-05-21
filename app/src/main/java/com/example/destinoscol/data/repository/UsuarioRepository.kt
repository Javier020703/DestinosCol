package com.example.destinoscol.data.repository

import com.example.destinoscol.data.model.Usuario
import com.example.destinoscol.data.remote.SupabaseManager
import io.github.jan.supabase.postgrest.from

class UsuarioRepository {

    private val client = SupabaseManager.client

    suspend fun obtenerUsuario(id: String): Usuario {

        return client
            .from("usuarios")
            .select {
                filter {
                    eq("id", id)
                }
            }
            .decodeSingle()
    }
}