package com.example.donordarah.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.donordarah.databinding.ItemRiwayatDonorBinding
import com.example.donordarah.helper.DateHelper
import com.example.donordarah.model.ResponDonor

class RiwayatDonorAdapter : RecyclerView.Adapter<RiwayatDonorAdapter.ViewHolder>() {
    private var items: List<ResponDonor> = emptyList()

    fun updateData(newItems: List<ResponDonor>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRiwayatDonorBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(private val binding: ItemRiwayatDonorBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ResponDonor) {
            binding.tvTanggal.text = DateHelper.formatTimestamp(item.createdAt)
            binding.tvDetail.text = "Merespon permintaan ID: ${item.permintaanId}"
            binding.tvStatus.text = "Status: ${item.statusRespon}"
        }
    }
}