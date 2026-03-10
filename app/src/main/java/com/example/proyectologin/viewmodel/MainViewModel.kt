package com.example.proyectologin.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.proyectologin.database.AppDatabase
import com.example.proyectologin.model.Product
import com.example.proyectologin.repository.SalesRepository
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SalesRepository(AppDatabase.getDatabase(application))

    private val _products = MutableLiveData<List<Product>>()
    val products: LiveData<List<Product>> = _products

    private val _cartCount = MutableLiveData<Int>(0)
    val cartCount: LiveData<Int> = _cartCount

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    val cartItems = mutableListOf<Product>()

    fun loadProducts() {
        _isLoading.value = true
        viewModelScope.launch {
            val list = repository.getAllProducts()
            _products.postValue(list)
            _isLoading.postValue(false)
        }
    }

    fun addToCart(product: Product) {
        val existing = cartItems.find { it.id == product.id }
        if (existing != null) {
            existing.quantity += product.quantity
        } else {
            cartItems.add(product.copy())
        }
        _cartCount.value = cartItems.sumOf { it.quantity }
    }
}
