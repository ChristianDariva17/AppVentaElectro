package com.example.proyectologin.activities

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyectologin.AdminProductAdapter
import com.example.proyectologin.R
import com.example.proyectologin.databinding.ActivityAdminBinding
import com.example.proyectologin.model.Product
import com.example.proyectologin.viewmodel.AdminViewModel

class AdminActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminBinding
    private lateinit var adapter: AdminProductAdapter
    private val viewModel: AdminViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        observeViewModel()

        binding.btnBack.setOnClickListener { finish() }
        binding.btnAddProduct.setOnClickListener { showProductDialog(null) }
    }

    private fun setupRecyclerView() {
        adapter = AdminProductAdapter(
            products = emptyList(),
            onEdit   = { product -> showProductDialog(product) },
            onDelete = { product -> showDeleteDialog(product) }
        )
        binding.rvAdminProducts.layoutManager = LinearLayoutManager(this)
        binding.rvAdminProducts.adapter = adapter
    }

    private fun observeViewModel() {
        viewModel.allProducts.observe(this) { products ->
            adapter.updateList(products)
        }

        viewModel.operationStatus.observe(this) { result ->
            result?.let { (success, message) ->
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                viewModel.resetStatus()
            }
        }
    }

    // ── DIÁLOGO AGREGAR / EDITAR ──────────────────────────────────
    private fun showProductDialog(product: Product?) {
        val isEdit = product != null
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 8)
        }

        val etName  = EditText(this).apply { hint = "Nombre del producto"; setText(product?.name ?: "") }
        val etPrice = EditText(this).apply { hint = "Precio (S/)"; inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL; setText(product?.price?.toString() ?: "") }
        val etStock = EditText(this).apply { hint = "Stock"; inputType = android.text.InputType.TYPE_CLASS_NUMBER; setText(product?.stock?.toString() ?: "") }

        layout.addView(etName)
        layout.addView(etPrice)
        layout.addView(etStock)

        AlertDialog.Builder(this)
            .setTitle(if (isEdit) "✏️ Editar producto" else "➕ Nuevo producto")
            .setView(layout)
            .setPositiveButton(if (isEdit) "Guardar" else "Agregar") { _, _ ->
                val name  = etName.text.toString().trim()
                val price = etPrice.text.toString().toDoubleOrNull() ?: 0.0
                val stock = etStock.text.toString().toIntOrNull() ?: 0

                if (name.isEmpty()) {
                    etName.error = "El nombre es requerido"
                    return@setPositiveButton
                }

                if (isEdit) {
                    viewModel.updateProduct(product!!.copy(name = name, price = price, stock = stock))
                } else {
                    viewModel.addProduct(name, price, stock)
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    // ── DIÁLOGO ELIMINAR ─────────────────────────────────────────
    private fun showDeleteDialog(product: Product) {
        AlertDialog.Builder(this)
            .setTitle("🗑️ Eliminar producto")
            .setMessage("¿Deseas desactivar \"${product.name}\"?\nNo aparecerá en la tienda pero se conservará en el historial.")
            .setPositiveButton("Desactivar") { _, _ ->
                viewModel.deleteProduct(product.id)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
