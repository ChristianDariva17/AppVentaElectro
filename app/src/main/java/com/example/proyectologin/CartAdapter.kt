package com.example.proyectologin

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.proyectologin.model.CartItem

class CartAdapter(
    private val cartList: List<CartItem>,
    private val onItemRemoved: (CartItem) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    inner class CartViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView     = itemView.findViewById(R.id.tvCartProductName)
        val tvPrice: TextView    = itemView.findViewById(R.id.tvCartProductPrice)
        val tvQuantity: TextView = itemView.findViewById(R.id.tvCartQuantity)
        val tvSubtotal: TextView = itemView.findViewById(R.id.tvCartSubtotal)
        val btnRemove: ImageButton = itemView.findViewById(R.id.btnRemoveItem)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val item = cartList[position]
        holder.tvName.text     = item.productName
        holder.tvPrice.text    = "S/ %.2f c/u".format(item.price)
        holder.tvQuantity.text = "x${item.quantity}"
        holder.tvSubtotal.text = "S/ %.2f".format(item.subtotal)

        holder.btnRemove.setOnClickListener {
            onItemRemoved(item)   // ← Delega al ViewModel, Room actualiza la lista sola
        }
    }

    override fun getItemCount() = cartList.size
}
