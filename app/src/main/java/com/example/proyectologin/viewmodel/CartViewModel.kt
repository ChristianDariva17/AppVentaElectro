package com.example.proyectologin.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.proyectologin.database.AppDatabase
import com.example.proyectologin.model.CartItem
import com.example.proyectologin.repository.SalesRepository
import kotlinx.coroutines.launch

class CartViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SalesRepository(AppDatabase.getDatabase(application))

    // ← .asLiveData() convierte Flow a LiveData
    val cartItems: LiveData<List<CartItem>> = repository.getAllCartItems().asLiveData()
    val cartCount: LiveData<Int?>            = repository.getTotalItemCount().asLiveData()
    val cartTotal: LiveData<Double?>         = repository.getTotalPrice().asLiveData()

    private val _checkoutResult = MutableLiveData<Boolean>()
    val checkoutResult: LiveData<Boolean> = _checkoutResult

    fun removeFromCart(cartItem: CartItem) = viewModelScope.launch {
        repository.removeFromCart(cartItem)
    }

    fun clearCart() = viewModelScope.launch {
        repository.clearCart()
    }

    fun checkout(username: String) = viewModelScope.launch {
        val items  = cartItems.value ?: return@launch
        val total  = cartTotal.value ?: 0.0
        val detail = items.joinToString(", ") { "${it.productName} x${it.quantity}" }

        val rowId = repository.saveSale(username, total, detail)
        if (rowId > 0) {
            repository.clearCart()
            _checkoutResult.postValue(true)
        } else {
            _checkoutResult.postValue(false)
        }
    }
}
