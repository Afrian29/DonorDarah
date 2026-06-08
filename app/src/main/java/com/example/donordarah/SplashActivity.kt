package com.example.donordarah

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.donordarah.helper.AuthHelper
import com.example.donordarah.helper.PreferenceHelper

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        Handler(Looper.getMainLooper()).postDelayed({
            checkLogin()
        }, 2000)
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
