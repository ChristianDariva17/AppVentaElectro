package com.example.proyectologin.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.proyectologin.database.AppDatabase
import com.example.proyectologin.model.Sale
import com.example.proyectologin.repository.SalesRepository
import kotlinx.coroutines.launch

class SalesHistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SalesRepository(AppDatabase.getDatabase(application))

    private val _sales = MutableLiveData<List<Sale>>()
    val sales: LiveData<List<Sale>> = _sales

    fun loadSales(username: String) {
        viewModelScope.launch {
            _sales.postValue(repository.getSalesByUser(username))
        }
    }
}
