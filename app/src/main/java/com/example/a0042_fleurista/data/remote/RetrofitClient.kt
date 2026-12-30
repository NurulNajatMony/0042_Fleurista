// file untuk mengatur koneksi HTTP Retrofit, OkHttp, BASE_URL, dan pembaca pesan error JSON
package com.example.a0042_fleurista.data.remote

import android.os.Build
import com.example.a0042_fleurista.BuildConfig
import com.example.a0042_fleurista.data.local.SessionManager
import com.google.gson.Gson
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

// pembuat instance Retrofit tunggal yang dipakai seluruh repository
object RetrofitClient {

    private val gson = Gson()

    // menentukan URL backend otomatis: Emulator tetap pakai 10.0.2.2, HP fisik (lewat USB adb reverse) otomatis pakai 127.0.0.1
    private fun resolveBaseUrl(): String {
        val configured = BuildConfig.BASE_URL
        if (!configured.contains("10.0.2.2")) return configured
        val isEmulator = Build.FINGERPRINT.contains("generic", ignoreCase = true) ||
            Build.MODEL.contains("Emulator", ignoreCase = true) ||
            Build.MODEL.contains("Android SDK built for", ignoreCase = true) ||
            Build.HARDWARE.contains("ranchu", ignoreCase = true) ||
            Build.HARDWARE.contains("goldfish", ignoreCase = true)
        return if (isEmulator) configured else configured.replace("10.0.2.2", "127.0.0.1")
    }

    // membangun layanan API lengkap dengan interceptor JWT, auto-refresh, dan logging
    fun create(sessionManager: SessionManager): FleuristaApiService {
        val baseUrl = resolveBaseUrl()
        // tampilkan log isi request/response di Logcat saat mode DEBUG agar mudah debugging
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        // client khusus untuk memanggil /api/auth/refresh (tanpa authenticator agar tidak rekursif)
        val refreshClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()

        // instance Retrofit khusus untuk refresh token
        val refreshService = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(refreshClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(FleuristaApiService::class.java)

        // client utama dengan header Bearer JWT otomatis dan auto-refresh saat error 401
        val mainClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(AuthHeaderInterceptor(sessionManager))
            .authenticator(TokenAuthenticator(sessionManager) { refreshService })
            .addInterceptor(logging)
            .build()

        // gabungkan baseUrl aktif, OkHttp client utama, dan konverter JSON Gson
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(mainClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(FleuristaApiService::class.java)
    }

    // membaca pesan error (field "message") dari JSON errorBody saat HTTP 400/401/403/404/409
    fun <T> extractErrorMessage(response: Response<T>, fallback: String): String {
        return try {
            val raw = response.errorBody()?.string()
            if (!raw.isNullOrBlank()) {
                val parsed = gson.fromJson(raw, ErrorBody::class.java)
                parsed?.message?.takeIf { it.isNotBlank() } ?: fallback
            } else {
                fallback
            }
        } catch (_: Exception) {
            fallback
        }
    }
}
