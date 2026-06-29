package com.app.reminder

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import android.content.Context
import android.os.Handler
import android.os.Looper

class SplashScreen : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash_screen)

        Handler(Looper.getMainLooper()).postDelayed({
            // ==========================================
            // BACKEND SESSION: Cek apakah user sudah login
            // ==========================================
            val sharedPref = getSharedPreferences("UserSession", Context.MODE_PRIVATE)
            val isLoggedIn = sharedPref.getBoolean("IS_LOGGED_IN", false)

            if (isLoggedIn) {
                // Jika sudah pernah login, langsung gass ke MainActivity
                startActivity(Intent(this, MainActivity::class.java))
            } else {
                // Jika belum, wajib ke halaman Login dulu
                startActivity(Intent(this, Login::class.java))
            }

            finish()
        }, 500)
    }
}