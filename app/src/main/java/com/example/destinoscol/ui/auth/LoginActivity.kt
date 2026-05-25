package com.example.destinoscol.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.lifecycleScope
import com.example.destinoscol.MainActivity
import com.example.destinoscol.R
import com.example.destinoscol.data.remote.SupabaseManager
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.material.button.MaterialButton
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.builtin.IDToken
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.launch
import android.util.Log

class LoginActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: MaterialButton
    private lateinit var btnGoogleLogin: LinearLayout
    private lateinit var txtRegister: TextView

    // Reemplaza con tu Web Client ID de Google Cloud Console
    private val WEB_CLIENT_ID = "971423395609-tak4ihb5hf7vvmmvl7h6mkfplrcciv4c.apps.googleusercontent.com"

    override fun onCreate(savedInstanceState: Bundle?) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(android.R.id.content)
        ) { view, insets ->
            val imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime())
            val navInsets = insets.getInsets(
                WindowInsetsCompat.Type.navigationBars()
            )
            view.setPadding(0, 0, 0, maxOf(imeInsets.bottom, navInsets.bottom))
            insets
        }

        inicializarVistas()
        eventos()
    }

    private fun inicializarVistas() {
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        btnGoogleLogin = findViewById(R.id.btnGoogleLogin)
        txtRegister = findViewById(R.id.txtRegister)
    }

    private fun eventos() {
        btnLogin.setOnClickListener { login() }
        btnGoogleLogin.setOnClickListener { loginConGoogle() }
        txtRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun login() {
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos",
                Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                SupabaseManager.client.auth.signInWith(Email) {
                    this.email = email
                    this.password = password
                }
                startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                finish()
            } catch (e: Exception) {
                Toast.makeText(this@LoginActivity, e.message,
                    Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun loginConGoogle() {
        lifecycleScope.launch {
            try {
                val credentialManager = CredentialManager.create(
                    this@LoginActivity
                )

                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(WEB_CLIENT_ID)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val result = credentialManager.getCredential(
                    context = this@LoginActivity,
                    request = request
                )

                val googleCredential = GoogleIdTokenCredential
                    .createFrom(result.credential.data)
                val idToken = googleCredential.idToken

                // Autenticar con Supabase
                SupabaseManager.client.auth.signInWith(IDToken) {
                    this.idToken = idToken
                    this.provider = Google
                }

                // Si es primer login, crear fila en usuarios
                val user = SupabaseManager.client.auth.currentUserOrNull()
                val userId = user?.id

                if (userId != null) {
                    val existe = try {
                        SupabaseManager.client
                            .from("usuarios")
                            .select { filter { eq("id", userId) } }
                            .decodeList<com.example.destinoscol.data.model.Usuario>()
                            .isNotEmpty()
                    } catch (e: Exception) { false }

                    if (!existe) {
                        val email = user.email ?: ""
                        val nombre = email.substringBefore("@")
                        SupabaseManager.client
                            .from("usuarios")
                            .insert(
                                mapOf(
                                    "id" to userId,
                                    "nombres" to nombre,
                                    "apellidos" to "",
                                    "correo" to email,
                                    "rol" to "viajero"
                                )
                            )
                    }
                }

                startActivity(
                    Intent(this@LoginActivity, MainActivity::class.java)
                )
                finish()

            } catch (e: GetCredentialException) {

                e.printStackTrace()

                Toast.makeText(
                    this@LoginActivity,
                    "ERROR GOOGLE: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            } catch (e: Exception) {

                e.printStackTrace()

                Toast.makeText(
                    this@LoginActivity,
                    "ERROR GENERAL: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}