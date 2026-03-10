package com.example.proyectologin.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.proyectologin.database.AppDatabase
import com.example.proyectologin.database.DatabaseHelper
import com.example.proyectologin.model.User
import com.example.proyectologin.repository.SalesRepository
import kotlinx.coroutines.launch

class RegisterViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SalesRepository(AppDatabase.getDatabase(application))

    sealed class RegisterState {
        object Idle : RegisterState()
        object Loading : RegisterState()
        object Success : RegisterState()
        data class Error(val message: String) : RegisterState()
    }

    private val _registerState = MutableLiveData<RegisterState>(RegisterState.Idle)
    val registerState: LiveData<RegisterState> = _registerState

    fun register(fullName: String, email: String, username: String, password: String) {
        _registerState.value = RegisterState.Loading

        viewModelScope.launch {
            val emailExists = repository.isEmailExists(email)
            if (emailExists) {
                _registerState.postValue(RegisterState.Error("EMAIL_EXISTS"))
                return@launch
            }

            val usernameExists = repository.isUsernameExists(username)
            if (usernameExists) {
                _registerState.postValue(RegisterState.Error("USERNAME_EXISTS"))
                return@launch
            }

            val user = User(
                fullName = fullName,
                email = email,
                username = username,
                password = DatabaseHelper.hashPassword(password)
            )

            val rowId = repository.registerUser(user)
            if (rowId > 0) {
                _registerState.postValue(RegisterState.Success)
            } else {
                _registerState.postValue(RegisterState.Error("DB_ERROR"))
            }
        }
    }
}
