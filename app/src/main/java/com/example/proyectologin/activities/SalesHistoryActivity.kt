package com.example.proyectologin.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyectologin.SaleAdapter
import com.example.proyectologin.databinding.ActivitySalesHistoryBinding
import com.example.proyectologin.utils.SessionManager
import com.example.proyectologin.viewmodel.ExportViewModel
import com.example.proyectologin.viewmodel.SalesHistoryViewModel

class SalesHistoryActivity : BaseActivity() {

    private lateinit var binding: ActivitySalesHistoryBinding
    private val viewModel: SalesHistoryViewModel by viewModels()
    private val exportViewModel: ExportViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySalesHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ✅ Una sola declaración de username
        val username = intent.getStringExtra("USERNAME")
            ?: SessionManager(this).getUsername()

        binding.rvSalesHistory.layoutManager = LinearLayoutManager(this)

        // ── Observar ventas ───────────────────────────────────────
        viewModel.sales.observe(this) { sales ->
            if (sales.isEmpty()) {
                binding.tvEmptyHistory.visibility = View.VISIBLE
                binding.rvSalesHistory.visibility = View.GONE
            } else {
                binding.tvEmptyHistory.visibility = View.GONE
                binding.rvSalesHistory.visibility = View.VISIBLE

                binding.tvTotalSalesCount.text = sales.size.toString()
                binding.tvTotalSpent.text = "S/ %.2f".format(sales.sumOf { it.total })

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

        // ── Observar exportación ──────────────────────────────────
        exportViewModel.isLoading.observe(this) { loading ->
            binding.btnExportPdf.isEnabled = !loading
            binding.btnExportPdf.text = if (loading) "Generando…" else "📄 Exportar PDF"
        }

        exportViewModel.exportedFile.observe(this) { file ->
            if (file != null) {
                val uri = androidx.core.content.FileProvider.getUriForFile(
                    this,
                    "${packageName}.provider",
                    file
                )
                AlertDialog.Builder(this)
                    .setTitle("✅ PDF generado")
                    .setMessage("El archivo fue guardado en Documentos.")
                    .setPositiveButton("📤 Compartir") { _, _ ->
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "application/pdf"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        startActivity(Intent.createChooser(shareIntent, "Compartir PDF"))
                    }
                    .setNegativeButton("Cerrar", null)
                    .show()
            }
        }

        exportViewModel.errorMessage.observe(this) { msg ->
            if (!msg.isNullOrEmpty()) Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

        // ── Botones ───────────────────────────────────────────────
        binding.btnExportPdf.setOnClickListener {
            exportViewModel.exportToPdf(username)
        }

        binding.btnBackFromHistory.setOnClickListener { finish() }

        viewModel.loadSales(username)
    }
}
