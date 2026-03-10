package com.example.proyectologin

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.proyectologin.model.Product

class CartAdapter(
    private val cartList: MutableList<Product>,
    private val onItemRemoved: () -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    inner class CartViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvCartProductName)
        val tvPrice: TextView = itemView.findViewById(R.id.tvCartProductPrice)
        val tvQuantity: TextView = itemView.findViewById(R.id.tvCartQuantity)
        val tvSubtotal: TextView = itemView.findViewById(R.id.tvCartSubtotal)
        val btnRemove: Button = itemView.findViewById(R.id.btnRemoveItem)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val item = cartList[position]
        holder.tvName.text = item.name
        holder.tvPrice.text = "S/ %.2f c/u".format(item.price)
        holder.tvQuantity.text = "x${item.quantity}"
        holder.tvSubtotal.text = "S/ %.2f".format(item.price * item.quantity)

        holder.btnRemove.setOnClickListener {
            cartList.removeAt(position)
            notifyItemRemoved(position)
            notifyItemRangeChanged(position, cartList.size)
            onItemRemoved()
        }
    }

    override fun getItemCount() = cartList.size
}
