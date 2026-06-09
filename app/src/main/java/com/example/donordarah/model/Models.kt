package com.example.donordarah.model

import com.google.firebase.Timestamp

data class User(
    val userId: String = "",
    val nama: String = "",
    val kontak: String = "",
    val peran: String = "",          // "pendonor" | "resipien"
    val golonganDarah: String = "",
    val lokasi: String = "",
    val statusAktif: Boolean = false,
    val fcmToken: String = "",
    val createdAt: Timestamp? = null
)

data class StokDarah(
    val golongan: String = "",
    val jumlah: Int = 0
)

data class PermintaanDarah(
    val id: String = "",
    val resipienId: String = "",
    val namaResipien: String = "",
    val golonganDarah: String = "",
    val lokasi: String = "",
    val urgensi: String = "",        // "normal" | "mendesak" | "kritis"
    val status: String = "",         // "aktif" | "selesai" | "dibatalkan"
    val createdAt: Timestamp? = null
)

data class ResponDonor(
    val id: String = "",
    val permintaanId: String = "",
    val pendonorId: String = "",
    val namaPendonor: String = "",
    val kontak: String = "",
    val statusRespon: String = "",   // "bisa" | "tidak_bisa"
    val createdAt: Timestamp? = null
)

data class KonfirmasiDonor(
    val id: String = "",
    val permintaanId: String = "",
    val resipienId: String = "",
    val namaResipien: String = "",
    val golonganDarah: String = "",
    val status: String = "Selesai Verified",
    val createdAt: Timestamp? = null
)
