package com.example.proyectologin.activities

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.example.proyectologin.MainActivity
import com.example.proyectologin.R
import com.example.proyectologin.databinding.ActivitySplashBinding
import com.example.proyectologin.utils.SessionManager

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Animaciones
        val slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up)
        val fadeIn  = AnimationUtils.loadAnimation(this, R.anim.fade_in)

        binding.ivLogo.startAnimation(slideUp)
        binding.tvAppName.startAnimation(fadeIn)
        binding.tvTagline.startAnimation(fadeIn)

        // Navegar después de 2.5 segundos
        binding.root.postDelayed({
            val session = SessionManager(this)
            val intent = if (session.isLoggedIn()) {
                Intent(this, MainActivity::class.java).apply {
                    putExtra("USERNAME", session.getUsername())
                }
            } else {
                Intent(this, LoginActivity::class.java)
            }
            startActivity(intent)
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
            finish()
        }, 2500)
    }
}
