package com.example.donordarah.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.donordarah.databinding.ItemNotifikasiDonorBinding
import com.example.donordarah.helper.DateHelper
import com.example.donordarah.model.PermintaanDarah

class NotifikasiDonorAdapter(private val onItemClick: (String) -> Unit) : RecyclerView.Adapter<NotifikasiDonorAdapter.ViewHolder>() {
    private var items: List<PermintaanDarah> = emptyList()

    fun updateData(newItems: List<PermintaanDarah>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemNotifikasiDonorBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position], onItemClick)
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(private val binding: ItemNotifikasiDonorBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: PermintaanDarah, onClick: (String) -> Unit) {
            binding.badgeGolongan.text = item.golonganDarah
            binding.tvNama.text = item.namaResipien
            binding.tvLokasi.text = item.lokasi
            binding.chipUrgensi.text = item.urgensi.uppercase()
            binding.tvWaktu.text = item.createdAt?.let { DateHelper.formatTimestamp(it) } ?: "-"

            binding.root.setOnClickListener {
                onClick(item.id)
            }
        }
    }
}
