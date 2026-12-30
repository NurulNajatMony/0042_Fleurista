// file penyedia dependensi tunggal (SessionManager, Retrofit, dan 5 Repository) untuk seluruh layar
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

// menampung instance bersama (manual dependency injection) agar tidak dibuat ulang di setiap halaman
class AppContainer(context: Context) {
    // pakai applicationContext agar tidak terjadi memory leak terhadap Activity
    private val appContext = context.applicationContext

    // lapisan penyimpanan lokal (DataStore untuk JWT & Java File API untuk nota .txt)
    val sessionManager: SessionManager = SessionManager(appContext)
    val receiptFileManager: ReceiptFileManager = ReceiptFileManager(appContext)

    // klien HTTP Retrofit lengkap dengan JWT Interceptor & auto-refresh TokenAuthenticator
    val apiService: FleuristaApiService = RetrofitClient.create(sessionManager)

    // 5 Repository sesuai modul fungsional aplikasi Fleurista
    val authRepository: AuthRepository = AuthRepository(appContext, apiService, sessionManager)
    val catalogRepository: CatalogRepository = CatalogRepository(apiService)
    val orderRepository: OrderRepository = OrderRepository(apiService, receiptFileManager)
    val profileRepository: ProfileRepository = ProfileRepository(apiService)
    val reviewRepository: ReviewRepository = ReviewRepository(apiService)
}
