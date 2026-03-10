package com.example.proyectologin.activities

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyectologin.SaleAdapter
import com.example.proyectologin.database.DatabaseHelper
import com.example.proyectologin.databinding.ActivitySalesHistoryBinding

class SalesHistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySalesHistoryBinding
    private lateinit var dbHelper: DatabaseHelper
    private var username: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySalesHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)
        username = intent.getStringExtra("USERNAME") ?: ""

        loadHistory()

        binding.btnBackFromHistory.setOnClickListener { finish() }
    }

    private fun loadHistory() {
        val sales = dbHelper.getSalesByUser(username)

        if (sales.isEmpty()) {
            binding.tvEmptyHistory.visibility = View.VISIBLE
            binding.rvSalesHistory.visibility = View.GONE
        } else {
            binding.tvEmptyHistory.visibility = View.GONE
            binding.rvSalesHistory.visibility = View.VISIBLE

            // Calcular estadísticas
            binding.tvTotalSalesCount.text = sales.size.toString()
            val totalSpent = sales.sumOf { it.total }
            binding.tvTotalSpent.text = "S/ %.2f".format(totalSpent)

            // Cargar lista
            val adapter = SaleAdapter(sales)
            binding.rvSalesHistory.layoutManager = LinearLayoutManager(this)
            binding.rvSalesHistory.adapter = adapter
        }
    }
}
