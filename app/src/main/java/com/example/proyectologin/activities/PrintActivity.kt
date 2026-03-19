package com.example.proyectologin.activities

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyectologin.PrinterAdapter
import com.example.proyectologin.databinding.ActivityPrintBinding
import com.example.proyectologin.model.Sale
import com.example.proyectologin.viewmodel.PrintViewModel

class PrintActivity : BaseActivity() {

    private lateinit var binding: ActivityPrintBinding
    private val viewModel: PrintViewModel by viewModels()

    private var selectedDevice: BluetoothDevice? = null
    private var sale: Sale? = null

    // ── Launcher: solicitar permisos ──────────────────────────────
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            loadPrinters()
        } else {
            Toast.makeText(
                this,
                "Debes otorgar permisos Bluetooth para ver las impresoras",
                Toast.LENGTH_LONG
            ).show()
            // Mostrar botón para reintentar
            binding.tvNoPrinters.text    = "⚠️ Permisos denegados. Toca aquí para reintentar."
            binding.tvNoPrinters.visibility = View.VISIBLE
            binding.rvPrinters.visibility   = View.GONE
            binding.tvNoPrinters.setOnClickListener { checkPermissionsAndLoad() }
        }
    }

    // ── Launcher: habilitar Bluetooth ─────────────────────────────
    private val enableBtLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        val adapter = BluetoothAdapter.getDefaultAdapter()
        if (adapter?.isEnabled == true) {
            checkPermissionsAndLoad()
        } else {
            Toast.makeText(this, "Activa el Bluetooth para continuar", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPrintBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ── Recibir datos de la venta ─────────────────────────────
        sale = Sale(
            id            = intent.getIntExtra("SALE_ID", 0),
            username      = intent.getStringExtra("SALE_USERNAME") ?: "",
            total         = intent.getDoubleExtra("SALE_TOTAL", 0.0),
            date          = intent.getStringExtra("SALE_DATE") ?: "",
            detail        = intent.getStringExtra("SALE_DETAIL") ?: "",
            paymentMethod = intent.getStringExtra("SALE_PAYMENT_METHOD") ?: "Efectivo",
            amountPaid    = intent.getDoubleExtra("SALE_AMOUNT_PAID", 0.0),
            change        = intent.getDoubleExtra("SALE_CHANGE", 0.0)
        )

        binding.rvPrinters.layoutManager = LinearLayoutManager(this)

        // ── Observers ─────────────────────────────────────────────
        viewModel.pairedDevices.observe(this) { devices ->
            if (devices.isEmpty()) {
                binding.tvNoPrinters.text = "No hay impresoras emparejadas.\n" +
                        "Ve a Ajustes › Bluetooth y empareja tu impresora primero."
                binding.tvNoPrinters.visibility = View.VISIBLE
                binding.rvPrinters.visibility   = View.GONE
            } else {
                binding.tvNoPrinters.visibility = View.GONE
                binding.rvPrinters.visibility   = View.VISIBLE
                binding.rvPrinters.adapter = PrinterAdapter(devices) { device ->
                    selectedDevice = device
                    binding.btnPrint.isEnabled = true
                    binding.tvStatus.text = "⚪ Seleccionada: ${device.name ?: device.address}"
                }
            }
        }

        viewModel.connectionState.observe(this) { state ->
            when (state) {
                "connecting"   -> {
                    binding.tvStatus.text          = "🔄 Conectando..."
                    binding.progressBar.visibility = View.VISIBLE
                    binding.btnPrint.isEnabled     = false
                }
                "connected"    -> binding.tvStatus.text = "🟢 Conectado — imprimiendo..."
                "error"        -> {
                    binding.tvStatus.text          = "🔴 Error de conexión. Verifica que la impresora esté encendida."
                    binding.progressBar.visibility = View.GONE
                    binding.btnPrint.isEnabled     = true
                }
                "disconnected" -> {
                    binding.progressBar.visibility = View.GONE
                }
            }
        }

        viewModel.printResult.observe(this) { success ->
            if (success) {
                binding.tvStatus.text = "✅ Impresión completada"
                Toast.makeText(this, "Boleta impresa correctamente", Toast.LENGTH_SHORT).show()
            } else {
                binding.tvStatus.text = "❌ Error al imprimir"
                Toast.makeText(this, "Error al enviar datos a la impresora", Toast.LENGTH_SHORT).show()
                binding.btnPrint.isEnabled = true
            }
        }

        // ── Botones ───────────────────────────────────────────────
        binding.btnPrint.setOnClickListener {
            val device      = selectedDevice ?: return@setOnClickListener
            val currentSale = sale ?: return@setOnClickListener
            val paperSize   = if (binding.rb80mm.isChecked) 80 else 58
            viewModel.connectAndPrint(device, currentSale, paperSize)
        }

        binding.btnBack.setOnClickListener { finish() }

        // ── Iniciar flujo ─────────────────────────────────────────
        checkPermissionsAndLoad()
    }

    // ── Verificar permisos y cargar impresoras ────────────────────
    private fun checkPermissionsAndLoad() {
        val adapter = BluetoothAdapter.getDefaultAdapter()

        // 1. Verificar si el dispositivo tiene Bluetooth
        if (adapter == null) {
            Toast.makeText(this, "Este dispositivo no tiene Bluetooth", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        // 2. Verificar si Bluetooth está activado
        if (!adapter.isEnabled) {
            val enableIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            enableBtLauncher.launch(enableIntent)
            return
        }

        // 3. Verificar permisos en Android 12+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val permisos = arrayOf(
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_SCAN
            )
            val faltanPermisos = permisos.filter {
                ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
            }
            if (faltanPermisos.isNotEmpty()) {
                permissionLauncher.launch(faltanPermisos.toTypedArray())
                return
            }
        } else {
            // Android 11 e inferior necesita ACCESS_FINE_LOCATION
            if (ContextCompat.checkSelfPermission(
                    this, Manifest.permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION))
                return
            }
        }

        // 4. Todo OK — cargar impresoras
        loadPrinters()
    }

    private fun loadPrinters() {
        viewModel.loadPairedDevices()
    }
}
