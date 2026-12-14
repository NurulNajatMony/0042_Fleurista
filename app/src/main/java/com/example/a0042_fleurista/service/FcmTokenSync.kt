package com.example.a0042_fleurista.service

import android.content.Context
import com.example.a0042_fleurista.data.remote.FcmTokenRequest
import com.example.a0042_fleurista.data.remote.FleuristaApiService
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

object FcmTokenSync {

    suspend fun syncCurrentToken(context: Context, apiService: FleuristaApiService) {
        if (FirebaseApp.getApps(context).isEmpty()) return

        val token = fetchTokenSafely() ?: return
        if (token.isBlank()) return

        try {
            apiService.updateFcmToken(FcmTokenRequest(token))
        } catch (_: Exception) {
        }
    }

    suspend fun clearTokenOnServer(apiService: FleuristaApiService) {
        try {
            apiService.deleteFcmToken()
        } catch (_: Exception) {
        }
    }

    private suspend fun fetchTokenSafely(): String? = suspendCancellableCoroutine { cont ->
        try {
            FirebaseMessaging.getInstance().token
                .addOnSuccessListener { token ->
                    if (cont.isActive) cont.resume(token)
                }
                .addOnFailureListener {
                    if (cont.isActive) cont.resume(null)
                }
        } catch (_: Exception) {
            if (cont.isActive) cont.resume(null)
        }
    }
}
