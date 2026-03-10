package com.example.proyectologin.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class SessionManager(context: Context) {

    companion object {
        private const val PREF_NAME       = "secure_session"
        private const val KEY_IS_LOGGED   = "is_logged_in"
        private const val KEY_USERNAME    = "username"
        private const val KEY_FULL_NAME   = "full_name"
        private const val KEY_EMAIL       = "email"
    }

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        PREF_NAME,
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    // Guardar sesión al hacer login
    fun saveSession(username: String, fullName: String = "", email: String = "") {
        prefs.edit()
            .putBoolean(KEY_IS_LOGGED, true)
            .putString(KEY_USERNAME, username)
            .putString(KEY_FULL_NAME, fullName)
            .putString(KEY_EMAIL, email)
            .apply()
    }

    // Verificar si hay sesión activa
    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED, false)

    // Obtener datos del usuario
    fun getUsername(): String  = prefs.getString(KEY_USERNAME, "") ?: ""
    fun getFullName(): String  = prefs.getString(KEY_FULL_NAME, "") ?: ""
    fun getEmail(): String     = prefs.getString(KEY_EMAIL, "") ?: ""

    // Cerrar sesión — borra todo
    fun clearSession() {
        prefs.edit().clear().apply()
    }
}
