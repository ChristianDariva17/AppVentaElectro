package com.example.proyectologin.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.proyectologin.databinding.ActivityRegisterBinding
import com.example.proyectologin.utils.InputValidation
import com.example.proyectologin.viewmodel.RegisterViewModel

class RegisterActivity : AppCompatActivity(), View.OnClickListener {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var inputValidation: InputValidation
    private val viewModel: RegisterViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        inputValidation = InputValidation(this)

        binding.btnRegister.setOnClickListener(this)
        binding.tvGoToLogin.setOnClickListener(this)

        observeViewModel()

        setupRealTimeValidations()
    }

    override fun onClick(v: View) {
        when (v.id) {
            binding.btnRegister.id -> registerUser()
            binding.tvGoToLogin.id -> goToLogin()
        }
    }

    private fun registerUser() {
        // Validaciones
        if (!inputValidation.isInputEditTextFilled(binding.etFullName, "Ingresa tu nombre completo")) return
        if (!inputValidation.isInputEditTextFilled(binding.etEmail, "Ingresa tu correo")) return
        if (!inputValidation.isInputEditTextEmail(binding.etEmail, "Correo electrónico inválido")) return
        if (!inputValidation.isInputEditTextFilled(binding.etUsername, "Ingresa un nombre de usuario")) return
        if (!inputValidation.isInputEditTextMinLength(binding.etUsername, 4, "Mínimo 4 caracteres")) return
        if (!inputValidation.isInputEditTextFilled(binding.etPassword, "Ingresa una contraseña")) return
        if (!inputValidation.isInputEditTextMinLength(binding.etPassword, 6, "Mínimo 6 caracteres")) return
        if (!inputValidation.isInputEditTextMatches(binding.etPassword, binding.etConfirmPassword, "Las contraseñas no coinciden")) return

        // Captura valores y delega al ViewModel
        viewModel.register(
            fullName = binding.etFullName.text.toString().trim(),
            email    = binding.etEmail.text.toString().trim(),
            username = binding.etUsername.text.toString().trim(),
            password = binding.etPassword.text.toString().trim()
        )
    }

    private fun observeViewModel() {
        viewModel.registerState.observe(this) { state ->
            when (state) {
                is RegisterViewModel.RegisterState.Loading -> {
                    binding.btnRegister.isEnabled = false
                    binding.btnRegister.text = "Registrando..."
                }
                is RegisterViewModel.RegisterState.Success -> {
                    Toast.makeText(this,
                        "¡Registro exitoso! Ahora puedes iniciar sesión.",
                        Toast.LENGTH_LONG).show()
                    clearFields()
                    goToLogin()
                }
                is RegisterViewModel.RegisterState.Error -> {
                    binding.btnRegister.isEnabled = true
                    binding.btnRegister.text = "Registrarse"
                    when (state.message) {
                        "EMAIL_EXISTS"    -> {
                            binding.etEmail.error = "Este correo ya está registrado"
                            binding.etEmail.requestFocus()
                        }
                        "USERNAME_EXISTS" -> {
                            binding.etUsername.error = "Este usuario ya existe"
                            binding.etUsername.requestFocus()
                        }
                        else -> Toast.makeText(this,
                            "Error al registrar. Intenta nuevamente.",
                            Toast.LENGTH_SHORT).show()
                    }
                }
                else -> {
                    binding.btnRegister.isEnabled = true
                    binding.btnRegister.text = "Registrarse"
                }
            }
        }
    }

    private fun clearFields() {
        binding.etFullName.text?.clear()
        binding.etEmail.text?.clear()
        binding.etUsername.text?.clear()
        binding.etPassword.text?.clear()
        binding.etConfirmPassword.text?.clear()
    }

    private fun goToLogin() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    private fun setupRealTimeValidations() {
        // Nombre completo
        inputValidation.addRealTimeValidation(binding.etFullName) { value ->
            when {
                value.isEmpty()  -> null  // No mostrar error si está vacío (aún no ha tocado)
                value.length < 3 -> "Mínimo 3 caracteres"
                else             -> null
            }
        }

        // Email
        inputValidation.addRealTimeValidation(binding.etEmail) { value ->
            when {
                value.isEmpty() -> null
                !android.util.Patterns.EMAIL_ADDRESS.matcher(value).matches() ->
                    "Correo electrónico inválido"
                else -> null
            }
        }

        // Username
        inputValidation.addRealTimeValidation(binding.etUsername) { value ->
            when {
                value.isEmpty()  -> null
                value.length < 4 -> "Mínimo 4 caracteres"
                value.contains(" ") -> "Sin espacios permitidos"
                else             -> null
            }
        }

        // Contraseña
        inputValidation.addRealTimeValidation(binding.etPassword) { value ->
            when {
                value.isEmpty()  -> null
                value.length < 6 -> "Mínimo 6 caracteres"
                else             -> null
            }
        }

        // Confirmar contraseña
        inputValidation.addRealTimeValidation(binding.etConfirmPassword) { value ->
            val password = binding.etPassword.text.toString().trim()
            when {
                value.isEmpty()      -> null
                value != password    -> "Las contraseñas no coinciden"
                else                 -> null
            }
        }
    }
}
