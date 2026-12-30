// file untuk mengambil token FCM perangkat dan mengirim/menghapusnya di server backend
package com.example.a0042_fleurista.service

import android.content.Context
import android.util.Log
import com.example.a0042_fleurista.data.remote.FcmTokenRequest
import com.example.a0042_fleurista.data.remote.FleuristaApiService
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

// menyinkronkan token FCM saat login dan menghapusnya saat logout
object FcmTokenSync {

    // mengambil token FCM aktif dari Firebase lalu menyimpannya ke server lewat PUT /api/auth/fcm-token
    suspend fun syncCurrentToken(context: Context, apiService: FleuristaApiService) {
        // jika FirebaseApp belum terinisialisasi otomatis, coba inisialisasi manual sekali
        if (FirebaseApp.getApps(context).isEmpty()) {
            try {
                FirebaseApp.initializeApp(context)
            } catch (e: Exception) {
                Log.w("FleuristaFCM", "Firebase belum siap: ${e.message}")
                return
            }
        }
        if (FirebaseApp.getApps(context).isEmpty()) return

        // ambil token FCM secara aman (kembalikan null jika gagal)
        val token = fetchTokenSafely()
        if (token.isNullOrBlank()) {
            Log.w("FleuristaFCM", "Token FCM kosong / gagal diambil dari FirebaseMessaging")
            return
        }

        try {
            // kirim token FCM perangkat ke database MySQL backend
            val resp = apiService.updateFcmToken(FcmTokenRequest(token))
            Log.d("FleuristaFCM", "Sinkronisasi token FCM ke server: HTTP ${resp.code()}")
        } catch (e: Exception) {
            // sesuai FR-NOTIF-05: gagal sinkronisasi FCM tidak boleh mengganggu alur login utama
            Log.w("FleuristaFCM", "Gagal kirim token FCM ke server: ${e.message}")
        }
    }

    // menghapus token FCM di server lewat DELETE /api/auth/fcm-token ketika user logout
    suspend fun clearTokenOnServer(apiService: FleuristaApiService) {
        try {
            apiService.deleteFcmToken()
        } catch (_: Exception) {
            // abaikan error jaringan saat logout agar proses keluar tetap berjalan lancar
        }
    }

    // mengubah callback Task FirebaseMessaging menjadi fungsi suspend Coroutine
    private suspend fun fetchTokenSafely(): String? = suspendCancellableCoroutine { cont ->
        try {
            FirebaseMessaging.getInstance().token
                .addOnSuccessListener { token ->
                    // lanjutkan coroutine dengan nilai token jika coroutine masih aktif
                    if (cont.isActive) cont.resume(token)
                }
                .addOnFailureListener { err ->
                    Log.w("FleuristaFCM", "Gagal ambil token FCM: ${err.message}")
                    // kembalikan null jika Firebase gagal mengeluarkan token
                    if (cont.isActive) cont.resume(null)
                }
        } catch (_: Exception) {
            if (cont.isActive) cont.resume(null)
        }
    }
}
