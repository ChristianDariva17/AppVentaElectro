package com.example.proyectologin.activities

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.proyectologin.databinding.ActivityProfileBinding
import com.example.proyectologin.utils.SessionManager
import com.example.proyectologin.viewmodel.ProfileViewModel

class ProfileActivity : BaseActivity() {

    private lateinit var binding: ActivityProfileBinding
    private val viewModel: ProfileViewModel by viewModels()
    private lateinit var sessionManager: SessionManager
    private lateinit var username: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        username = sessionManager.getUsername()

        viewModel.loadUser(username)

        // Mostrar datos del usuario
        viewModel.user.observe(this) { user ->
            user?.let {
                binding.etFullName.setText(it.fullName)
                binding.etEmail.setText(it.email)
                binding.tvUsername.text = "@${it.username}"
            }
        }

        // Observar resultado de actualización
        viewModel.updateState.observe(this) { state ->
            when (state) {
                is ProfileViewModel.UpdateState.Success -> {
                    Toast.makeText(this, "✅ Actualizado correctamente", Toast.LENGTH_SHORT).show()
                    // Actualizar sesión con nuevos datos
                    sessionManager.saveSession(
                        username = username,
                        fullName = binding.etFullName.text.toString(),
                        email    = binding.etEmail.text.toString()
                    )
                    viewModel.resetState()
                }
                is ProfileViewModel.UpdateState.Error -> {
                    val msg = when (state.message) {
                        "EMPTY_FIELDS"      -> "Completa todos los campos"
                        "PASSWORD_MISMATCH" -> "Las contraseñas no coinciden"
                        "PASSWORD_TOO_SHORT"-> "La contraseña debe tener al menos 6 caracteres"
                        "WRONG_PASSWORD"    -> "La contraseña actual es incorrecta"
                        else               -> "Error inesperado"
                    }
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                    viewModel.resetState()
                }
                else -> {}
            }
        }

        // Guardar datos del perfil
        binding.btnSaveProfile.setOnClickListener {
            viewModel.updateProfile(
                username = username,
                fullName = binding.etFullName.text.toString().trim(),
                email    = binding.etEmail.text.toString().trim()
            )
        }

        // Mostrar/ocultar sección de cambio de contraseña
        binding.btnTogglePassword.setOnClickListener {
            val visible = binding.layoutChangePassword.visibility == View.VISIBLE
            binding.layoutChangePassword.visibility = if (visible) View.GONE else View.VISIBLE
            binding.btnTogglePassword.text = if (visible) "🔒 Cambiar contraseña" else "✖ Cancelar"
        }

        // Cambiar contraseña
        binding.btnSavePassword.setOnClickListener {
            viewModel.changePassword(
                username        = username,
                currentPassword = binding.etCurrentPassword.text.toString(),
                newPassword     = binding.etNewPassword.text.toString(),
                confirmPassword = binding.etConfirmPassword.text.toString()
            )
        }

        binding.btnBackFromProfile.setOnClickListener { finish() }
    }
}
