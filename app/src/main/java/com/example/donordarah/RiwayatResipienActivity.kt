package com.example.donordarah

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.donordarah.adapter.RiwayatResipienAdapter
import com.example.donordarah.databinding.ActivityRiwayatBinding
import com.example.donordarah.helper.AuthHelper
import com.example.donordarah.helper.FirestoreHelper
import kotlinx.coroutines.launch

class RiwayatResipienActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRiwayatBinding
    private val adapter = RiwayatResipienAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRiwayatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvTitle.text = "Riwayat Permintaan"
        binding.rvRiwayat.layoutManager = LinearLayoutManager(this)
        binding.rvRiwayat.adapter = adapter

        loadData()
    }

    private fun loadData() {
        val userId = AuthHelper.getCurrentUserId() ?: return
        lifecycleScope.launch {
            val list = FirestoreHelper.getRiwayatPermintaan(userId)
            adapter.updateData(list)
            
            if (list.isEmpty()) {
                binding.tvEmpty.visibility = View.VISIBLE
            } else {
                binding.tvEmpty.visibility = View.GONE
            }
        }
    }
}