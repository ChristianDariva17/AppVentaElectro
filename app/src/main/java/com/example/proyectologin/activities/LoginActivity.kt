package com.example.proyectologin.activities

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.proyectologin.MainActivity
import com.example.proyectologin.databinding.ActivityLoginBinding
import com.example.proyectologin.utils.InputValidation
import com.example.proyectologin.utils.SessionManager
import com.example.proyectologin.viewmodel.LoginViewModel

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var session: SessionManager
    private val viewModel: LoginViewModel by viewModels()
    private var countDownTimer: CountDownTimer? = null

    private lateinit var inputValidation: InputValidation

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        session = SessionManager(this)

        // Verificar sesión activa
        if (session.isLoggedIn()) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (intent.getBooleanExtra("SESSION_EXPIRED", false)) {
            Toast.makeText(this, "⏱️ Sesión expirada por inactividad", Toast.LENGTH_LONG).show()
        }


        // Verificar si está bloqueado al abrir
        if (session.isLocked()) {
            startCountDown()
        }

        observeViewModel()

        binding.btnLogin.setOnClickListener {
            if (session.isLocked()) {
                showLockMessage()
                return@setOnClickListener
            }
            val username = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            viewModel.login(username, password)
        }

        binding.tvGoToRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        inputValidation = InputValidation(this)

        // Validación en tiempo real en login
        inputValidation.addRealTimeValidation(binding.etUsername) { value ->
            if (value.isEmpty()) null else if (value.length < 4) "Mínimo 4 caracteres" else null
        }
        inputValidation.addRealTimeValidation(binding.etPassword) { value ->
            if (value.isEmpty()) null else if (value.length < 6) "Mínimo 6 caracteres" else null
        }

    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnLogin.isEnabled = !isLoading && !session.isLocked()
        }

        viewModel.loginResult.observe(this) { result ->
            result ?: return@observe
            if (result) {
                session.resetFailedAttempts()
                val intent = Intent(this, MainActivity::class.java)
                intent.putExtra("USERNAME", binding.etUsername.text.toString().trim())
                startActivity(intent)
                finish()
            } else {
                val attempts = session.registerFailedAttempt()
                val remaining = 3 - attempts
                if (session.isLocked()) {
                    startCountDown()
                } else {
                    binding.tvAttempts.visibility = View.VISIBLE
                    binding.tvAttempts.text = "⚠️ Intento fallido. Te quedan $remaining intento(s)."
                    Toast.makeText(this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show()
                }
            }
            viewModel.resetLoginResult()
        }
    }

    private fun startCountDown() {
        binding.btnLogin.isEnabled = false
        binding.tvAttempts.visibility = View.GONE
        binding.tvLockMessage.visibility = View.VISIBLE

        countDownTimer?.cancel()
        countDownTimer = object : CountDownTimer(
            session.getRemainingLockSeconds() * 1000, 1000
        ) {
            override fun onTick(millisUntilFinished: Long) {
                val secs = millisUntilFinished / 1000
                binding.tvLockMessage.text =
                    "🔒 Cuenta bloqueada. Intenta en ${secs}s"
            }
            override fun onFinish() {
                session.resetFailedAttempts()
                binding.tvLockMessage.visibility = View.GONE
                binding.btnLogin.isEnabled = true
            }
        }.start()
    }

    private fun showLockMessage() {
        binding.tvLockMessage.visibility = View.VISIBLE
        binding.tvLockMessage.text =
            "🔒 Cuenta bloqueada. Espera ${session.getRemainingLockSeconds()}s"
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }
}
