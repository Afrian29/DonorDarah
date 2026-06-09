package com.example.donordarah.adapter

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.donordarah.databinding.ItemPendonorResponBinding
import com.example.donordarah.model.ResponDonor

class ResponDonorAdapter : RecyclerView.Adapter<ResponDonorAdapter.ViewHolder>() {
    private var items: List<ResponDonor> = emptyList()

    fun updateData(newItems: List<ResponDonor>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPendonorResponBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position], position + 1)
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(private val binding: ItemPendonorResponBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ResponDonor, index: Int) {
            binding.tvPendonorLabel.text = "Pendonor $index"
            binding.tvNamaPendonor.text = item.namaPendonor
            binding.tvStatusRespon.text = if (item.statusRespon == "bisa") "Status: Siap menuju lokasi rumah sakit" else "Status: Berhalangan"
            
            binding.btnWhatsapp.setOnClickListener {
                val url = "https://api.whatsapp.com/send?phone=${item.kontak}"
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                it.context.startActivity(intent)
            }
        }
    }
}