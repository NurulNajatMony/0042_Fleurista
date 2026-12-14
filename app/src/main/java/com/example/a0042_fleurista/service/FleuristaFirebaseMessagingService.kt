package com.example.a0042_fleurista.service

import com.example.a0042_fleurista.FleuristaApplication
import com.example.a0042_fleurista.data.remote.FcmTokenRequest
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class FleuristaFirebaseMessagingService : FirebaseMessagingService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        val app = application as? FleuristaApplication ?: return
        serviceScope.launch {
            try {
                val access = app.container.sessionManager.getAccessToken()
                if (access.isNotBlank() && token.isNotBlank()) {
                    app.container.apiService.updateFcmToken(FcmTokenRequest(token))
                }
            } catch (_: Exception) {
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title = message.notification?.title
            ?: message.data["title"]
            ?: "Fleurista"
        val body = message.notification?.body
            ?: message.data["body"]
            ?: "Ada pembaruan pada pesanan Anda."
        val orderId = message.data[NotificationHelper.EXTRA_ORDER_ID]?.toIntOrNull()

        NotificationHelper.showOrderNotification(
            context = applicationContext,
            title = title,
            body = body,
            orderId = orderId
        )
    }
}
