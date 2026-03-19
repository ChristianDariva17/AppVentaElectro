package com.example.proyectologin

import android.bluetooth.BluetoothDevice
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.proyectologin.databinding.ItemPrinterBinding

class PrinterAdapter(
    private val devices: List<BluetoothDevice>,
    private val onSelect: (BluetoothDevice) -> Unit
) : RecyclerView.Adapter<PrinterAdapter.ViewHolder>() {

    private var selectedPosition = -1

    inner class ViewHolder(val binding: ItemPrinterBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(ItemPrinterBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = devices.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val device = devices[position]
        holder.binding.tvPrinterName.text    = device.name ?: "Impresora desconocida"
        holder.binding.tvPrinterAddress.text = device.address
        holder.binding.root.isSelected = position == selectedPosition

        holder.binding.root.setOnClickListener {
            val prev = selectedPosition
            selectedPosition = holder.adapterPosition
            notifyItemChanged(prev)
            notifyItemChanged(selectedPosition)
            onSelect(device)
        }
    }
}
