package com.example.donordarah.helper

import com.example.donordarah.model.KonfirmasiDonor
import com.example.donordarah.model.PermintaanDarah
import com.example.donordarah.model.ResponDonor
import com.example.donordarah.model.StokDarah
import com.example.donordarah.model.User
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

object FirestoreHelper {
    private val db: FirebaseFirestore get() = FirebaseFirestore.getInstance()

    // USER
    suspend fun saveUser(user: User) {
        db.collection("users").document(user.userId).set(user).await()
    }

    suspend fun getUser(userId: String): User? {
        return try {
            val snapshot = db.collection("users").document(userId).get().await()
            snapshot.toObject(User::class.java)
        } catch (_: Exception) {
            null
        }
    }

    suspend fun updateStatusAktif(userId: String, status: Boolean) {
        db.collection("users").document(userId).update("statusAktif", status).await()
    }

    suspend fun updateFcmToken(userId: String, token: String) {
        db.collection("users").document(userId).update("fcmToken", token).await()
    }

    suspend fun getTokensForDonor(golonganDarah: String): List<String> {
        return try {
            val snapshot = db.collection("users")
                .whereEqualTo("peran", "pendonor")
                .whereEqualTo("golonganDarah", golonganDarah)
                .whereEqualTo("statusAktif", true) // "status_siap" disesuaikan ke field statusAktif
                .get().await()
            snapshot.documents.mapNotNull { it.getString("fcmToken") }
                .filter { it.isNotEmpty() }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun updateUser(user: User) {
        db.collection("users").document(user.userId).set(user).await()
    }

    // STOK DARAH
    fun listenStokDarah(onUpdate: (List<StokDarah>) -> Unit) {
        db.collection("stokDarah").addSnapshotListener { snapshot, _ ->
            val stokList = snapshot?.documents?.mapNotNull { it.toObject(StokDarah::class.java) } ?: emptyList()
            onUpdate(stokList)
        }
    }

    // PERMINTAAN DARAH
    suspend fun buatPermintaan(permintaan: PermintaanDarah) {
        val docRef = db.collection("permintaanDarah").document()
        val newPermintaan = permintaan.copy(id = docRef.id)
        docRef.set(newPermintaan).await()
    }

    suspend fun getPermintaanAktifResipien(resipienId: String): PermintaanDarah? {
        val snapshot = db.collection("permintaanDarah")
            .whereEqualTo("resipienId", resipienId)
            .whereEqualTo("status", "aktif") // Sesuaikan jika di DB pakai "Mencari Pendonor"
            .limit(1)
            .get().await()
        return snapshot.documents.firstOrNull()?.toObject(PermintaanDarah::class.java)
    }

    suspend fun getPermintaanById(id: String): PermintaanDarah? {
        return try {
            val snapshot = db.collection("permintaanDarah").document(id).get().await()
            snapshot.toObject(PermintaanDarah::class.java)
        } catch (_: Exception) {
            null
        }
    }

    suspend fun getRiwayatPermintaan(resipienId: String): List<PermintaanDarah> {
        val snapshot = db.collection("permintaanDarah")
            .whereEqualTo("resipienId", resipienId)
            .get().await()
        return snapshot.documents.mapNotNull { it.toObject(PermintaanDarah::class.java) }
            .sortedByDescending { it.createdAt }
    }

    suspend fun updateStatusPermintaan(permintaanId: String, status: String) {
        db.collection("permintaanDarah").document(permintaanId).update("status", status).await()
    }

    fun listenPermintaanMasuk(golonganDarah: String, onUpdate: (List<PermintaanDarah>) -> Unit) {
        db.collection("permintaanDarah")
            .whereEqualTo("golonganDarah", golonganDarah)
            .whereEqualTo("status", "aktif")
            .addSnapshotListener { snapshot, _ ->
                val list = snapshot?.documents?.mapNotNull { it.toObject(PermintaanDarah::class.java) } ?: emptyList()
                onUpdate(list)
            }
    }

    // RESPON DONOR
    suspend fun kirimRespon(respon: ResponDonor) {
        val docRef = db.collection("responDonor").document()
        val newRespon = respon.copy(id = docRef.id)
        docRef.set(newRespon).await()
    }

    suspend fun getResponByPermintaan(permintaanId: String): List<ResponDonor> {
        val snapshot = db.collection("responDonor")
            .whereEqualTo("permintaanId", permintaanId)
            .get().await()
        return snapshot.documents.mapNotNull { it.toObject(ResponDonor::class.java) }
    }

    suspend fun getRiwayatDonor(pendonorId: String): List<ResponDonor> {
        val snapshot = db.collection("responDonor")
            .whereEqualTo("pendonorId", pendonorId)
            .get().await()
        return snapshot.documents.mapNotNull { it.toObject(ResponDonor::class.java) }
            .sortedByDescending { it.createdAt }
    }

    suspend fun sudahMerespon(permintaanId: String, pendonorId: String): Boolean {
        val snapshot = db.collection("responDonor")
            .whereEqualTo("permintaanId", permintaanId)
            .whereEqualTo("pendonorId", pendonorId)
            .limit(1)
            .get().await()
        return !snapshot.isEmpty
    }

    // KONFIRMASI DONOR
    suspend fun kirimKonfirmasiDonor(konfirmasi: KonfirmasiDonor) {
        val docRef = db.collection("konfirmasi_donor").document()
        val data = konfirmasi.copy(id = docRef.id)
        docRef.set(data).await()
    }
}
