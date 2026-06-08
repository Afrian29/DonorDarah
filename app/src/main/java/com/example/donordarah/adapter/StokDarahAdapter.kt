package com.example.donordarah.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.donordarah.databinding.ItemStokDarahBinding
import com.example.donordarah.model.StokDarah

class StokDarahAdapter : RecyclerView.Adapter<StokDarahAdapter.ViewHolder>() {
    private var items: List<StokDarah> = emptyList()

    fun updateData(newItems: List<StokDarah>) {
        val allTypes = listOf("O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-")
        val map = newItems.associateBy { it.golongan }
        items = allTypes.map { type ->
            map[type] ?: StokDarah(type, 0)
        }
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemStokDarahBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(private val binding: ItemStokDarahBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: StokDarah) {
            binding.tvGolongan.text = item.golongan
            binding.tvJumlah.text = "${item.jumlah} Kantong"

            when {
                item.jumlah >= 30 -> {
                    binding.tvStatusLabel.text = "TERSEDIA"
                    binding.tvStatusLabel.setBackgroundResource(com.example.donordarah.R.drawable.bg_status_tersedia)
                }
                item.jumlah >= 1 -> {
                    binding.tvStatusLabel.text = "TERSEDIA"
                    binding.tvStatusLabel.setBackgroundResource(com.example.donordarah.R.drawable.bg_status_menipis)
                }
                else -> {
                    binding.tvStatusLabel.text = "BUTUH DARAH!"
                    binding.tvStatusLabel.setBackgroundResource(com.example.donordarah.R.drawable.bg_status_butuh)
                }
            }
        }
    }
}
