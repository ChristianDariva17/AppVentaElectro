package com.example.proyectologin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.proyectologin.databinding.ItemAdminProductBinding
import com.example.proyectologin.model.Product

class AdminProductAdapter(
    private var products: List<Product>,
    private val onEdit: (Product) -> Unit,
    private val onDelete: (Product) -> Unit
) : RecyclerView.Adapter<AdminProductAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemAdminProductBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(ItemAdminProductBinding.inflate(
            LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = products.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val product = products[position]
        holder.binding.apply {
            tvProductName.text  = product.name
            tvProductPrice.text = "S/ %.2f".format(product.price)
            tvProductStock.text = "Stock: ${product.stock}"
            tvStatus.text       = if (product.isActive) "✅ Activo" else "❌ Inactivo"
            btnEdit.setOnClickListener   { onEdit(product) }
            btnDelete.setOnClickListener { onDelete(product) }
        }
    }

    fun updateList(newList: List<Product>) {
        products = newList
        notifyDataSetChanged()
    }
}
