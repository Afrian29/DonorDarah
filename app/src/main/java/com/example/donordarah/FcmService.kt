package com.example.donordarah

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
        PreferenceHelper.saveToken(applicationContext, token)
        
        val userId = AuthHelper.getCurrentUserId()
        if (userId != null) {
            CoroutineScope(Dispatchers.IO).launch {
                FirestoreHelper.updateFcmToken(userId, token)
            }
        }
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        
        val data = remoteMessage.data
        if (data.isNotEmpty()) {
            val permintaanId = data["permintaanId"] ?: ""
            val golonganDarah = data["golonganDarah"] ?: ""
            val namaResipien = remoteMessage.notification?.body?.substringAfter("Dari: ")?.substringBefore(" |") ?: ""
            val lokasi = remoteMessage.notification?.body?.substringAfter("Lokasi: ") ?: ""
            val urgensi = data["urgensi"] ?: ""

            NotifikasiHelper.tampilkanNotifikasiPermintaan(
                applicationContext,
                permintaanId,
                golonganDarah,
                namaResipien,
                lokasi,
                urgensi
            )
        }
    }
}
