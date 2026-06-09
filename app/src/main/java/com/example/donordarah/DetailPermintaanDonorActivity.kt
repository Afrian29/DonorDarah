package com.example.donordarah

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.donordarah.databinding.ActivityDetailPermintaanDonorBinding
import com.example.donordarah.helper.AuthHelper
import com.example.donordarah.helper.FirestoreHelper
import com.example.donordarah.helper.PreferenceHelper
import com.example.donordarah.model.PermintaanDarah
import com.example.donordarah.model.ResponDonor
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.Timestamp
import kotlinx.coroutines.launch

class DetailPermintaanDonorActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailPermintaanDonorBinding
    private var permintaanId: String = ""
    private var currentPermintaan: PermintaanDarah? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailPermintaanDonorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        permintaanId = intent.getStringExtra("permintaanId") ?: ""
        loadData()

        binding.btnBisa.setOnClickListener { kirimRespon("bisa") }
        binding.btnTidakBisa.setOnClickListener { kirimRespon("tidak_bisa") }
    }

    private fun loadData() {
        val userId = AuthHelper.getCurrentUserId() ?: return
        lifecycleScope.launch {
            // Mengambil detail broadcast berdasarkan ID
            currentPermintaan = FirestoreHelper.getPermintaanById(permintaanId)
            
            currentPermintaan?.let { p ->
                // Update UI dengan data real
                binding.badgeGolongan.text = p.golonganDarah
                binding.tvNama.text = p.namaResipien
                binding.tvLokasi.text = p.lokasi
                binding.tvUrgensi.text = p.urgensi.uppercase()

                // Validasi 2: Mencegah Merespons Broadcast Sendiri
                if (p.resipienId == userId) {
                    // Jika ID peminta sama dengan ID login saat ini
                    binding.btnBisa.isEnabled = false
                    binding.btnBisa.alpha = 0.5f // Visual feedback tombol terkunci
                    binding.btnTidakBisa.visibility = View.GONE
                    
                    Snackbar.make(binding.root, "Anda tidak bisa membantu permintaan Anda sendiri", Snackbar.LENGTH_INDEFINITE).show()
                }
            }
        }
    }

    private fun kirimRespon(status: String) {
        val userId = AuthHelper.getCurrentUserId() ?: return
        lifecycleScope.launch {
            val user = FirestoreHelper.getUser(userId)
            val respon = ResponDonor(
                permintaanId = permintaanId,
                pendonorId = userId,
                namaPendonor = user?.nama ?: "Anonim",
                kontak = user?.kontak ?: "",
                statusRespon = status,
                createdAt = Timestamp.now()
            )
            FirestoreHelper.kirimRespon(respon)
            PreferenceHelper.saveResponPermintaan(this@DetailPermintaanDonorActivity, permintaanId, status)
            
            val msg = if (status == "bisa") "Terima kasih! Respon Anda telah dikirim." else "Respon dikirim."
            Snackbar.make(binding.root, msg, Snackbar.LENGTH_SHORT).show()
            
            binding.btnBisa.isEnabled = false
            binding.btnTidakBisa.isEnabled = false
            binding.btnBisa.postDelayed({ finish() }, 1500)
        }
    }
}
