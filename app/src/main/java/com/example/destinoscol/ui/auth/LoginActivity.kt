package com.example.destinoscol.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.destinoscol.MainActivity
import com.example.destinoscol.R
import com.example.destinoscol.data.remote.SupabaseManager
import com.google.android.material.button.MaterialButton
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText

    private lateinit var btnLogin: MaterialButton

    private lateinit var btnGoogleLogin: LinearLayout

    private lateinit var txtRegister: TextView

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_login)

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

        // LOGIN
        btnLogin.setOnClickListener {

            login()
        }

        // IR A REGISTER
        txtRegister.setOnClickListener {

            startActivity(
                Intent(this, RegisterActivity::class.java)
            )
        }
    }

    private fun login() {

        val email = etEmail.text.toString().trim()

        val password = etPassword.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {

            Toast.makeText(
                this,
                "Completa todos los campos",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        lifecycleScope.launch {

            try {

                SupabaseManager.client.auth.signInWith(Email) {

                    this.email = email

                    this.password = password
                }

                Toast.makeText(
                    this@LoginActivity,
                    "Bienvenido",
                    Toast.LENGTH_SHORT
                ).show()

                startActivity(
                    Intent(
                        this@LoginActivity,
                        MainActivity::class.java
                    )
                )

                finish()

            } catch (e: Exception) {

                Toast.makeText(
                    this@LoginActivity,
                    e.message,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}