package com.example.donordarah

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.donordarah.helper.AuthHelper
import com.example.donordarah.helper.FirestoreHelper
import com.example.donordarah.helper.PreferenceHelper
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        Handler(Looper.getMainLooper()).postDelayed({
            checkLogin()
        }, 2000)

        registerFcmToken()
    }

    private fun registerFcmToken() {
        val userId = AuthHelper.getCurrentUserId() ?: return
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result
                PreferenceHelper.saveToken(this, token)
                CoroutineScope(Dispatchers.IO).launch {
                    FirestoreHelper.updateFcmToken(userId, token)
                }
            }
        }
    }

    private fun checkLogin() {
        if (AuthHelper.isLoggedIn()) {
            val peran = PreferenceHelper.getPeran(this)
            if (peran == "pendonor") {
                startActivity(Intent(this, DonorMainActivity::class.java))
            } else {
                startActivity(Intent(this, ResipienMainActivity::class.java))
            }
        } else {
            startActivity(Intent(this, LoginActivity::class.java))
        }
        finish()
    }
}
