package com.example.donordarah.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import android.content.Intent
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.example.donordarah.R
import com.example.donordarah.BroadcastActivity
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
            binding.tvJumlah.text = binding.root.context.getString(R.string.stok_kantong_format, item.jumlah)

            // Konfigurasi Label Status sebagai Tombol Dinamis
            if (item.jumlah == 0) {
                // Kondisi 1: Stok Habis -> Jadi Tombol Broadcast
                binding.tvStatusLabel.text = "BUTUH DARAH!"
                binding.tvStatusLabel.setBackgroundResource(R.drawable.bg_status_butuh)
                binding.tvStatusLabel.setOnClickListener {
                    val intent = Intent(it.context, BroadcastActivity::class.java).apply {
                        putExtra("GOLONGAN_DARAH", item.golongan)
                    }
                    it.context.startActivity(intent)
                }
            } else {
                // Kondisi 2: Stok Tersedia -> Jadi Tombol Info Lokasi
                binding.tvStatusLabel.text = "TERSEDIA"
                val bgRes = if (item.jumlah >= 30) R.drawable.bg_status_tersedia else R.drawable.bg_status_menipis
                binding.tvStatusLabel.setBackgroundResource(bgRes)
                
                binding.tvStatusLabel.setOnClickListener {
                    AlertDialog.Builder(it.context)
                        .setTitle("Informasi Lokasi Darah")
                        .setMessage("Stok darah ${item.golongan} tersedia di UDD PMI Kota Gorontalo.\n\nAlamat: Jl. Drs. Achmad Nadjamuddin No.20\nSilakan datang langsung dengan membawa surat pengantar rumah sakit.")
                        .setPositiveButton("Tutup", null)
                        .setIcon(R.drawable.ic_blood_drop)
                        .show()
                }
            }
        }
    }
}
