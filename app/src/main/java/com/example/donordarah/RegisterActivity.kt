package com.example.donordarah

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.donordarah.databinding.ActivityRegisterBinding
import com.example.donordarah.helper.AuthHelper
import com.example.donordarah.helper.FirestoreHelper
import com.example.donordarah.helper.PreferenceHelper
import com.example.donordarah.model.User
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.Timestamp
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = ArrayAdapter.createFromResource(
            this,
            R.array.golongan_darah,
            android.R.layout.simple_spinner_item
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerGolongan.adapter = adapter

        binding.btnRegister.setOnClickListener {
            register()
        }
    }

    private fun register() {
        val nama = binding.inputNama.text.toString()
        val email = binding.inputEmail.text.toString()
        val kontak = binding.inputKontak.text.toString()
        val password = binding.inputPassword.text.toString()
        val lokasi = binding.inputLokasi.text.toString()
        val golonganDarah = binding.spinnerGolongan.selectedItem.toString()
        val peran = if (binding.rbPendonor.isChecked) "pendonor" else "resipien"

        if (nama.isEmpty() || email.isEmpty() || kontak.isEmpty() || password.isEmpty() || lokasi.isEmpty()) {
            Snackbar.make(binding.root, "Semua field wajib diisi", Snackbar.LENGTH_SHORT).show()
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.btnRegister.isEnabled = false

        lifecycleScope.launch {
            val result = AuthHelper.register(email, password)
            if (result.isSuccess) {
                val userId = result.getOrNull()
                if (userId != null) {
                    val user = User(
                        userId = userId,
                        nama = nama,
                        kontak = kontak,
                        peran = peran,
                        golonganDarah = golonganDarah,
                        lokasi = lokasi,
                        statusAktif = false,
                        createdAt = Timestamp.now()
                    )
                    FirestoreHelper.saveUser(user)
                    PreferenceHelper.savePeran(this@RegisterActivity, peran)
                    redirectUser(peran)
                }
            } else {
                Snackbar.make(binding.root, "Registrasi gagal: ${result.exceptionOrNull()?.message}", Snackbar.LENGTH_SHORT).show()
            }
            binding.progressBar.visibility = View.GONE
            binding.btnRegister.isEnabled = true
        }
    }

    private fun redirectUser(peran: String) {
        if (peran == "pendonor") {
            startActivity(Intent(this, DonorMainActivity::class.java))
        } else {
            startActivity(Intent(this, ResipienMainActivity::class.java))
        }
        finishAffinity()
    }
}
