package com.example.a0042_fleurista

import android.content.Context
import com.example.a0042_fleurista.data.local.ReceiptFileManager
import com.example.a0042_fleurista.data.local.SessionManager
import com.example.a0042_fleurista.data.remote.FleuristaApiService
import com.example.a0042_fleurista.data.remote.RetrofitClient
import com.example.a0042_fleurista.data.repository.AuthRepository
import com.example.a0042_fleurista.data.repository.CatalogRepository
import com.example.a0042_fleurista.data.repository.OrderRepository
import com.example.a0042_fleurista.data.repository.ProfileRepository
import com.example.a0042_fleurista.data.repository.ReviewRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val sessionManager: SessionManager = SessionManager(appContext)
    val receiptFileManager: ReceiptFileManager = ReceiptFileManager(appContext)
    val apiService: FleuristaApiService = RetrofitClient.create(sessionManager)

    val authRepository: AuthRepository = AuthRepository(appContext, apiService, sessionManager)
    val catalogRepository: CatalogRepository = CatalogRepository(apiService)
    val orderRepository: OrderRepository = OrderRepository(apiService, receiptFileManager)
    val profileRepository: ProfileRepository = ProfileRepository(apiService)
    val reviewRepository: ReviewRepository = ReviewRepository(apiService)
}
