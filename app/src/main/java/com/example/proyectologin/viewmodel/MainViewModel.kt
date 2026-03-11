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

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SalesRepository(AppDatabase.getDatabase(application))

    // Productos
    private val _products = MutableLiveData<List<Product>>()
    val products: LiveData<List<Product>> = _products

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    // Carrito desde Room (se actualiza automáticamente)
    val cartItems: LiveData<List<CartItem>> = repository.getAllCartItems().asLiveData()
    val cartCount: LiveData<Int?> = repository.getTotalItemCount().asLiveData()
    val cartTotal: LiveData<Double?> = repository.getTotalPrice().asLiveData()

    fun loadProducts() {
        _isLoading.value = true
        viewModelScope.launch {
            val list = repository.getAllProducts()
            _products.postValue(list)
            _isLoading.postValue(false)
        }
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
            repository.clearCart()          // ← Limpia el carrito de Room
            sessionManager.clearSession()   // ← Borra la sesión
            onComplete()                    // ← Notifica a la Activity
        }
    }

}
