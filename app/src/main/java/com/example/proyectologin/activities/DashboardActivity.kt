package com.example.proyectologin.activities

import android.graphics.Color
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.proyectologin.databinding.ActivityDashboardBinding
import com.example.proyectologin.model.SaleSummary
import com.example.proyectologin.viewmodel.DashboardViewModel
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private val viewModel: DashboardViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val username = intent.getStringExtra("USERNAME") ?: ""

        binding.btnBack.setOnClickListener { finish() }

        observeViewModel()
        viewModel.loadDashboard(username)
    }

    private fun observeViewModel() {
        viewModel.totalRevenue.observe(this) { revenue ->
            binding.tvTotalRevenue.text = "S/ %.2f".format(revenue)
        }

        viewModel.totalSales.observe(this) { count ->
            binding.tvTotalSales.text = count.toString()
        }

        viewModel.salesSummary.observe(this) { summary ->
            if (summary.isNotEmpty()) {
                setupBarChart(summary)
                setupLineChart(summary)
            }
        }
    }

    // ── GRÁFICA DE BARRAS ─────────────────────────────────────────
    private fun setupBarChart(data: List<SaleSummary>) {
        val entries = data.mapIndexed { index, sale ->
            BarEntry(index.toFloat(), sale.saleCount.toFloat())
        }
        val labels = data.map { it.date.take(5) } // DD/MM

        val dataSet = BarDataSet(entries, "Nº de ventas").apply {
            color = Color.parseColor("#6C3FC8")
            valueTextColor = Color.BLACK
            valueTextSize = 10f
        }

        binding.barChart.apply {
            this.data = BarData(dataSet)
            xAxis.apply {
                valueFormatter = IndexAxisValueFormatter(labels)
                position = XAxis.XAxisPosition.BOTTOM
                granularity = 1f
                setDrawGridLines(false)
            }
            axisRight.isEnabled = false
            description.isEnabled = false
            legend.isEnabled = true
            animateY(800)
            invalidate()
        }
    }

    // ── GRÁFICA DE LÍNEA ──────────────────────────────────────────
    private fun setupLineChart(data: List<SaleSummary>) {
        val entries = data.mapIndexed { index, sale ->
            Entry(index.toFloat(), sale.totalAmount.toFloat())
        }
        val labels = data.map { it.date.take(5) }

        val dataSet = LineDataSet(entries, "Ingresos S/").apply {
            color = Color.parseColor("#1E88E5")
            setCircleColor(Color.parseColor("#1E88E5"))
            lineWidth = 2f
            circleRadius = 4f
            valueTextSize = 9f
            mode = LineDataSet.Mode.CUBIC_BEZIER
            setDrawFilled(true)
            fillColor = Color.parseColor("#BB DEFB")
        }

        binding.lineChart.apply {
            this.data = LineData(dataSet)
            xAxis.apply {
                valueFormatter = IndexAxisValueFormatter(labels)
                position = XAxis.XAxisPosition.BOTTOM
                granularity = 1f
                setDrawGridLines(false)
            }
            axisRight.isEnabled = false
            description.isEnabled = false
            animateY(800)
            invalidate()
        }
    }
}
