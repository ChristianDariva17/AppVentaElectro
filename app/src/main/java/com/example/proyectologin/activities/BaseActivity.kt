package com.example.proyectologin.activities

import android.content.Intent
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.proyectologin.utils.SessionManager

abstract class BaseActivity : AppCompatActivity() {

    private val SESSION_TIMEOUT_MS = 5 * 60 * 1000L  // 5 minutos
    private var pauseTime: Long = 0
    private val handler = Handler(Looper.getMainLooper())

    private val timeoutRunnable = Runnable {
        val session = SessionManager(this)
        session.clearSession()
        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("SESSION_EXPIRED", true)
        }
        startActivity(intent)
        finish()
    }

    override fun onPause() {
        super.onPause()
        pauseTime = System.currentTimeMillis()
        handler.postDelayed(timeoutRunnable, SESSION_TIMEOUT_MS)
    }

    override fun onResume() {
        super.onResume()
        handler.removeCallbacks(timeoutRunnable)
        // Si ya pasó el tiempo mientras estaba en background
        if (pauseTime > 0 &&
            System.currentTimeMillis() - pauseTime >= SESSION_TIMEOUT_MS) {
            timeoutRunnable.run()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(timeoutRunnable)
    }
}
