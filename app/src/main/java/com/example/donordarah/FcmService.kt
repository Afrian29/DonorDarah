package com.example.donordarah

import android.util.Log
import com.example.donordarah.helper.AuthHelper
import com.example.donordarah.helper.FirestoreHelper
import com.example.donordarah.helper.NotifikasiHelper
import com.example.donordarah.helper.PreferenceHelper
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class FcmService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM_TOKEN", "Token Baru: $token")
        
        // Simpan ke SharedPreferences
        PreferenceHelper.saveToken(applicationContext, token)
        
        // Update ke Firestore jika user sedang login
        val userId = AuthHelper.getCurrentUserId()
        if (userId != null) {
            CoroutineScope(Dispatchers.IO).launch {
                FirestoreHelper.updateFcmToken(userId, token)
            }
        }
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        Log.d("FCM_MSG", "Pesan diterima dari: ${remoteMessage.from}")

        // Ekstraksi data dari objek "data" di payload JSON
        val data = remoteMessage.data
        if (data.isNotEmpty()) {
            val permintaanId = data["id_permintaan"] ?: ""
            val golonganDarah = data["golongan_darah"] ?: ""
            val namaResipien = data["nama_resipien"] ?: "Seseorang"
            val lokasi = data["lokasi"] ?: "Rumah Sakit"
            val urgensi = data["urgensi"] ?: "Normal"

            // Tampilkan notifikasi visual
            NotifikasiHelper.tampilkanNotifikasiPermintaan(
                applicationContext,
                permintaanId,
                golonganDarah,
                namaResipien,
                lokasi,
                urgensi
            )
        } else {
            // Jika hanya objek "notification" (biasanya saat app di foreground)
            remoteMessage.notification?.let {
                Log.d("FCM_MSG", "Pesan Notification: ${it.body}")
                // Anda bisa menangani notifikasi sederhana di sini jika data kosong
            }
        }
    }
}
