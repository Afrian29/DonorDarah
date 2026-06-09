package com.example.donordarah

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.donordarah.databinding.ActivityLoginBinding
import com.example.donordarah.helper.AuthHelper
import com.example.donordarah.helper.FirestoreHelper
import com.example.donordarah.helper.PreferenceHelper
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener {
            login()
        }

        binding.tvRegisterLink.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun login() {
        val email = binding.inputEmail.text.toString()
        val password = binding.inputPassword.text.toString()

        if (email.isEmpty() || password.isEmpty()) {
            Snackbar.make(binding.root, "Email dan password wajib diisi", Snackbar.LENGTH_SHORT).show()
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.btnLogin.isEnabled = false

        lifecycleScope.launch {
            val result = AuthHelper.login(email, password)
            if (result.isSuccess) {
                val userId = result.getOrNull()
                if (userId != null) {
                    val user = FirestoreHelper.getUser(userId)
                    if (user != null) {
                        // Perbarui token FCM setiap kali login berhasil
                        updateFcmToken(userId)
                        
                        PreferenceHelper.savePeran(this@LoginActivity, user.peran)
                        redirectUser(user.peran)
                    } else {
                        Snackbar.make(binding.root, "Data user tidak ditemukan", Snackbar.LENGTH_SHORT).show()
                    }
                }
            } else {
                Snackbar.make(binding.root, "Login gagal: ${result.exceptionOrNull()?.message}", Snackbar.LENGTH_SHORT).show()
            }
            binding.progressBar.visibility = View.GONE
            binding.btnLogin.isEnabled = true
        }
    }

    private fun redirectUser(peran: String) {
        if (peran == "pendonor") {
            startActivity(Intent(this, DonorMainActivity::class.java))
        } else {
            startActivity(Intent(this, ResipienMainActivity::class.java))
        }
        finish()
    }

    private fun updateFcmToken(userId: String) {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result
                lifecycleScope.launch {
                    FirestoreHelper.updateFcmToken(userId, token)
                }
            }
        }
    }
}
