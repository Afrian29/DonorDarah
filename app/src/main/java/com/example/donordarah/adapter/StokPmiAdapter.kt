package com.example.donordarah.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.example.donordarah.BroadcastActivity
import com.example.donordarah.R
import com.example.donordarah.databinding.ItemStokDarahBinding
import com.example.donordarah.helper.AuthHelper
import com.example.donordarah.helper.FirestoreHelper
import com.example.donordarah.model.StokPmi
import kotlinx.coroutines.launch

class StokPmiAdapter : RecyclerView.Adapter<StokPmiAdapter.ViewHolder>() {
    private var items: List<StokPmi> = emptyList()

    fun updateData(newItems: List<StokPmi>) {
        val allTypes = listOf("O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-")
        val map = newItems.associateBy { it.golongan }
        items = allTypes.map { type ->
            map[type] ?: StokPmi(type, 0L)
        }
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemStokDarahBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.bind(item)
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(private val binding: ItemStokDarahBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: StokPmi) {
            binding.tvGolongan.text = item.golongan
            binding.tvJumlah.text = binding.root.context.getString(R.string.stok_kantong_format, item.jumlah.toInt())

            // Logika Percabangan Kondisi Stok Darah (int64/Long)
            if (item.jumlah == 0L) {
                // Kondisi 1: Jika field jumlah == 0L
                binding.tvStatusLabel.text = "BUTUH DARAH!"
                binding.tvStatusLabel.setBackgroundResource(R.drawable.bg_status_butuh)
                
                binding.tvStatusLabel.setOnClickListener {
                    // Validasi 1: Mencegah Broadcast Ganda (Redundan)
                    val context = it.context
                    val userId = AuthHelper.getCurrentUserId() ?: return@setOnClickListener
                    
                    if (context is AppCompatActivity) {
                        context.lifecycleScope.launch {
                            // Cek apakah ada broadcast aktif (status 'aktif') milik user ini
                            val activeRequest = FirestoreHelper.getPermintaanAktifResipien(userId)
                            
                            if (activeRequest != null) {
                                // Jika ada yang aktif, batalkan perpindahan dan beri peringatan
                                Toast.makeText(context, "Anda masih memiliki broadcast aktif!", Toast.LENGTH_LONG).show()
                            } else {
                                // Jika tidak ada, boleh buka form broadcast
                                val intent = Intent(context, BroadcastActivity::class.java).apply {
                                    putExtra("GOLONGAN_DARAH", item.golongan)
                                }
                                context.startActivity(intent)
                            }
                        }
                    }
                }
            } else {
                // Kondisi 2: Jika field jumlah > 0L
                binding.tvStatusLabel.text = "TERSEDIA"
                binding.tvStatusLabel.setBackgroundResource(R.drawable.bg_status_tersedia)
                
                binding.tvStatusLabel.setOnClickListener {
                    // Ketika tombol diklik, memunculkan AlertDialog lokasi
                    AlertDialog.Builder(it.context)
                        .setTitle("Informasi Lokasi")
                        .setMessage("Stok darah ${item.golongan} tersedia di UDD PMI Kota Gorontalo. Silakan datang langsung dengan membawa surat pengantar.")
                        .setPositiveButton("OK", null)
                        .show()
                }
            }
        }
    }
}
