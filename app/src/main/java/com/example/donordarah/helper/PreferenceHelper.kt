package com.example.donordarah.helper

import android.content.Context
import android.content.SharedPreferences

object PreferenceHelper {
    private const val PREF_NAME = "DonorDarahPrefs"
    private const val KEY_TOKEN = "fcm_token"
    private const val KEY_TANGGAL_DONOR = "tanggal_donor_terakhir"
    private const val KEY_PERAN = "peran"
    private const val KEY_RESPON_PREFIX = "respon_"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun saveToken(context: Context, token: String) {
        getPrefs(context).edit().putString(KEY_TOKEN, token).apply()
    }

    fun getToken(context: Context): String? {
        return getPrefs(context).getString(KEY_TOKEN, null)
    }

    fun saveTanggalDonorTerakhir(context: Context, tanggal: String) {
        getPrefs(context).edit().putString(KEY_TANGGAL_DONOR, tanggal).apply()
    }

    fun getTanggalDonorTerakhir(context: Context): String? {
        return getPrefs(context).getString(KEY_TANGGAL_DONOR, "Belum diatur")
    }

    fun savePeran(context: Context, peran: String) {
        getPrefs(context).edit().putString(KEY_PERAN, peran).apply()
    }

    fun getPeran(context: Context): String? {
        return getPrefs(context).getString(KEY_PERAN, null)
    }

    fun saveResponPermintaan(context: Context, permintaanId: String, respon: String) {
        getPrefs(context).edit().putString(KEY_RESPON_PREFIX + permintaanId, respon).apply()
    }

    fun getResponPermintaan(context: Context, permintaanId: String): String? {
        return getPrefs(context).getString(KEY_RESPON_PREFIX + permintaanId, null)
    }

    fun clear(context: Context) {
        getPrefs(context).edit().clear().apply()
    }
}
