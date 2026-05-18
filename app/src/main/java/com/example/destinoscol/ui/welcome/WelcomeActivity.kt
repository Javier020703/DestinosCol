package com.example.destinoscol.ui.welcome

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.destinoscol.R
import com.example.destinoscol.ui.auth.LoginActivity

class WelcomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_welcome)

        val btnComenzar = findViewById<Button>(R.id.btnComenzar)

        // PASAR AUTOMATICAMENTE
        Handler(Looper.getMainLooper()).postDelayed({

            startActivity(
                Intent(this@WelcomeActivity, LoginActivity::class.java)
            )

            finish()

        }, 3000)

        // BOTON MANUAL
        btnComenzar.setOnClickListener {

            startActivity(
                Intent(this, LoginActivity::class.java)
            )

            finish()

        }

    }
}