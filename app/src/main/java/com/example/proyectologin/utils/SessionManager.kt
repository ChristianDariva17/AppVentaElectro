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

        private const val KEY_FAILED_ATTEMPTS = "failed_attempts"
        private const val KEY_LOCK_TIME       = "lock_time"
        private const val MAX_ATTEMPTS        = 3
        private const val LOCK_DURATION_MS    = 2 * 60 * 1000L  // 2 minutos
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

    fun registerFailedAttempt(): Int {
        val attempts = getFailedAttempts() + 1
        prefs.edit().putInt(KEY_FAILED_ATTEMPTS, attempts).apply()
        if (attempts >= MAX_ATTEMPTS) {
            prefs.edit().putLong(KEY_LOCK_TIME, System.currentTimeMillis()).apply()
        }
        return attempts
    }

    fun getFailedAttempts(): Int = prefs.getInt(KEY_FAILED_ATTEMPTS, 0)

    fun resetFailedAttempts() {
        prefs.edit()
            .putInt(KEY_FAILED_ATTEMPTS, 0)
            .remove(KEY_LOCK_TIME)
            .apply()
    }

    fun isLocked(): Boolean {
        val lockTime = prefs.getLong(KEY_LOCK_TIME, 0L)
        if (lockTime == 0L) return false
        return System.currentTimeMillis() - lockTime < LOCK_DURATION_MS
    }

    fun getRemainingLockSeconds(): Long {
        val lockTime = prefs.getLong(KEY_LOCK_TIME, 0L)
        val elapsed  = System.currentTimeMillis() - lockTime
        return ((LOCK_DURATION_MS - elapsed) / 1000).coerceAtLeast(0)
    }
}
