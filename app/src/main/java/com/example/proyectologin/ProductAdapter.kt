package com.example.proyectologin

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.proyectologin.model.Product

class ProductAdapter(
    private val productList: List<Product>,
    private val onAddToCart: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    // Lista filtrada que se muestra en pantalla
    private var filteredList = productList.toMutableList()

    inner class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvProductName)
        val tvPrice: TextView = itemView.findViewById(R.id.tvProductPrice)
        val tvStock: TextView = itemView.findViewById(R.id.tvProductStock)
        val tvQuantity: TextView = itemView.findViewById(R.id.tvQuantity)
        val btnPlus: Button = itemView.findViewById(R.id.btnPlus)
        val btnMinus: Button = itemView.findViewById(R.id.btnMinus)
        val btnAdd: Button = itemView.findViewById(R.id.btnAddToCart)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = filteredList[position]

        holder.tvName.text = product.name
        holder.tvPrice.text = "S/ %.2f".format(product.price)
        holder.tvStock.text = "Stock disponible: ${product.stock}"
        holder.tvQuantity.text = product.quantity.toString()

        holder.btnPlus.setOnClickListener {
            if (product.quantity < product.stock) {
                product.quantity++
                holder.tvQuantity.text = product.quantity.toString()
            } else {
                Toast.makeText(holder.itemView.context,
                    "Stock máximo alcanzado", Toast.LENGTH_SHORT).show()
            }
        }

        holder.btnMinus.setOnClickListener {
            if (product.quantity > 0) {
                product.quantity--
                holder.tvQuantity.text = product.quantity.toString()
            }
        }

        holder.btnAdd.setOnClickListener {
            if (product.quantity > 0) {
                onAddToCart(product)
                Toast.makeText(holder.itemView.context,
                    "${product.name} agregado ✅", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(holder.itemView.context,
                    "Selecciona al menos 1 unidad", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun getItemCount() = filteredList.size

    // ← NUEVO: Función de filtrado
    fun filter(query: String): Int {
        filteredList = if (query.isEmpty()) {
            productList.toMutableList()
        } else {
            productList.filter { product ->
                product.name.contains(query, ignoreCase = true)
            }.toMutableList()
        }
        notifyDataSetChanged()
        return filteredList.size  // Retorna cuántos resultados hay
    }
}
