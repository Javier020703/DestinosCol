package com.example.destinoscol.data.repository

import com.example.destinoscol.data.model.Destino
import com.example.destinoscol.data.remote.SupabaseManager
import io.github.jan.supabase.postgrest.from

object DestinoRepository {

    suspend fun obtenerDestinos(): List<Destino> {

        return SupabaseManager.client
            .from("destinos")
            .select()
            .decodeList<Destino>()
    }

    suspend fun crearDestino(destino: Destino) {

        SupabaseManager.client
            .from("destinos")
            .insert(destino)
    }

    suspend fun eliminarDestino(id: String) {

        SupabaseManager.client
            .from("destinos")
            .delete {

                filter {

                    eq("id", id)
                }
            }
    }

    suspend fun actualizarDestino(destino: Destino) {

        SupabaseManager.client
            .from("destinos")
            .update(destino) {

                filter {

                    eq("id", destino.id!!)
                }
            }
    }
}