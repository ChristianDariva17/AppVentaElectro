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

    private var filteredList = productList.toMutableList()

    inner class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView     = itemView.findViewById(R.id.tvProductName)
        val tvPrice: TextView    = itemView.findViewById(R.id.tvProductPrice)
        val tvStock: TextView    = itemView.findViewById(R.id.tvProductStock)
        val tvQuantity: TextView = itemView.findViewById(R.id.tvQuantity)
        val btnPlus: Button      = itemView.findViewById(R.id.btnPlus)
        val btnMinus: Button     = itemView.findViewById(R.id.btnMinus)
        val btnAdd: Button       = itemView.findViewById(R.id.btnAddToCart)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = filteredList[position]

        holder.tvName.text     = product.name
        holder.tvPrice.text    = "S/ %.2f".format(product.price)
        holder.tvStock.text    = "Stock disponible: ${product.stock}"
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
            if (product.quantity > 1) {   // ← Mínimo 1, no 0
                product.quantity--
                holder.tvQuantity.text = product.quantity.toString()
            }
        }

        holder.btnAdd.setOnClickListener {
            if (product.quantity > 0) {
                onAddToCart(product)
                // Resetea visualmente a 1 tras agregar
                product.quantity = 1
                holder.tvQuantity.text = "1"
                Toast.makeText(holder.itemView.context,
                    "${product.name} agregado ✅", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(holder.itemView.context,
                    "Selecciona al menos 1 unidad", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun getItemCount() = filteredList.size

    fun filter(query: String): Int {
        return filterAndSort(query = query)
    }

    // Búsqueda + precio + orden combinados
    fun filterAndSort(
        query: String   = "",
        minPrice: Double? = null,
        maxPrice: Double? = null,
        sortAsc: Boolean? = null   // true=asc, false=desc, null=sin orden
    ): Int {
        var result = productList.toMutableList()

        // Filtro por nombre
        if (query.isNotEmpty()) {
            result = result.filter {
                it.name.contains(query, ignoreCase = true)
            }.toMutableList()
        }

        // Filtro por precio mínimo
        if (minPrice != null) {
            result = result.filter { it.price >= minPrice }.toMutableList()
        }

        // Filtro por precio máximo
        if (maxPrice != null) {
            result = result.filter { it.price <= maxPrice }.toMutableList()
        }

        // Ordenamiento
        result = when (sortAsc) {
            true  -> result.sortedBy { it.price }.toMutableList()
            false -> result.sortedByDescending { it.price }.toMutableList()
            null  -> result
        }

        filteredList = result
        notifyDataSetChanged()
        return filteredList.size
    }
}
