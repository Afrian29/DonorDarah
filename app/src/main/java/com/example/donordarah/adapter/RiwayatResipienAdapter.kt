package com.example.donordarah.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import android.content.Intent
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.example.donordarah.R
import com.example.donordarah.DetailPermintaanResipienActivity
import com.example.donordarah.databinding.ItemRiwayatResipienV2Binding
import com.example.donordarah.helper.DateHelper
import com.example.donordarah.model.PermintaanDarah

class RiwayatResipienAdapter : RecyclerView.Adapter<RiwayatResipienAdapter.ViewHolder>() {
    private var items: List<PermintaanDarah> = emptyList()

    fun updateData(newItems: List<PermintaanDarah>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRiwayatResipienV2Binding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(private val binding: ItemRiwayatResipienV2Binding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: PermintaanDarah) {
            val context = binding.root.context
            
            binding.tvStatusHeader.text = if (item.status == "aktif") "Riwayat Permintaan Aktif" else "Riwayat Permintaan Selesai"
            binding.tvTitle.text = "Kebutuhan Darah ${item.golonganDarah} (${item.urgensi})"
            binding.tvLokasi.text = item.lokasi
            binding.tvTanggal.text = "Dikirim: ${DateHelper.formatTimestamp(item.createdAt)}"
            binding.tvStatusInfo.text = "Status: ${item.status}"
            
            if (item.status == "aktif") {
                binding.btnLihatPendonor.visibility = View.VISIBLE
                binding.btnLihatPendonor.setOnClickListener {
                    val intent = Intent(context, DetailPermintaanResipienActivity::class.java).apply {
                        putExtra("PERMINTAAN_ID", item.id)
                    }
                    context.startActivity(intent)
                }
            } else {
                binding.btnLihatPendonor.visibility = View.GONE
            }
        }
    }
}