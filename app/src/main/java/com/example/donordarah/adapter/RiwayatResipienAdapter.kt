package com.example.donordarah.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.donordarah.databinding.ItemRiwayatResipienBinding
import com.example.donordarah.helper.DateHelper
import com.example.donordarah.model.PermintaanDarah

class RiwayatResipienAdapter : RecyclerView.Adapter<RiwayatResipienAdapter.ViewHolder>() {
    private var items: List<PermintaanDarah> = emptyList()

    fun updateData(newItems: List<PermintaanDarah>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRiwayatResipienBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(private val binding: ItemRiwayatResipienBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: PermintaanDarah) {
            binding.tvTanggal.text = DateHelper.formatTimestamp(item.createdAt)
            binding.tvDetail.text = "Permintaan ${item.golonganDarah} di ${item.lokasi}"
            binding.tvStatus.text = "Status: ${item.status}"
        }
    }
}