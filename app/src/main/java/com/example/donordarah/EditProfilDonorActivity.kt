package com.example.donordarah

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.donordarah.databinding.ActivityEditProfilDonorBinding
import com.example.donordarah.helper.AuthHelper
import com.example.donordarah.helper.FirestoreHelper
import com.example.donordarah.model.User
import kotlinx.coroutines.launch

class EditProfilDonorActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditProfilDonorBinding
    private var currentUser: User? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfilDonorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSpinner()
        loadData()

        binding.btnSimpan.setOnClickListener {
            saveData()
        }
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter.createFromResource(
            this,
            R.array.golongan_darah,
            android.R.layout.simple_spinner_item
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerGolongan.adapter = adapter
    }

    private fun loadData() {
        val userId = AuthHelper.getCurrentUserId() ?: return
        lifecycleScope.launch {
            currentUser = FirestoreHelper.getUser(userId)
            currentUser?.let { user ->
                binding.inputNama.setText(user.nama)
                binding.inputKontak.setText(user.kontak)
                binding.inputLokasi.setText(user.lokasi)
                
                val types = resources.getStringArray(R.array.golongan_darah)
                val index = types.indexOf(user.golonganDarah)
                if (index >= 0) binding.spinnerGolongan.setSelection(index)
            }
        }
    }

    private fun saveData() {
        val user = currentUser ?: return
        val updatedUser = user.copy(
            nama = binding.inputNama.text.toString(),
            kontak = binding.inputKontak.text.toString(),
            lokasi = binding.inputLokasi.text.toString(),
            golonganDarah = binding.spinnerGolongan.selectedItem.toString()
        )

        lifecycleScope.launch {
            try {
                FirestoreHelper.updateUser(updatedUser)
                Toast.makeText(this@EditProfilDonorActivity, "Profil diperbarui", Toast.LENGTH_SHORT).show()
                finish()
            } catch (e: Exception) {
                Toast.makeText(this@EditProfilDonorActivity, "Gagal: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}