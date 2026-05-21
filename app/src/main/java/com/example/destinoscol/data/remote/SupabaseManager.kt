package com.example.destinoscol.data.remote

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.postgrest.Postgrest

object SupabaseManager {

    val client: SupabaseClient = createSupabaseClient(

        supabaseUrl = "https://dzpavpwuatzrqnrxmtfs.supabase.co",

        supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImR6cGF2cHd1YXR6cnFucnhtdGZzIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzkwNjc0OTIsImV4cCI6MjA5NDY0MzQ5Mn0.Iv0CB06Vv66IZ1iBE1AuT9JCceA8q4lHtVA0TtsL7xw"

    ) {

        install(Auth)

        install(Postgrest)

        install(Storage)
    }
}