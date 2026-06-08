package com.example.donordarah

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.donordarah.adapter.StokDarahAdapter
import com.example.donordarah.databinding.ActivityResipienMainBinding
import com.example.donordarah.helper.AuthHelper
import com.example.donordarah.helper.FirestoreHelper
import com.example.donordarah.helper.PreferenceHelper
import kotlinx.coroutines.launch

class ResipienMainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityResipienMainBinding
    private val stokAdapter = StokDarahAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResipienMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        loadData()
    }

    private fun setupUI() {
        binding.rvStok.layoutManager = LinearLayoutManager(this)
        binding.rvStok.adapter = stokAdapter

        binding.btnMenu.setOnClickListener {
            val popup = android.widget.PopupMenu(this, it)
            popup.menuInflater.inflate(R.menu.nav_menu_resipien, popup.menu)
            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.nav_riwayat -> startActivity(Intent(this, RiwayatResipienActivity::class.java))
                    R.id.nav_logout -> logout()
                }
                true
            }
            popup.show()
        }

        binding.btnBroadcast.setOnClickListener {
            startActivity(Intent(this, BroadcastActivity::class.java))
        }

        binding.btnRefresh.setOnClickListener {
            loadData()
        }

        binding.btnSwitchPendonor.setOnClickListener {
            startActivity(Intent(this, DonorMainActivity::class.java))
            finish()
        }

        binding.btnSwitchResipien.setOnClickListener {
            // Already in Resipien
        }
    }

    private fun loadData() {
        val userId = AuthHelper.getCurrentUserId() ?: return
        lifecycleScope.launch {
            val user = FirestoreHelper.getUser(userId)
            if (user != null) {
                binding.tvNamaUser.text = user.nama
                binding.tvGolonganLabel.text = "Golongan Darah: ${user.golonganDarah}"
            }
        }

        FirestoreHelper.listenStokDarah { list ->
            stokAdapter.updateData(list)
        }
    }

    private fun logout() {
        AuthHelper.logout()
        PreferenceHelper.clear(this)
        startActivity(Intent(this, LoginActivity::class.java))
        finishAffinity()
    }
}
