package com.example.proyectologin.utils

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import java.io.OutputStream
import java.util.UUID

class BluetoothPrinterManager(private val context: Context) {

    // UUID estándar SPP (Serial Port Profile) para impresoras térmicas
    private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    private val bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()
    private var socket: BluetoothSocket? = null
    private var outputStream: OutputStream? = null

    val isBluetoothAvailable: Boolean get() = bluetoothAdapter != null
    val isBluetoothEnabled: Boolean   get() = bluetoothAdapter?.isEnabled == true

    /**
     * Obtiene impresoras emparejadas al dispositivo
     */
    fun getPairedPrinters(): List<BluetoothDevice> {
        if (!hasPermission()) return emptyList()
        if (!isBluetoothEnabled) return emptyList()
        
        return bluetoothAdapter
            ?.bondedDevices
            ?.toList() ?: emptyList()
    }

    /**
     * Conectar a la impresora
     * @return true si conectó correctamente
     */
    fun connect(device: BluetoothDevice): Boolean {
        if (!isBluetoothEnabled) return false
        
        return try {
            disconnect()
            if (!hasPermission()) return false
            
            socket = device.createRfcommSocketToServiceRecord(SPP_UUID)
            bluetoothAdapter?.cancelDiscovery()
            socket?.connect()
            outputStream = socket?.outputStream
            true
        } catch (e: Exception) {
            e.printStackTrace()
            disconnect()
            false
        }
    }

    /**
     * Enviar bytes a la impresora
     * @return true si imprimió correctamente
     */
    fun print(data: ByteArray): Boolean {
        if (!isConnected) return false
        
        return try {
            outputStream?.write(data)
            outputStream?.flush()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun disconnect() {
        try {
            outputStream?.close()
            socket?.close()
        } catch (e: Exception) {
            // Silently close
        } finally {
            outputStream = null
            socket = null
        }
    }

    val isConnected: Boolean 
        get() = socket != null && socket!!.isConnected

    private fun hasPermission(): Boolean {
        return if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            ActivityCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) ==
                    PackageManager.PERMISSION_GRANTED
        } else {
            ActivityCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH) ==
                    PackageManager.PERMISSION_GRANTED
        }
    }
}
