package com.example.proyectologin.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.proyectologin.database.AppDatabase
import com.example.proyectologin.model.SaleSummary
import kotlinx.coroutines.launch

class DashboardViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.getDatabase(app).saleDao()

    val salesSummary  = MutableLiveData<List<SaleSummary>>()
    val totalRevenue  = MutableLiveData<Double>()
    val totalSales    = MutableLiveData<Int>()
    val isLoading     = MutableLiveData<Boolean>()

    fun loadDashboard(username: String) {
        isLoading.value = true
        viewModelScope.launch {
            salesSummary.postValue(dao.getSalesSummaryByUser(username))
            totalRevenue.postValue(dao.getTotalRevenue(username) ?: 0.0)
            totalSales.postValue(dao.getTotalSalesCount(username))
            isLoading.postValue(false)
        }
    }
}
