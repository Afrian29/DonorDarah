package com.example.donordarah.helper

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.donordarah.MainActivity
import com.example.donordarah.R

object NotifikasiHelper {
    private const val CHANNEL_ID = "permintaan_darah_channel"
    private const val CHANNEL_NAME = "Notifikasi Permintaan Darah"
    private const val CHANNEL_DESC = "Digunakan untuk memberitahu ada permintaan donor darah baru"

    /**
     * Membuat dan menampilkan notifikasi visual di bilah status.
     */
    fun tampilkanNotifikasiPermintaan(
        context: Context,
        permintaanId: String,
        golonganDarah: String,
        namaResipien: String,
        lokasi: String,
        urgensi: String
    ) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // 1. Notification Channel (Wajib untuk Android 8.0+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH // Agar muncul sebagai pop-up (Heads-up)
            ).apply {
                description = CHANNEL_DESC
                enableLights(true)
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        // 2. Intent untuk membuka aplikasi saat notifikasi diklik
        // Di sini kita bisa mengarahkan ke Detail Activity jika ada
        val intent = Intent(context, MainActivity::class.java).apply {
            putExtra("permintaanId", permintaanId)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context, 
            permintaanId.hashCode(), 
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        // 3. Build Notifikasi
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_blood_drop) // Pastikan icon ini ada di res/drawable
            .setContentTitle("Dibutuhkan Darah $golonganDarah — ${urgensi.uppercase()}")
            .setContentText("Dari: $namaResipien | Lokasi: $lokasi")
            .setStyle(NotificationCompat.BigTextStyle().bigText("Ada permintaan darah baru untuk $namaResipien di $lokasi. Tingkat urgensi: $urgensi"))
            .setPriority(NotificationCompat.PRIORITY_HIGH) // Untuk Android < 8.0
            .setSound(soundUri)
            .setVibrate(longArrayOf(1000, 1000, 1000))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true) // Hilang saat diklik

        // 4. Munculkan Notifikasi
        notificationManager.notify(permintaanId.hashCode(), builder.build())
    }
}
