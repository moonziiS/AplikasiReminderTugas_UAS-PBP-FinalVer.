package com.app.reminder

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import android.content.Context
import android.widget.Toast

class Login : AppCompatActivity() {

    private lateinit var usernameInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var loginBtn: Button
    private lateinit var regisBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        usernameInput = findViewById(R.id.username_input)
        passwordInput = findViewById(R.id.password_input)
        loginBtn = findViewById(R.id.loginBtn)
        regisBtn = findViewById(R.id.regisBtn)

        loginBtn.setOnClickListener {
            val username = usernameInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Username dan password tidak boleh kosong", Toast.LENGTH_SHORT).show()
                Log.e("Login", "Fields cannot be empty")
                return@setOnClickListener
            }

            val userManager = UserManager(this)

            if (userManager.login(username, password)) {
                // ==========================================
                // BACKEND SESSION: Simpan status login user
                // ==========================================
                val sharedPref = getSharedPreferences("UserSession", Context.MODE_PRIVATE)
                with(sharedPref.edit()) {
                    putBoolean("IS_LOGGED_IN", true)
                    putString("CURRENT_USER", username)
                    apply() // Menyimpan data di background thread
                }

                Toast.makeText(this, "Login sukses", Toast.LENGTH_SHORT).show()
                Log.i("Login", "Username entered: $username")

                // Pindah ke MainActivity dan tutup halaman login
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            } else {
                Toast.makeText(this, "Login gagal, periksa username/password", Toast.LENGTH_SHORT).show()
            }
        }

        regisBtn.setOnClickListener {
            startActivity(Intent(this, Register::class.java))
        }
    }
}