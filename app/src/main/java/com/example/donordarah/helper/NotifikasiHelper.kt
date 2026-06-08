package com.example.donordarah.helper

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.donordarah.MainActivity
import com.example.donordarah.R

object NotifikasiHelper {
    private const val CHANNEL_ID = "permintaan_darah_channel"
    private const val CHANNEL_NAME = "Permintaan Darah"

    fun tampilkanNotifikasiPermintaan(
        context: Context,
        permintaanId: String,
        golonganDarah: String,
        namaResipien: String,
        lokasi: String,
        urgensi: String
    ) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH)
            notificationManager.createNotificationChannel(channel)
        }

        // Target activity (adjust if needed, e.g., DetailPermintaanDonorActivity)
        val intent = Intent(context, MainActivity::class.java).apply {
            putExtra("permintaanId", permintaanId)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_blood_drop) // Make sure this exists
            .setContentTitle("Permintaan Darah $golonganDarah — ${urgensi.uppercase()}")
            .setContentText("Dari: $namaResipien | Lokasi: $lokasi")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        notificationManager.notify(permintaanId.hashCode(), builder.build())
    }
}
