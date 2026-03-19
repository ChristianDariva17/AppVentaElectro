package com.example.proyectologin.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.proyectologin.database.AppDatabase
import com.example.proyectologin.repository.SalesRepository
import com.example.proyectologin.utils.PdfExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File

class ExportViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = SalesRepository(AppDatabase.getDatabase(app))

    val exportedFile  = MutableLiveData<File?>()
    val isLoading     = MutableLiveData<Boolean>()
    val errorMessage  = MutableLiveData<String?>()

    fun exportToPdf(username: String) {
        isLoading.value = true
        viewModelScope.launch(Dispatchers.IO) {
            val sales = repository.getAllSalesByUser(username)
            if (sales.isEmpty()) {
                errorMessage.postValue("No hay ventas para exportar")
                isLoading.postValue(false)
                return@launch
            }
            val file = PdfExporter.exportSalesToPdf(getApplication(), sales, username)
            exportedFile.postValue(file)
            isLoading.postValue(false)
        }
    }
}
