package com.example.donordarah

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.donordarah.adapter.NotifikasiDonorAdapter
import com.example.donordarah.databinding.ActivityNotifikasiDonorBinding
import com.example.donordarah.helper.AuthHelper
import com.example.donordarah.helper.FirestoreHelper
import kotlinx.coroutines.launch

class NotifikasiDonorActivity : AppCompatActivity() {
    private lateinit var binding: ActivityNotifikasiDonorBinding
    private lateinit var adapter: NotifikasiDonorAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotifikasiDonorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        loadNotifications()
    }

    private fun setupUI() {
        adapter = NotifikasiDonorAdapter { permintaanId ->
            val intent = Intent(this, DetailPermintaanDonorActivity::class.java)
            intent.putExtra("permintaanId", permintaanId)
            startActivity(intent)
        }
        binding.rvNotifikasi.layoutManager = LinearLayoutManager(this)
        binding.rvNotifikasi.adapter = adapter

        binding.btnBack.setOnClickListener { finish() }
    }

    private fun loadNotifications() {
        val userId = AuthHelper.getCurrentUserId() ?: return
        lifecycleScope.launch {
            val user = FirestoreHelper.getUser(userId)
            if (user != null) {
                FirestoreHelper.listenPermintaanMasuk(user.golonganDarah) { list ->
                    adapter.updateData(list)
                }
            }
        }
    }
}
