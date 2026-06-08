package com.example.donordarah

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.donordarah.databinding.ActivityBroadcastBinding
import com.example.donordarah.helper.AuthHelper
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

        loadProfile()

        binding.btnKirim.setOnClickListener {
            kirimPermintaan()
        }
    }

    private fun loadProfile() {
        val userId = AuthHelper.getCurrentUserId() ?: return
        lifecycleScope.launch {
            val user = FirestoreHelper.getUser(userId)
            if (user != null) {
                binding.inputGolongan.setText(user.golonganDarah)
                binding.inputLokasi.setText(user.lokasi)
            }
        }
    }

    private fun kirimPermintaan() {
        val userId = AuthHelper.getCurrentUserId() ?: return
        val golongan = binding.inputGolongan.text.toString()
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
            Snackbar.make(binding.root, "Permintaan berhasil dikirim", Snackbar.LENGTH_SHORT).show()
            binding.progressBar.visibility = View.GONE
            binding.btnKirim.postDelayed({ finish() }, 1500)
        }
    }
}
