package com.example.destinoscol.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.destinoscol.R
import com.example.destinoscol.data.remote.SupabaseManager
import com.google.android.material.button.MaterialButton
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var etNombres: EditText
    private lateinit var etApellidos: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnRegister: MaterialButton
    private lateinit var checkTerminos: CheckBox
    private lateinit var txtIrLogin: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        // Teclado virtual Android 15+
        WindowCompat.setDecorFitsSystemWindows(window, false)

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        // IME insets
        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(android.R.id.content)
        ) { view, insets ->
            val imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime())
            val navInsets = insets.getInsets(
                WindowInsetsCompat.Type.navigationBars()
            )
            view.setPadding(
                0, 0, 0,
                maxOf(imeInsets.bottom, navInsets.bottom)
            )
            insets
        }

        inicializar()
        eventos()
    }

    private fun inicializar() {
        etNombres = findViewById(R.id.etNombres)
        etApellidos = findViewById(R.id.etApellidos)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        btnRegister = findViewById(R.id.btnRegister)
        checkTerminos = findViewById(R.id.checkTerminos)
        txtIrLogin = findViewById(R.id.txtIrLogin)
    }

    private fun eventos() {
        btnRegister.setOnClickListener { registrar() }
        txtIrLogin.setOnClickListener { finish() }
    }

    private fun registrar() {
        val nombres = etNombres.text.toString().trim()
        val apellidos = etApellidos.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val confirmPassword = etConfirmPassword.text.toString().trim()

        if (nombres.isEmpty() || apellidos.isEmpty() ||
            email.isEmpty() || password.isEmpty() ||
            confirmPassword.isEmpty()
        ) {
            Toast.makeText(
                this, "Completa todos los campos",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (password != confirmPassword) {
            Toast.makeText(
                this, "Las contraseñas no coinciden",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (!checkTerminos.isChecked) {
            Toast.makeText(
                this, "Debes aceptar términos",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        lifecycleScope.launch {
            try {
                SupabaseManager.client.auth.signUpWith(Email) {
                    this.email = email
                    this.password = password
                }

                val userId = SupabaseManager.client.auth
                    .currentUserOrNull()?.id

                if (userId == null) {
                    Toast.makeText(
                        this@RegisterActivity,
                        "No se pudo obtener usuario",
                        Toast.LENGTH_LONG
                    ).show()
                    return@launch
                }

                SupabaseManager.client
                    .from("usuarios")
                    .insert(
                        mapOf(
                            "id" to userId,
                            "nombres" to nombres,
                            "apellidos" to apellidos,
                            "correo" to email,
                            "rol" to "viajero"
                        )
                    )

                Toast.makeText(
                    this@RegisterActivity,
                    "Usuario creado correctamente",
                    Toast.LENGTH_LONG
                ).show()
                startActivity(
                    Intent(this@RegisterActivity, LoginActivity::class.java)
                )
                finish()

            } catch (e: Exception) {
                Toast.makeText(
                    this@RegisterActivity,
                    e.message,
                    Toast.LENGTH_LONG
                ).show()
                e.printStackTrace()
            }
        }
    }
}