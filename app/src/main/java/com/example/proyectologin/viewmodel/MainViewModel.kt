package com.example.proyectologin.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.proyectologin.database.AppDatabase
import com.example.proyectologin.model.CartItem
import com.example.proyectologin.model.Product
import com.example.proyectologin.repository.SalesRepository
import com.example.proyectologin.utils.SessionManager
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.map


import androidx.lifecycle.MediatorLiveData
import com.example.proyectologin.database.AppDatabase
import com.example.proyectologin.model.CartItem
import com.example.proyectologin.model.Product
import com.example.proyectologin.repository.SalesRepository
import com.example.proyectologin.utils.SessionManager
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.map


class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SalesRepository(AppDatabase.getDatabase(application))

    // ✅ Productos directo desde Room — se actualiza automáticamente
    private val rawProducts: LiveData<List<Product>> = repository.getActiveProducts()

    private val _filteredProducts = MediatorLiveData<List<Product>>()
    val products: LiveData<List<Product>> = _filteredProducts

    // Criterios de filtrado (se pueden exponer para que la UI los consulte)
    private var currentQuery = ""
    private var currentMinPrice: Double? = null
    private var currentMaxPrice: Double? = null
    private var currentSortAsc: Boolean? = null

    init {
        // Combinar datos de Room con filtros locales
        _filteredProducts.addSource(rawProducts) { applyFilters() }
    }

    private fun applyFilters() {
        val allProducts = rawProducts.value ?: return
        var result = allProducts.toMutableList()

        if (currentQuery.isNotEmpty()) {
            result = result.filter { it.name.contains(currentQuery, ignoreCase = true) }.toMutableList()
        }
        if (currentMinPrice != null) {
            result = result.filter { it.price >= currentMinPrice!! }.toMutableList()
        }
        if (currentMaxPrice != null) {
            result = result.filter { it.price <= currentMaxPrice!! }.toMutableList()
        }

        result = when (currentSortAsc) {
            true  -> result.sortedBy { it.price }.toMutableList()
            false -> result.sortedByDescending { it.price }.toMutableList()
            null  -> result
        }

        _filteredProducts.value = result
    }

    fun updateFilters(query: String, minPrice: Double?, maxPrice: Double?, sortAsc: Boolean?) {
        currentQuery = query
        currentMinPrice = minPrice
        currentMaxPrice = maxPrice
        currentSortAsc = sortAsc
        applyFilters()
    }

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _cartOperationResult = MutableLiveData<Pair<Boolean, String>?>()
    val cartOperationResult: LiveData<Pair<Boolean, String>?> = _cartOperationResult

    // Carrito desde Room
    val cartItems: LiveData<List<CartItem>> = repository.getAllCartItems().asLiveData()
    val cartCount: LiveData<Int>    = repository.getTotalItemCount()
        .map { it ?: 0 }.asLiveData()
    val cartTotal: LiveData<Double> = repository.getTotalPrice()
        .map { it ?: 0.0 }.asLiveData()


    // ✅ loadProducts ya no necesita hacer nada — Room notifica automático
    // Se mantiene por compatibilidad con MainActivity que lo llama
    fun loadProducts() {
        _isLoading.value = false
    }

    fun addToCart(product: Product, quantity: Int = 1) {
        viewModelScope.launch {
            val success = repository.addToCart(product, quantity)
            if (success) {
                _cartOperationResult.postValue(true to "Producto añadido")
            } else {
                _cartOperationResult.postValue(false to "Stock insuficiente")
            }
        }
    }

    fun resetCartResult() {
        _cartOperationResult.value = null
    }

    fun removeFromCart(cartItem: CartItem) {
        viewModelScope.launch {
            repository.removeFromCart(cartItem)
        }
    }

    fun updateQuantity(cartItem: CartItem, newQuantity: Int) {
        viewModelScope.launch {
            repository.updateCartItemQuantity(cartItem, newQuantity)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
        }
    }

    fun logout(sessionManager: SessionManager, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.clearCart()
            sessionManager.clearSession()
            onComplete()
        }
    }
}
