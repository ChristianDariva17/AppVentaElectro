package com.example.proyectologin

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyectologin.activities.BaseActivity
import com.example.proyectologin.activities.CartActivity
import com.example.proyectologin.activities.LoginActivity
import com.example.proyectologin.activities.ProfileActivity
import com.example.proyectologin.activities.SalesHistoryActivity
import com.example.proyectologin.databinding.ActivityMainBinding
import com.example.proyectologin.utils.SessionManager
import com.example.proyectologin.viewmodel.MainViewModel

class MainActivity : BaseActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var productAdapter: ProductAdapter
    private val viewModel: MainViewModel by viewModels()
    private var username: String = ""

    private var currentQuery   = ""
    private var currentSortAsc: Boolean? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val session = SessionManager(this)
        username = intent.getStringExtra("USERNAME") ?: session.getUsername()

        setupRecyclerView()
        setupSearch()
        setupFilters()
        observeViewModel()

        // Botón carrito — siempre abre CartActivity, Room muestra si está vacío
        binding.btnCart.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        binding.btnHistory.setOnClickListener {
            val intent = Intent(this, SalesHistoryActivity::class.java)
            intent.putExtra("USERNAME", username)
            startActivity(intent)
        }

        binding.btnLogout.setOnClickListener {
            showLogoutDialog()
        }

        binding.btnProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }


        viewModel.loadProducts()
    }

    private fun setupRecyclerView() {
        binding.rvProducts.layoutManager = LinearLayoutManager(this)
    }

    private fun observeViewModel() {
        // Observa productos de Room
        viewModel.products.observe(this) { products ->
            productAdapter = ProductAdapter(products) { product ->
                viewModel.addToCart(product, product.quantity) // ← Guarda en Room
                // Resetea la cantidad visual a 1 después de agregar
                product.quantity = 1
            }
            binding.rvProducts.adapter = productAdapter
            binding.tvResultCount.text = "${products.size} productos disponibles"
        }

        // Observa el contador del carrito desde Room
        viewModel.cartCount.observe(this) { count ->
            binding.btnCart.text = "🛒 (${count ?: 0})"
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
    }

    private fun setupSearch() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                binding.searchView.clearFocus()
                return true
            }
            override fun onQueryTextChange(newText: String?): Boolean {
                currentQuery = newText?.trim() ?: ""
                applyFilters()
                return true
            }
        })
    }

    private fun setupFilters() {
        // Chips de ordenamiento — mutuamente exclusivos
        binding.chipSortAsc.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.chipSortDesc.isChecked = false
                currentSortAsc = true
            } else if (!binding.chipSortDesc.isChecked) {
                currentSortAsc = null
            }
            applyFilters()
        }

        binding.chipSortDesc.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.chipSortAsc.isChecked = false
                currentSortAsc = false
            } else if (!binding.chipSortAsc.isChecked) {
                currentSortAsc = null
            }
            applyFilters()
        }

        // Botón aplicar filtro de precio
        binding.btnApplyFilter.setOnClickListener {
            applyFilters()
        }

        // Botón limpiar todos los filtros
        binding.btnClearFilter.setOnClickListener {
            currentQuery   = ""
            currentSortAsc = null
            binding.searchView.setQuery("", false)
            binding.etMinPrice.text.clear()
            binding.etMaxPrice.text.clear()
            binding.chipSortAsc.isChecked  = false
            binding.chipSortDesc.isChecked = false
            applyFilters()
        }
    }

    private fun applyFilters() {
        if (!::productAdapter.isInitialized) return

        val minPrice = binding.etMinPrice.text.toString().toDoubleOrNull()
        val maxPrice = binding.etMaxPrice.text.toString().toDoubleOrNull()

        val resultCount = productAdapter.filterAndSort(
            query    = currentQuery,
            minPrice = minPrice,
            maxPrice = maxPrice,
            sortAsc  = currentSortAsc
        )

        binding.tvResultCount.text = when {
            currentQuery.isEmpty() && minPrice == null && maxPrice == null && currentSortAsc == null ->
                "$resultCount productos disponibles"
            resultCount == 0 -> "Sin resultados"
            else -> "$resultCount resultado(s)"
        }

        binding.tvNoResults.visibility =
            if (resultCount == 0) View.VISIBLE else View.GONE
        binding.rvProducts.visibility =
            if (resultCount == 0) View.GONE else View.VISIBLE
    }

    private fun showLogoutDialog() {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Cerrar sesión")
            .setMessage("¿Estás seguro que deseas cerrar sesión?")
            .setPositiveButton("Sí, salir") { _, _ ->
                binding.btnLogout.isEnabled = false
                viewModel.logout(SessionManager(this)) {
                    runOnUiThread {
                        val intent = Intent(this, LoginActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        }
                        startActivity(intent)
                        finish()
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }


}
