package com.example.proyectologin.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.proyectologin.database.AppDatabase
import com.example.proyectologin.model.Product
import kotlinx.coroutines.launch

import androidx.lifecycle.MutableLiveData
import com.example.proyectologin.database.AppDatabase
import com.example.proyectologin.model.Product
import kotlinx.coroutines.launch

class AdminViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.getDatabase(app).productDao()

    val allProducts: LiveData<List<Product>> = dao.getAllProducts()

    private val _operationStatus = MutableLiveData<Pair<Boolean, String>?>()
    val operationStatus: LiveData<Pair<Boolean, String>?> = _operationStatus

    fun addProduct(name: String, price: Double, stock: Int) {
        if (name.isBlank() || price <= 0) {
            _operationStatus.value = false to "Datos inválidos"
            return
        }

        viewModelScope.launch {
            try {
                dao.insertProduct(Product(name = name, price = price, stock = stock))
                _operationStatus.postValue(true to "Producto agregado")
            } catch (e: Exception) {
                _operationStatus.postValue(false to "Error: ${e.message}")
            }
        }
    }

    fun updateProduct(product: Product) {
        if (product.name.isBlank() || product.price <= 0) {
            _operationStatus.value = false to "Datos inválidos"
            return
        }

        viewModelScope.launch {
            try {
                dao.updateProduct(product)
                _operationStatus.postValue(true to "Producto actualizado")
            } catch (e: Exception) {
                _operationStatus.postValue(false to "Error: ${e.message}")
            }
        }
    }

    fun deleteProduct(id: Int) {
        viewModelScope.launch {
            try {
                dao.softDeleteProduct(id)
                _operationStatus.postValue(true to "Producto desactivado")
            } catch (e: Exception) {
                _operationStatus.postValue(false to "Error: ${e.message}")
            }
        }
    }

    fun resetStatus() {
        _operationStatus.value = null
    }
}
