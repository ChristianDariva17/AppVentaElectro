package com.example.proyectologin.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.proyectologin.database.AppDatabase
import com.example.proyectologin.repository.SalesRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PaymentViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = SalesRepository(AppDatabase.getDatabase(app))

    val paymentSuccess = MutableLiveData<Long?>()   // ID de la venta guardada
    val errorMessage   = MutableLiveData<String?>()
    val changeAmount   = MutableLiveData<Double>()  // Vuelto calculado en tiempo real

    fun calculateChange(total: Double, amountPaid: String) {
        val paid = amountPaid.toDoubleOrNull() ?: 0.0
        changeAmount.value = if (paid >= total) paid - total else 0.0
    }

    fun processPayment(
        username: String,
        total: Double,
        detail: String,
        paymentMethod: String,
        amountPaid: Double
    ) {
        if (paymentMethod == "Efectivo" && amountPaid < total) {
            errorMessage.value = "El monto ingresado es menor al total"
            return
        }

        val change = if (paymentMethod == "Efectivo") amountPaid - total else 0.0

        viewModelScope.launch {
            try {
                // Obtener los items actuales del carrito para procesar el stock
                val items = repository.getAllCartItems().first()
                
                if (items.isEmpty()) {
                    errorMessage.postValue("El carrito está vacío")
                    return@launch
                }

                val saleId = repository.processCheckout(
                    username      = username,
                    total         = total,
                    detail        = detail,
                    paymentMethod = paymentMethod,
                    amountPaid    = amountPaid,
                    change        = change,
                    items         = items
                )
                
                paymentSuccess.postValue(saleId)
            } catch (e: Exception) {
                errorMessage.postValue("Error al procesar el pago: ${e.message}")
            }
        }
    }
}
