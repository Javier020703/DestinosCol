package com.example.destinoscol.ui.splash

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import androidx.appcompat.app.AppCompatActivity
import com.example.destinoscol.R
import com.example.destinoscol.ui.auth.welcome.WelcomeActivity

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_splash)

        object : CountDownTimer(3000, 1000) {

            override fun onTick(millisUntilFinished: Long) {}

            override fun onFinish() {

                startActivity(
                    Intent(this@SplashActivity, WelcomeActivity::class.java)
                )

                finish()
            }

        }.start()
    }
}