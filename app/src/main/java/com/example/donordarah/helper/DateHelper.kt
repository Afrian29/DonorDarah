package com.example.donordarah.helper

import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

object DateHelper {
    fun formatTimestamp(timestamp: Timestamp?): String {
        if (timestamp == null) return "-"
        val date = timestamp.toDate()
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
        return sdf.format(date)
    }

    fun hitungSelisihHari(tanggal: Date): Int {
        val diff = Date().time - tanggal.time
        return TimeUnit.MILLISECONDS.toDays(diff).toInt()
    }

    fun isBelumAmanDonor(tanggalDonorTerakhir: String?): Boolean {
        if (tanggalDonorTerakhir == null || tanggalDonorTerakhir == "Belum diatur") return false
        return try {
            val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
            val date = sdf.parse(tanggalDonorTerakhir) ?: return false
            hitungSelisihHari(date) < 56
        } catch (e: Exception) {
            false
        }
    }
}
