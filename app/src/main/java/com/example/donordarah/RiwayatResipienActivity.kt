package com.example.donordarah

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.donordarah.adapter.RiwayatResipienAdapter
import com.example.donordarah.databinding.ActivityRiwayatResipienBinding
import com.example.donordarah.helper.AuthHelper
import com.example.donordarah.helper.FirestoreHelper
import kotlinx.coroutines.launch

class RiwayatResipienActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRiwayatResipienBinding
    private val adapter = RiwayatResipienAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRiwayatResipienBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvRiwayat.layoutManager = LinearLayoutManager(this)
        binding.rvRiwayat.adapter = adapter

        loadHeader()
        loadData()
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

    private fun loadData() {
        val userId = AuthHelper.getCurrentUserId() ?: return
        lifecycleScope.launch {
            try {
                val list = FirestoreHelper.getRiwayatPermintaan(userId)
                adapter.updateData(list)

                if (list.isEmpty()) {
                    binding.tvEmpty.text = "Belum ada riwayat"
                    binding.tvEmpty.visibility = View.VISIBLE
                } else {
                    binding.tvEmpty.visibility = View.GONE
                }
            } catch (e: Exception) {
                binding.tvEmpty.text = "Gagal memuat data: ${e.message}"
                binding.tvEmpty.visibility = View.VISIBLE
            }
        }
    }
}