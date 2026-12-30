// file layanan penerima notifikasi push real-time dari Firebase Cloud Messaging (FCM)
package com.example.a0042_fleurista.service

import com.example.a0042_fleurista.FleuristaApplication
import com.example.a0042_fleurista.data.remote.FcmTokenRequest
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

// menangani pembaruan token FCM baru dan pesan notifikasi yang masuk
class FleuristaFirebaseMessagingService : FirebaseMessagingService() {

    // scope coroutine di background (Dispatchers.IO) untuk mengirim token baru ke API
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // dipanggil otomatis oleh Firebase jika token perangkat dibuat pertama kali atau diperbarui
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        val app = application as? FleuristaApplication ?: return
        serviceScope.launch {
            try {
                // hanya kirim token ke server jika user memang sedang dalam keadaan login
                val access = app.container.sessionManager.getAccessToken()
                if (access.isNotBlank() && token.isNotBlank()) {
                    app.container.apiService.updateFcmToken(FcmTokenRequest(token))
                }
            } catch (_: Exception) {
                // abaikan error jaringan agar service background tidak crash
            }
        }
    }

    // dipanggil otomatis saat pesan FCM masuk ketika aplikasi sedang terbuka (foreground) atau payload data-only
    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        // baca judul dan isi notifikasi dari blok notification atau fallback ke data payload
        val title = message.notification?.title
            ?: message.data["title"]
            ?: "Fleurista"
        val body = message.notification?.body
            ?: message.data["body"]
            ?: "Ada pembaruan pada pesanan Anda."
        // ambil order_id dari data payload supaya tap notifikasi langsung membuka Detail Pesanan
        val orderId = message.data[NotificationHelper.EXTRA_ORDER_ID]?.toIntOrNull()

        // tampilkan notifikasi popup di status bar perangkat
        NotificationHelper.showOrderNotification(
            context = applicationContext,
            title = title,
            body = body,
            orderId = orderId
        )
    }
}
