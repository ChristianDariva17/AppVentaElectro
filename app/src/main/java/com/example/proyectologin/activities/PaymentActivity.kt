package com.example.proyectologin.activities

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import com.example.proyectologin.MainActivity
import com.example.proyectologin.databinding.ActivityPaymentBinding
import com.example.proyectologin.utils.SessionManager
import com.example.proyectologin.viewmodel.PaymentViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PaymentActivity : BaseActivity() {

    private lateinit var binding: ActivityPaymentBinding
    private val viewModel: PaymentViewModel by viewModels()

    private var selectedMethod: String = ""
    private var totalAmount: Double    = 0.0
    private var cartDetail: String     = ""
    private var lastSaleId: Long       = 0L   // ← ID de la venta confirmada

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPaymentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        totalAmount = intent.getDoubleExtra("TOTAL", 0.0)
        cartDetail  = intent.getStringExtra("DETAIL") ?: ""
        val username = SessionManager(this).getUsername()

        binding.tvTotalAmount.text    = "S/ %.2f".format(totalAmount)
        binding.tvYapeAmount.text     = "Monto: S/ %.2f".format(totalAmount)
        binding.tvTransferAmount.text = "Monto: S/ %.2f".format(totalAmount)

        // ── Selección de método ───────────────────────────────────
        binding.btnCash.setOnClickListener     { selectMethod("Efectivo") }
        binding.btnYape.setOnClickListener     { selectMethod("Yape/Plin") }
        binding.btnTransfer.setOnClickListener { selectMethod("Transferencia") }

        // ── Cálculo de vuelto en tiempo real ──────────────────────
        binding.etAmountPaid.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                viewModel.calculateChange(totalAmount, s.toString())
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        viewModel.changeAmount.observe(this) { change ->
            binding.tvChange.text = "S/ %.2f".format(change)
            binding.btnConfirmPayment.isEnabled = change >= 0
        }

        // ── Resultado del pago ────────────────────────────────────
        viewModel.paymentSuccess.observe(this) { saleId ->
            if (saleId != null) {
                lastSaleId = saleId
                showSuccessDialog(saleId)
            }
        }

        viewModel.errorMessage.observe(this) { msg ->
            if (!msg.isNullOrEmpty()) Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

        // ── Confirmar pago ────────────────────────────────────────
        binding.btnConfirmPayment.setOnClickListener {
            val amountPaid = when (selectedMethod) {
                "Efectivo" -> binding.etAmountPaid.text.toString().toDoubleOrNull() ?: 0.0
                else       -> totalAmount
            }
            viewModel.processPayment(username, totalAmount, cartDetail, selectedMethod, amountPaid)
        }

        binding.btnBack.setOnClickListener { finish() }
    }

    private fun selectMethod(method: String) {
        selectedMethod = method

        val alpha = 0.3f
        binding.btnCash.alpha     = if (method == "Efectivo")      1f else alpha
        binding.btnYape.alpha     = if (method == "Yape/Plin")     1f else alpha
        binding.btnTransfer.alpha = if (method == "Transferencia") 1f else alpha

        binding.cardCashPanel.visibility     = if (method == "Efectivo")      View.VISIBLE else View.GONE
        binding.cardYapePanel.visibility     = if (method == "Yape/Plin")     View.VISIBLE else View.GONE
        binding.cardTransferPanel.visibility = if (method == "Transferencia") View.VISIBLE else View.GONE

        binding.btnConfirmPayment.isEnabled = method != "Efectivo"

        if (method == "Efectivo") binding.etAmountPaid.requestFocus()
    }

    private fun showSuccessDialog(saleId: Long) {
        val amountPaid = when (selectedMethod) {
            "Efectivo" -> binding.etAmountPaid.text.toString().toDoubleOrNull() ?: 0.0
            else       -> totalAmount
        }
        val change = if (selectedMethod == "Efectivo") amountPaid - totalAmount else 0.0
        val date   = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        val username = SessionManager(this).getUsername()

        AlertDialog.Builder(this)
            .setTitle("✅ Pago Confirmado")
            .setMessage(buildString {
                append("Método: $selectedMethod\n")
                append("Total: S/ %.2f\n".format(totalAmount))
                if (selectedMethod == "Efectivo") {
                    append("Entregado: S/ %.2f\n".format(amountPaid))
                    append("Vuelto: S/ %.2f".format(change))
                }
            })
            .setCancelable(false)
            .setPositiveButton("🖨️ Imprimir boleta") { _, _ ->
                val intent = Intent(this, PrintActivity::class.java).apply {
                    putExtra("SALE_ID",             saleId.toInt())
                    putExtra("SALE_USERNAME",        username)
                    putExtra("SALE_TOTAL",           totalAmount)
                    putExtra("SALE_DATE",            date)
                    putExtra("SALE_DETAIL",          cartDetail)
                    putExtra("SALE_PAYMENT_METHOD",  selectedMethod)
                    putExtra("SALE_AMOUNT_PAID",     amountPaid)
                    putExtra("SALE_CHANGE",          change)
                }
                startActivity(intent)
                goToMain()
            }
            .setNegativeButton("Omitir") { _, _ -> goToMain() }
            .show()
    }

    private fun goToMain() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        startActivity(intent)
        finish()
    }
}
