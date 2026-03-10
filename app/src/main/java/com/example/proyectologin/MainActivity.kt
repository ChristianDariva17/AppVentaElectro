package com.example.proyectologin

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyectologin.activities.CartActivity
import com.example.proyectologin.activities.LoginActivity
import com.example.proyectologin.activities.SalesHistoryActivity
import com.example.proyectologin.database.DatabaseHelper
import com.example.proyectologin.databinding.ActivityMainBinding
import com.example.proyectologin.model.Product
import com.example.proyectologin.utils.SessionManager

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var productAdapter: ProductAdapter
    private val cartItems = mutableListOf<Product>()
    private var username: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val session = SessionManager(this)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)
        username = intent.getStringExtra("USERNAME") ?: ""

        loadProducts()
        setupSearch()

        // Botón carrito
        binding.btnCart.setOnClickListener {
            if (cartItems.isEmpty()) {
                android.widget.Toast.makeText(this,
                    "Tu carrito está vacío", android.widget.Toast.LENGTH_SHORT).show()
            } else {
                val intent = Intent(this, CartActivity::class.java)
                intent.putParcelableArrayListExtra("CART_ITEMS", ArrayList(cartItems))
                intent.putExtra("USERNAME", username)
                startActivity(intent)
            }
        }

        // Botón historial
        binding.btnHistory.setOnClickListener {
            val intent = Intent(this, SalesHistoryActivity::class.java)
            intent.putExtra("USERNAME", username)
            startActivity(intent)
        }

        binding.btnLogout.setOnClickListener {
            session.clearSession()                          // Borra la sesión
            startActivity(Intent(this, LoginActivity::class.java))
            finishAffinity()                                // Cierra TODAS las Activities
        }
    }

    private fun loadProducts() {
        val products = dbHelper.getAllProducts()
        productAdapter = ProductAdapter(products) { product ->
            addToCart(product)
        }
        binding.rvProducts.layoutManager = LinearLayoutManager(this)
        binding.rvProducts.adapter = productAdapter

        // Mostrar total de productos al inicio
        binding.tvResultCount.text = "${products.size} productos disponibles"
    }

    private fun setupSearch() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {

            // Se ejecuta al presionar buscar en el teclado
            override fun onQueryTextSubmit(query: String?): Boolean {
                binding.searchView.clearFocus()
                return true
            }

            // Se ejecuta en cada letra que escribe el usuario
            override fun onQueryTextChange(newText: String?): Boolean {
                val query = newText?.trim() ?: ""
                val resultCount = productAdapter.filter(query)

                // Actualizar contador de resultados
                binding.tvResultCount.text = when {
                    query.isEmpty() -> "${resultCount} productos disponibles"
                    resultCount == 0 -> "Sin resultados para \"$query\""
                    else -> "$resultCount resultado(s) para \"$query\""
                }

                // Mostrar/ocultar mensaje de vacío
                binding.tvNoResults.visibility =
                    if (resultCount == 0 && query.isNotEmpty()) View.VISIBLE
                    else View.GONE

                binding.rvProducts.visibility =
                    if (resultCount == 0 && query.isNotEmpty()) View.GONE
                    else View.VISIBLE

                return true
            }
        })
    }

    private fun addToCart(product: Product) {
        val existing = cartItems.find { it.id == product.id }
        if (existing != null) {
            existing.quantity += product.quantity
        } else {
            cartItems.add(product.copy())
        }
        val totalItems = cartItems.sumOf { it.quantity }
        binding.btnCart.text = "🛒 ($totalItems)"
    }
}
