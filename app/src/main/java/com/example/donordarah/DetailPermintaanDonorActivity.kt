package com.example.donordarah

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.donordarah.databinding.ActivityDetailPermintaanDonorBinding
import com.example.donordarah.helper.AuthHelper
import com.example.donordarah.helper.FirestoreHelper
import com.example.donordarah.helper.PreferenceHelper
import com.example.donordarah.model.ResponDonor
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.Timestamp
import kotlinx.coroutines.launch

class DetailPermintaanDonorActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailPermintaanDonorBinding
    private var permintaanId: String = ""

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
        lifecycleScope.launch {
            // In a real app, we'd fetch the PermintaanDarah details using permintaanId
            // For now, assume it's passed or fetched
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
