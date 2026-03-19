package com.example.proyectologin.viewmodel

import android.app.Application
import android.bluetooth.BluetoothDevice
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.proyectologin.model.Sale
import com.example.proyectologin.utils.BluetoothPrinterManager
import com.example.proyectologin.utils.ReceiptBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PrintViewModel(app: Application) : AndroidViewModel(app) {

    private val printerManager = BluetoothPrinterManager(app)

    val pairedDevices   = MutableLiveData<List<BluetoothDevice>>()
    val connectionState = MutableLiveData<String>()   // "connecting" | "connected" | "error" | "disconnected"
    val printResult     = MutableLiveData<Boolean>()
    val isLoading       = MutableLiveData<Boolean>()

    val isBluetoothAvailable get() = printerManager.isBluetoothAvailable
    fun isBluetoothEnabled()  = printerManager.isBluetoothEnabled


    fun loadPairedDevices() {
        pairedDevices.value = printerManager.getPairedPrinters()
    }

    fun connectAndPrint(device: BluetoothDevice, sale: Sale, paperSize: Int) {
        isLoading.value = true
        connectionState.value = "connecting"

        viewModelScope.launch(Dispatchers.IO) {
            val connected = printerManager.connect(device)
            if (!connected) {
                connectionState.postValue("error")
                isLoading.postValue(false)
                return@launch
            }

            connectionState.postValue("connected")

            val receiptBytes = ReceiptBuilder.build(sale = sale, paperSize = paperSize)
            val printed = printerManager.print(receiptBytes)

            printerManager.disconnect()
            connectionState.postValue("disconnected")
            printResult.postValue(printed)
            isLoading.postValue(false)
        }
    }
}
