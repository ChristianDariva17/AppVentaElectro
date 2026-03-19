package com.example.proyectologin

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.addCallback
import androidx.activity.viewModels
import androidx.appcompat.widget.SearchView
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyectologin.activities.BaseActivity
import com.example.proyectologin.activities.CartActivity
import com.example.proyectologin.activities.LoginActivity
import com.example.proyectologin.activities.ProfileActivity
import com.example.proyectologin.activities.SalesHistoryActivity
import com.example.proyectologin.databinding.ActivityMainBinding
import com.example.proyectologin.utils.SessionManager
import com.example.proyectologin.viewmodel.MainViewModel
import androidx.activity.OnBackPressedCallback
import com.example.proyectologin.activities.AdminActivity
import com.example.proyectologin.activities.DashboardActivity


class MainActivity : BaseActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var productAdapter: ProductAdapter
    private lateinit var drawerLayout: DrawerLayout
    private val viewModel: MainViewModel by viewModels()
    private var username: String = ""
    private var currentQuery = ""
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
        setupDrawer(session)
        setupBottomNav()
        observeViewModel()

        // Manejo del botón atrás con el nuevo sistema
        onBackPressedDispatcher.addCallback(this) {
            if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                drawerLayout.closeDrawer(GravityCompat.START)
            } else {
                isEnabled = false
                onBackPressedDispatcher.onBackPressed()
            }
        }


        viewModel.loadProducts()
    }

    // ── DRAWER ────────────────────────────────────────────────────
    private fun setupDrawer(session: SessionManager) {
        drawerLayout = binding.drawerLayout

        // Botón hamburguesa
        binding.btnMenu.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }

        // Header: nombre y usuario
        val headerView = binding.navigationView.getHeaderView(0)
        headerView.findViewById<TextView>(R.id.navHeaderName).text =
            session.getFullName().ifEmpty { "Usuario" }
        headerView.findViewById<TextView>(R.id.navHeaderUsername).text =
            "@${session.getUsername()}"

        // Opciones del menú lateral
        binding.navigationView.setNavigationItemSelectedListener { item ->
            drawerLayout.closeDrawers()
            when (item.itemId) {
                R.id.navHistory -> {
                    val intent = Intent(this, SalesHistoryActivity::class.java)
                    intent.putExtra("USERNAME", username)
                    startActivity(intent)
                }
                R.id.navProfile -> startActivity(Intent(this, ProfileActivity::class.java))
                R.id.navAdmin -> startActivity(Intent(this, AdminActivity::class.java))
                R.id.navDashboard -> {
                    val intent = Intent(this, DashboardActivity::class.java)
                    intent.putExtra("USERNAME", username)
                    startActivity(intent)
                }
                R.id.navLogout  -> showLogoutDialog()
            }
            true
        }
    }



    // ── BARRA INFERIOR ────────────────────────────────────────────
    private fun setupBottomNav() {
        binding.btnCart.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.bottomHome    -> { /* ya estás aquí */ }
                R.id.bottomCart    -> startActivity(Intent(this, CartActivity::class.java))
                R.id.bottomSearch  -> binding.searchView.requestFocus()
                R.id.bottomProfile -> startActivity(Intent(this, ProfileActivity::class.java))
            }
            true
        }
    }



    // ── RECYCLER ──────────────────────────────────────────────────
    private fun setupRecyclerView() {
        binding.rvProducts.layoutManager = LinearLayoutManager(this)
    }

    // ── OBSERVADORES ─────────────────────────────────────────────
    private fun observeViewModel() {
        viewModel.products.observe(this) { products ->
            productAdapter = ProductAdapter(products) { product ->
                viewModel.addToCart(product, product.quantity)
                product.quantity = 1
            }
            binding.rvProducts.adapter = productAdapter
            binding.tvResultCount.text = "${products.size} productos disponibles"
        }

        viewModel.cartCount.observe(this) { count ->
            binding.btnCart.text = "🛒 (${count ?: 0})"
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
    }

    // ── BÚSQUEDA ──────────────────────────────────────────────────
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

    // ── FILTROS ───────────────────────────────────────────────────
    private fun setupFilters() {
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

        binding.btnApplyFilter.setOnClickListener { applyFilters() }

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
        binding.tvNoResults.visibility = if (resultCount == 0) View.VISIBLE else View.GONE
        binding.rvProducts.visibility  = if (resultCount == 0) View.GONE else View.VISIBLE
    }

    // ── LOGOUT ────────────────────────────────────────────────────
    private fun showLogoutDialog() {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Cerrar sesión")
            .setMessage("¿Estás seguro que deseas cerrar sesión?")
            .setPositiveButton("Sí, salir") { _, _ ->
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
