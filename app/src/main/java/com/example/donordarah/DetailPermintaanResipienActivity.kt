package com.example.donordarah

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.donordarah.adapter.ResponDonorAdapter
import com.example.donordarah.databinding.ActivityDetailPermintaanResipienBinding
import com.example.donordarah.helper.AuthHelper
import com.example.donordarah.helper.DateHelper
import com.example.donordarah.helper.FirestoreHelper
import com.example.donordarah.model.KonfirmasiDonor
import com.example.donordarah.model.PermintaanDarah
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.Timestamp
import kotlinx.coroutines.launch

class DetailPermintaanResipienActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailPermintaanResipienBinding
    private val adapter = ResponDonorAdapter()
    private var permintaan: PermintaanDarah? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailPermintaanResipienBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val id = intent.getStringExtra("PERMINTAAN_ID") ?: ""
        
        binding.rvPendonor.layoutManager = LinearLayoutManager(this)
        binding.rvPendonor.adapter = adapter

        loadHeader()
        loadDetail(id)

        binding.btnKonfirmasiSelesai.setOnClickListener {
            simpanKonfirmasi()
        }
    }

    private fun simpanKonfirmasi() {
        val p = permintaan ?: return
        val userId = AuthHelper.getCurrentUserId() ?: return

        lifecycleScope.launch {
            binding.btnKonfirmasiSelesai.isEnabled = false
            try {
                val user = FirestoreHelper.getUser(userId)
                val konfirmasi = KonfirmasiDonor(
                    permintaanId = p.id,
                    resipienId = userId,
                    namaResipien = user?.nama ?: "Anonim",
                    golonganDarah = p.golonganDarah,
                    status = "Selesai Verified",
                    createdAt = Timestamp.now()
                )
                
                FirestoreHelper.kirimKonfirmasiDonor(konfirmasi)
                
                // Opsional: Update status permintaan jadi selesai agar tidak muncul di daftar aktif lagi
                FirestoreHelper.updateStatusPermintaan(p.id, "selesai")
                
                Snackbar.make(binding.root, "Konfirmasi berhasil dikirim!", Snackbar.LENGTH_LONG).show()
                binding.btnKonfirmasiSelesai.postDelayed({ finish() }, 2000)
            } catch (e: Exception) {
                binding.btnKonfirmasiSelesai.isEnabled = true
                Snackbar.make(binding.root, "Gagal: ${e.message}", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadHeader() {
        val userId = AuthHelper.getCurrentUserId() ?: return
        lifecycleScope.launch {
            val user = FirestoreHelper.getUser(userId)
            if (user != null) {
                binding.tvNamaUser.text = user.nama
                binding.tvGolonganLabel.text = "Golongan Darah: ${user.golonganDarah}"
            }
        }
    }

    private fun loadDetail(id: String) {
        lifecycleScope.launch {
            // Kita butuh fungsi getPermintaanById di FirestoreHelper
            // Untuk sementara kita cari di list riwayat (kurang efisien tapi bypass)
            val userId = AuthHelper.getCurrentUserId() ?: return@launch
            val list = FirestoreHelper.getRiwayatPermintaan(userId)
            permintaan = list.find { it.id == id }
            
            permintaan?.let { p ->
                binding.tvDetailGolongan.text = "Golongan Darah: ${p.golonganDarah}"
                binding.tvDetailUrgensi.text = "Urgensi: ${p.urgensi}"
                binding.tvDetailLokasi.text = "Tempat: ${p.lokasi}"
                binding.tvDetailTanggal.text = "Dibuat pada: ${DateHelper.formatTimestamp(p.createdAt)}"
                
                // Load respon pendonor
                val respon = FirestoreHelper.getResponByPermintaan(p.id)
                adapter.updateData(respon)

                // Tampilkan tombol konfirmasi jika statusnya masih aktif
                if (p.status == "aktif") {
                    binding.btnKonfirmasiSelesai.visibility = android.view.View.VISIBLE
                } else {
                    binding.btnKonfirmasiSelesai.visibility = android.view.View.GONE
                }
            }
        }
    }
}