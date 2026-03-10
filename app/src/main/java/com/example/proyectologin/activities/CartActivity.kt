package com.example.proyectologin.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyectologin.CartAdapter
import com.example.proyectologin.database.DatabaseHelper
import com.example.proyectologin.databinding.ActivityCartBinding
import com.example.proyectologin.model.Product

class CartActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCartBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var cartItems: MutableList<Product>
    private lateinit var adapter: CartAdapter
    private var username: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)
        username = intent.getStringExtra("USERNAME") ?: ""

        // Recibir los items del carrito
        cartItems = intent.getParcelableArrayListExtra<Product>("CART_ITEMS")?.toMutableList()
            ?: mutableListOf()

        setupRecyclerView()
        updateSummary()

        binding.btnBack.setOnClickListener { finish() }

        binding.btnCheckout.setOnClickListener {
            if (cartItems.isEmpty()) {
                Toast.makeText(this, "El carrito está vacío", Toast.LENGTH_SHORT).show()
            } else {
                showConfirmDialog()
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = CartAdapter(cartItems) {
            updateSummary() // Actualiza totales cuando se elimina un item
        }
        binding.rvCartItems.layoutManager = LinearLayoutManager(this)
        binding.rvCartItems.adapter = adapter
    }

    private fun updateSummary() {
        val totalItems = cartItems.sumOf { it.quantity }
        val total = cartItems.sumOf { it.price * it.quantity }
        binding.tvTotalItems.text = "$totalItems items"
        binding.tvTotal.text = "S/ %.2f".format(total)

        // Deshabilitar botón si carrito vacío
        binding.btnCheckout.isEnabled = cartItems.isNotEmpty()
        binding.btnCheckout.backgroundTintList = android.content.res.ColorStateList.valueOf(
            if (cartItems.isNotEmpty()) android.graphics.Color.parseColor("#43A047")
            else android.graphics.Color.parseColor("#BDBDBD")
        )
    }

    private fun showConfirmDialog() {
        val total = cartItems.sumOf { it.price * it.quantity }
        AlertDialog.Builder(this)
            .setTitle("Confirmar compra")
            .setMessage("¿Deseas finalizar la compra por S/ %.2f?".format(total))
            .setPositiveButton("Confirmar") { _, _ -> finalizeSale() }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun finalizeSale() {
        val total = cartItems.sumOf { it.price * it.quantity }

        // Construir detalle de la venta
        val detail = cartItems.joinToString(" | ") {
            "${it.name} x${it.quantity} = S/%.2f".format(it.price * it.quantity)
        }

        // Guardar venta en SQLite
        val saleId = dbHelper.saveSale(username, total, detail)

        if (saleId > 0) {
            // Actualizar stock de cada producto vendido
            cartItems.forEach { dbHelper.updateStock(it.id, it.quantity) }

            // Mostrar comprobante
            showReceiptDialog(saleId, total, detail)
        } else {
            Toast.makeText(this, "Error al procesar la venta", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showReceiptDialog(saleId: Long, total: Double, detail: String) {
        val message = """
            ✅ ¡Compra realizada con éxito!
            
            N° Venta: #$saleId
            Cliente: $username
            
            Detalle:
            ${detail.replace(" | ", "\n")}
            
            Total pagado: S/ %.2f
        """.trimIndent().format(total)

        AlertDialog.Builder(this)
            .setTitle("🧾 Comprobante de Venta")
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton("Finalizar") { _, _ ->
                // Volver a MainActivity limpio
                val intent = android.content.Intent(this,
                    com.example.proyectologin.MainActivity::class.java)
                intent.flags = android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP
                intent.putExtra("USERNAME", username)
                startActivity(intent)
                finish()
            }
            .show()
    }
}
