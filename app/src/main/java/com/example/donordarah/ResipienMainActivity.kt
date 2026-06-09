package com.example.donordarah

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.donordarah.adapter.StokPmiAdapter
import com.example.donordarah.databinding.ActivityResipienMainBinding
import com.example.donordarah.helper.AuthHelper
import com.example.donordarah.helper.FirestoreHelper
import com.example.donordarah.helper.PreferenceHelper
import com.example.donordarah.model.StokPmi
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.launch

class ResipienMainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityResipienMainBinding
    private val stokAdapter = StokPmiAdapter()

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Snackbar.make(binding.root, "Izin notifikasi ditolak.", Snackbar.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResipienMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        listenStokPmi()
        checkNotificationPermission()
        updateFcmToken()
    }

    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun updateFcmToken() {
        val userId = AuthHelper.getCurrentUserId() ?: return
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result
                lifecycleScope.launch {
                    FirestoreHelper.updateFcmToken(userId, token)
                }
            }
        }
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

        binding.btnRefresh.setOnClickListener {
            // Data updated automatically via SnapshotListener
        }

        binding.btnSwitchPendonor.setOnClickListener {
            startActivity(Intent(this, DonorMainActivity::class.java))
            finish()
        }
    }

    private fun listenStokPmi() {
        val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
        
        // Membaca data dari koleksi 'stok_darah' secara real-time
        db.collection("stok_darah")
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    // Log error jika diperlukan
                    return@addSnapshotListener
                }
                
                // Konversi dokumen Firestore menjadi list objek StokPmi
                val list = snapshot?.documents?.mapNotNull { it.toObject(StokPmi::class.java) } ?: emptyList()
                
                // Update data di adapter (tampilan langsung berubah otomatis)
                stokAdapter.updateData(list)
                
                loadUserProfile()
            }
    }

    private fun loadUserProfile() {
        val userId = AuthHelper.getCurrentUserId() ?: return
        lifecycleScope.launch {
            val user = FirestoreHelper.getUser(userId)
            if (user != null) {
                binding.tvNamaUser.text = user.nama
                binding.tvGolonganLabel.text = getString(R.string.golongan_darah_format, user.golonganDarah)
            }
        }
    }

    private fun logout() {
        AuthHelper.logout()
        PreferenceHelper.clear(this)
        startActivity(Intent(this, LoginActivity::class.java))
        finishAffinity()
    }
}
