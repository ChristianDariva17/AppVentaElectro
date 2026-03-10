package com.example.proyectologin

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.proyectologin.model.Sale

class SaleAdapter(
    private val saleList: List<Sale>
) : RecyclerView.Adapter<SaleAdapter.SaleViewHolder>() {

    inner class SaleViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvSaleId: TextView = itemView.findViewById(R.id.tvSaleId)
        val tvSaleDate: TextView = itemView.findViewById(R.id.tvSaleDate)
        val tvSaleDetail: TextView = itemView.findViewById(R.id.tvSaleDetail)
        val tvSaleTotal: TextView = itemView.findViewById(R.id.tvSaleTotal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SaleViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_sale, parent, false)
        return SaleViewHolder(view)
    }

    override fun onBindViewHolder(holder: SaleViewHolder, position: Int) {
        val sale = saleList[position]
        holder.tvSaleId.text = "Venta #${sale.id}"
        holder.tvSaleDate.text = sale.date
        // Formatea el detalle reemplazando el separador por saltos de línea
        holder.tvSaleDetail.text = sale.detail.replace(" | ", "\n")
        holder.tvSaleTotal.text = "S/ %.2f".format(sale.total)
    }

    override fun getItemCount() = saleList.size
}
