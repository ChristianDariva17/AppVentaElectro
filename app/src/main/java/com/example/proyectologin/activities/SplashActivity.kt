package com.example.proyectologin.activities

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.proyectologin.MainActivity
import com.example.proyectologin.utils.SessionManager

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // No necesita layout, solo decide a dónde ir

        val session = SessionManager(this)

        if (session.isLoggedIn()) {
            // Ya hay sesión → ir directo a MainActivity
            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra("USERNAME", session.getUsername())
            startActivity(intent)
        } else {
            // Sin sesión → ir a Login
            startActivity(Intent(this, LoginActivity::class.java))
        }
        finish() // Cierra el Splash para que no quede en el back stack
    }
}
