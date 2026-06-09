package com.example.donordarah.helper

import android.util.Log
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

object FcmHelper {
    // PENTING: Untuk Client-to-Client, kita menggunakan FCM Legacy API.
    // Server Key biasanya sangat panjang dan dimulai dengan "AAAA..."
    private const val SERVER_KEY = "BMcV0qXt_6SZ248Z6KcWgQmE4Vs4eSPQ7uR5mLUFVsRs61SjHX-HGgqwJc5x12jkgxnQ79cEdVCOZh7y-CkpyF4" 
    private const val FCM_URL = "https://fcm.googleapis.com/fcm/send"
    
    private val client = OkHttpClient()

    /**
     * Mengirim notifikasi ke daftar token menggunakan FCM Legacy HTTP API.
     */
    fun kirimNotifikasiKeTokens(
        tokens: List<String>,
        title: String,
        body: String,
        dataPayload: Map<String, String>
    ) {
        Log.d("FCM_DEBUG", "Mencoba mengirim ke ${tokens.size} token.")
        if (tokens.isEmpty()) {
            Log.e("FCM_DEBUG", "ABORT: Daftar token kosong. Tidak ada pendonor aktif yang ditemukan.")
            return
        }

        try {
            val jsonRoot = JSONObject()
            
            // Multicast
            val jsonTokens = JSONArray()
            tokens.forEach { jsonTokens.put(it) }
            jsonRoot.put("registration_ids", jsonTokens)

            // Objek "notification" (Visual Background)
            val jsonNotification = JSONObject()
            jsonNotification.put("title", title)
            jsonNotification.put("body", body)
            jsonNotification.put("sound", "default")
            jsonNotification.put("priority", "high")
            jsonRoot.put("notification", jsonNotification)

            // Objek "data" (Parsing Foreground/Background)
            val jsonData = JSONObject()
            dataPayload.forEach { (key, value) -> jsonData.put(key, value) }
            jsonRoot.put("data", jsonData)

            val requestBody = jsonRoot.toString().toRequestBody("application/json; charset=utf-8".toMediaType())

            val request = Request.Builder()
                .url(FCM_URL)
                .addHeader("Authorization", "key=$SERVER_KEY")
                .post(requestBody)
                .build()

            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    Log.e("FCM_DEBUG", "NETWORK ERROR: ${e.message}")
                }

                override fun onResponse(call: Call, response: Response) {
                    val responseData = response.body?.string()
                    if (response.isSuccessful) {
                        Log.d("FCM_DEBUG", "SUCCESS: Respon Firebase: $responseData")
                    } else {
                        Log.e("FCM_DEBUG", "FCM ERROR: Kode ${response.code}, Pesan: $responseData")
                        if (response.code == 401) {
                            Log.e("FCM_DEBUG", "TIP: Server Key Anda mungkin tidak valid. Key yang benar dimulai dengan 'AAAA...'")
                        }
                    }
                }
            })

        } catch (e: Exception) {
            Log.e("FCM", "Error menyusun JSON: ${e.message}")
        }
    }
}
