package com.example.proyectologin.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.proyectologin.database.AppDatabase
import com.example.proyectologin.model.User
import com.example.proyectologin.repository.SalesRepository
import com.example.proyectologin.utils.PasswordUtils
import kotlinx.coroutines.launch

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SalesRepository(AppDatabase.getDatabase(application))

    private val _user = MutableLiveData<User?>()
    val user: LiveData<User?> = _user

    sealed class UpdateState {
        object Idle : UpdateState()
        object Success : UpdateState()
        data class Error(val message: String) : UpdateState()
    }

    private val _updateState = MutableLiveData<UpdateState>(UpdateState.Idle)
    val updateState: LiveData<UpdateState> = _updateState

    fun loadUser(username: String) = viewModelScope.launch {
        _user.postValue(repository.getUserByUsername(username))
    }

    fun updateProfile(username: String, fullName: String, email: String) {
        if (fullName.isBlank() || email.isBlank()) {
            _updateState.value = UpdateState.Error("EMPTY_FIELDS")
            return
        }
        viewModelScope.launch {
            repository.updateProfile(username, fullName, email)
            _updateState.postValue(UpdateState.Success)
        }
    }

    fun changePassword(username: String, currentPassword: String, newPassword: String, confirmPassword: String) {
        if (newPassword != confirmPassword) {
            _updateState.value = UpdateState.Error("PASSWORD_MISMATCH")
            return
        }
        if (newPassword.length < 6) {
            _updateState.value = UpdateState.Error("PASSWORD_TOO_SHORT")
            return
        }
        viewModelScope.launch {
            val user = repository.getUserByUsername(username)
            if (user?.password != PasswordUtils.hashPassword(currentPassword)) {
                _updateState.postValue(UpdateState.Error("WRONG_PASSWORD"))
                return@launch
            }
            repository.updatePassword(username, PasswordUtils.hashPassword(newPassword))
            _updateState.postValue(UpdateState.Success)
        }
    }

    fun resetState() { _updateState.value = UpdateState.Idle }
}
