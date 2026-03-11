package com.example.proyectologin.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyectologin.SaleAdapter
import com.example.proyectologin.databinding.ActivitySalesHistoryBinding
import com.example.proyectologin.utils.SessionManager
import com.example.proyectologin.viewmodel.SalesHistoryViewModel

class SalesHistoryActivity : BaseActivity() {

    private lateinit var binding: ActivitySalesHistoryBinding
    private val viewModel: SalesHistoryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySalesHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val username = intent.getStringExtra("USERNAME")
            ?: SessionManager(this).getUsername()

        binding.rvSalesHistory.layoutManager = LinearLayoutManager(this)

        viewModel.sales.observe(this) { sales ->
            if (sales.isEmpty()) {
                binding.tvEmptyHistory.visibility = View.VISIBLE
                binding.rvSalesHistory.visibility = View.GONE
            } else {
                binding.tvEmptyHistory.visibility = View.GONE
                binding.rvSalesHistory.visibility = View.VISIBLE

                binding.tvTotalSalesCount.text = sales.size.toString()
                binding.tvTotalSpent.text = "S/ %.2f".format(sales.sumOf { it.total })

                // ← SaleAdapter con el click listener dentro del observer
                binding.rvSalesHistory.adapter = SaleAdapter(sales) { sale ->
                    val intent = Intent(this, SaleDetailActivity::class.java).apply {
                        putExtra("SALE_ID",     sale.id)
                        putExtra("SALE_DATE",   sale.date)
                        putExtra("SALE_TOTAL",  sale.total)
                        putExtra("SALE_DETAIL", sale.detail)
                    }
                    startActivity(intent)
                }
            }
        }

        viewModel.loadSales(username)

        binding.btnBackFromHistory.setOnClickListener { finish() }
    }
}
