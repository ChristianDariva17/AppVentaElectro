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


class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SalesRepository(AppDatabase.getDatabase(application))

    // ✅ Productos directo desde Room — se actualiza automáticamente
    val products: LiveData<List<Product>> = repository.getActiveProducts()

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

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
            repository.addToCart(product, quantity)
        }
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
