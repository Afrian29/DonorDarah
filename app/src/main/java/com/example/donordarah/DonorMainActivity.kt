package com.example.donordarah

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.lifecycle.lifecycleScope
import com.example.donordarah.databinding.ActivityDonorMainBinding
import com.example.donordarah.helper.AuthHelper
import com.example.donordarah.helper.DateHelper
import com.example.donordarah.helper.FirestoreHelper
import com.example.donordarah.helper.PreferenceHelper
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class DonorMainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDonorMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDonorMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        loadProfile()
    }

    private fun setupUI() {
        binding.btnMenu.setOnClickListener {
            val popup = android.widget.PopupMenu(this, it)
            popup.menuInflater.inflate(R.menu.nav_menu_donor, popup.menu)
            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.nav_notifikasi -> startActivity(Intent(this, NotifikasiDonorActivity::class.java))
                    R.id.nav_riwayat -> startActivity(Intent(this, RiwayatDonorActivity::class.java))
                    R.id.nav_profil -> startActivity(Intent(this, EditProfilDonorActivity::class.java))
                    R.id.nav_logout -> logout()
                }
                true
            }
            popup.show()
        }

        binding.switchStatus.setOnCheckedChangeListener { _, isChecked ->
            updateStatus(isChecked)
        }

        binding.btnNotifikasi.setOnClickListener {
            startActivity(Intent(this, NotifikasiDonorActivity::class.java))
        }

        binding.btnRiwayat.setOnClickListener {
            startActivity(Intent(this, RiwayatDonorActivity::class.java))
        }

        binding.btnProfil.setOnClickListener {
            startActivity(Intent(this, EditProfilDonorActivity::class.java))
        }

        binding.btnSwitchResipien.setOnClickListener {
            startActivity(Intent(this, ResipienMainActivity::class.java))
            finish()
        }
    }

    private fun loadProfile() {
        val userId = AuthHelper.getCurrentUserId() ?: return
        lifecycleScope.launch {
            val user = FirestoreHelper.getUser(userId)
            if (user != null) {
                binding.tvNamaUser.text = user.nama
                binding.tvGolonganLabel.text = "Golongan Darah: ${user.golonganDarah}"
                binding.switchStatus.isChecked = user.statusAktif
                binding.tvStatusLabel.text = if (user.statusAktif) "Siap Donor" else "Tidak Aktif"
            }
        }

        val tglDonorTerakhir = PreferenceHelper.getTanggalDonorTerakhir(this)
        if (DateHelper.isBelumAmanDonor(tglDonorTerakhir)) {
            binding.bannerWarning.visibility = android.view.View.VISIBLE
        } else {
            binding.bannerWarning.visibility = android.view.View.GONE
        }
    }

    private fun updateStatus(status: Boolean) {
        val userId = AuthHelper.getCurrentUserId() ?: return
        lifecycleScope.launch {
            FirestoreHelper.updateStatusAktif(userId, status)
            binding.tvStatusLabel.text = if (status) "Siap Donor" else "Tidak Aktif"
            val msg = if (status) "Status Aktif: Siap Donor" else "Status: Tidak Aktif"
            Snackbar.make(binding.root, msg, Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun logout() {
        AuthHelper.logout()
        PreferenceHelper.clear(this)
        startActivity(Intent(this, LoginActivity::class.java))
        finishAffinity()
    }
}
