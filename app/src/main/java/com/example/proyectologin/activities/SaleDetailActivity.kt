package com.example.proyectologin.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyectologin.SaleDetailAdapter
import com.example.proyectologin.databinding.ActivitySaleDetailBinding

class SaleDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySaleDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySaleDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val saleId     = intent.getIntExtra("SALE_ID", 0)
        val saleDate   = intent.getStringExtra("SALE_DATE") ?: ""
        val saleTotal  = intent.getDoubleExtra("SALE_TOTAL", 0.0)
        val saleDetail = intent.getStringExtra("SALE_DETAIL") ?: ""

        binding.tvDetailSaleId.text    = "Venta #$saleId"
        binding.tvDetailSaleDate.text  = "📅 $saleDate"
        binding.tvDetailSaleTotal.text = "Total: S/ %.2f".format(saleTotal)

        // Parsear "Laptop x2, Mouse x1" → lista de items
        val items = saleDetail.split(", ").map { it.trim() }.filter { it.isNotEmpty() }
        binding.rvDetailItems.layoutManager = LinearLayoutManager(this)
        binding.rvDetailItems.adapter = SaleDetailAdapter(items)

        binding.btnBackFromDetail.setOnClickListener { finish() }
    }
}
