package com.example.donordarah.helper

import com.example.donordarah.model.PermintaanDarah
import com.example.donordarah.model.ResponDonor
import com.example.donordarah.model.StokDarah
import com.example.donordarah.model.User
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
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
        } catch (e: Exception) {
            null
        }
    }

    suspend fun updateStatusAktif(userId: String, status: Boolean) {
        db.collection("users").document(userId).update("statusAktif", status).await()
    }

    suspend fun updateFcmToken(userId: String, token: String) {
        db.collection("users").document(userId).update("fcmToken", token).await()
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
            .whereEqualTo("status", "aktif")
            .limit(1)
            .get().await()
        return snapshot.documents.firstOrNull()?.toObject(PermintaanDarah::class.java)
    }

    suspend fun getRiwayatPermintaan(resipienId: String): List<PermintaanDarah> {
        val snapshot = db.collection("permintaanDarah")
            .whereEqualTo("resipienId", resipienId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get().await()
        return snapshot.documents.mapNotNull { it.toObject(PermintaanDarah::class.java) }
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
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get().await()
        return snapshot.documents.mapNotNull { it.toObject(ResponDonor::class.java) }
    }

    suspend fun sudahMerespon(permintaanId: String, pendonorId: String): Boolean {
        val snapshot = db.collection("responDonor")
            .whereEqualTo("permintaanId", permintaanId)
            .whereEqualTo("pendonorId", pendonorId)
            .limit(1)
            .get().await()
        return !snapshot.isEmpty
    }
}
