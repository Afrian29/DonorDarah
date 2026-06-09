package com.example.donordarah

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.donordarah.databinding.ActivityBroadcastBinding
import com.example.donordarah.helper.AuthHelper
import com.example.donordarah.helper.FcmHelper
import com.example.donordarah.helper.FirestoreHelper
import com.example.donordarah.model.PermintaanDarah
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.Timestamp
import kotlinx.coroutines.launch

class BroadcastActivity : AppCompatActivity() {
    private lateinit var binding: ActivityBroadcastBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBroadcastBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val selectedGolongan = intent.getStringExtra("GOLONGAN_DARAH")
        loadProfile(selectedGolongan)

        binding.btnKirim.setOnClickListener {
            kirimPermintaan()
        }
    }

    private fun loadProfile(preselectedGolongan: String?) {
        val userId = AuthHelper.getCurrentUserId() ?: return
        lifecycleScope.launch {
            val user = FirestoreHelper.getUser(userId)
            if (user != null) {
                binding.inputLokasi.setText(user.lokasi)
                
                // Prioritaskan golongan darah dari item yang diklik (jika ada)
                val targetGolongan = preselectedGolongan ?: user.golonganDarah
                
                val types = resources.getStringArray(R.array.golongan_darah)
                val index = types.indexOf(targetGolongan)
                if (index >= 0) {
                    binding.spinnerGolongan.setSelection(index)
                }
            }
        }
    }

    private fun kirimPermintaan() {
        val userId = AuthHelper.getCurrentUserId() ?: return
        val golongan = binding.spinnerGolongan.selectedItem.toString()
        val lokasi = binding.inputLokasi.text.toString()
        val urgensi = when (binding.rgUrgensi.checkedRadioButtonId) {
            R.id.rb_kritis -> "kritis"
            R.id.rb_mendesak -> "mendesak"
            else -> "normal"
        }

        if (lokasi.isEmpty()) {
            Snackbar.make(binding.root, "Lokasi harus diisi", Snackbar.LENGTH_SHORT).show()
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.btnKirim.isEnabled = false

        lifecycleScope.launch {
            val user = FirestoreHelper.getUser(userId)
            val permintaan = PermintaanDarah(
                resipienId = userId,
                namaResipien = user?.nama ?: "Anonim",
                golonganDarah = golongan,
                lokasi = lokasi,
                urgensi = urgensi,
                status = "aktif",
                createdAt = Timestamp.now()
            )
            FirestoreHelper.buatPermintaan(permintaan)
            
            // Logika Pengiriman Notifikasi ke Pendonor yang Cocok
            val tokens = FirestoreHelper.getTokensForDonor(golongan)
            FcmHelper.kirimNotifikasiKeTokens(
                tokens = tokens,
                title = "Butuh Donor Darah $golongan!",
                body = "${user?.nama ?: "Seseorang"} butuh bantuan dengan darah $golongan",
                dataPayload = mapOf(
                    "id_permintaan" to permintaan.id,
                    "golongan_darah" to golongan,
                    "nama_resipien" to (user?.nama ?: "Anonim"),
                    "lokasi" to lokasi,
                    "urgensi" to urgensi
                )
            )

            Snackbar.make(binding.root, "Permintaan berhasil dikirim", Snackbar.LENGTH_SHORT).show()
            binding.progressBar.visibility = View.GONE
            binding.btnKirim.postDelayed({ finish() }, 1500)
        }
    }
}
