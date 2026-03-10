package com.example.proyectologin.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.proyectologin.database.AppDatabase
import com.example.proyectologin.repository.SalesRepository
import com.example.proyectologin.database.DatabaseHelper
import com.example.proyectologin.utils.SessionManager
import kotlinx.coroutines.launch

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SalesRepository(AppDatabase.getDatabase(application))

    private val sessionManager = SessionManager(application)
    // Estado del login: null=inactivo, true=éxito, false=error
    private val _loginResult = MutableLiveData<Boolean?>()
    val loginResult: LiveData<Boolean?> = _loginResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun login(username: String, password: String) {
        if (username.isEmpty() || password.isEmpty()) {
            _loginResult.value = false
            return
        }

        _isLoading.value = true
        viewModelScope.launch {
            val hashedPassword = DatabaseHelper.hashPassword(password)
            val success = repository.checkUser(username, hashedPassword)

            if (success) {
                sessionManager.saveSession(username = username) // ← Guarda la sesión
            }

            _isLoading.postValue(false)
            _loginResult.postValue(success)
        }
    }

    fun resetLoginResult() {
        _loginResult.value = null
    }
}
