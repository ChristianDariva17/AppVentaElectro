package com.example.proyectologin.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.proyectologin.database.AppDatabase
import com.example.proyectologin.model.Product
import kotlinx.coroutines.launch

class AdminViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.getDatabase(app).productDao()

    val allProducts: LiveData<List<Product>> = dao.getAllProducts()

    fun addProduct(name: String, price: Double, stock: Int) {
        viewModelScope.launch {
            dao.insertProduct(Product(name = name, price = price, stock = stock))
        }
    }

    fun updateProduct(product: Product) {
        viewModelScope.launch {
            dao.updateProduct(product)
        }
    }

    fun deleteProduct(id: Int) {
        viewModelScope.launch {
            dao.softDeleteProduct(id)
        }
    }
}
