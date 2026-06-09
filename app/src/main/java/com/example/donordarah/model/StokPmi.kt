package com.example.donordarah.model

data class StokPmi(
    val golongan: String = "",
    val jumlah: Long = 0L // Menggunakan Long agar sinkron dengan int64 Firestore
)
