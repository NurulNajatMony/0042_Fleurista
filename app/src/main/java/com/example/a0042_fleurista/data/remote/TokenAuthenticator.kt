// file untuk menempelkan header Bearer JWT dan memperbarui token otomatis saat server balas 401
package com.example.a0042_fleurista.data.remote

import com.example.a0042_fleurista.data.local.SessionManager
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

// interceptor OkHttp: berjalan sebelum setiap request HTTP dikirim ke backend
class AuthHeaderInterceptor(private val sessionManager: SessionManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val path = original.url.encodedPath

        // cek apakah endpoint ini publik (login, register, refresh) yang tidak butuh Bearer token
        val isPublicAuth = path.endsWith("/auth/login") ||
            path.endsWith("/auth/register") ||
            path.endsWith("/auth/refresh")

        // jika endpoint publik, langsung kirim request apa adanya tanpa header Authorization
        if (isPublicAuth) {
            return chain.proceed(original)
        }

        // ambil access token terbaru dari DataStore lalu tempelkan ke header Authorization
        val token = runBlocking { sessionManager.getAccessToken() }
        val request = if (token.isNotBlank()) {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            original
        }
        return chain.proceed(request)
    }
}

// authenticator OkHttp: otomatis jalan jika server mengembalikan 401 Unauthorized (token kedaluwarsa)
class TokenAuthenticator(
    private val sessionManager: SessionManager,
    private val refreshApiProvider: () -> FleuristaApiService
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        // batasi percobaan refresh maksimal 2 kali agar tidak terjadi infinite loop
        if (responseCount(response) >= 2) {
            return null
        }

        // jangan lakukan auto-refresh jika yang error 401 adalah endpoint login, register, atau refresh sendiri
        val path = response.request.url.encodedPath
        if (path.endsWith("/auth/login") || path.endsWith("/auth/register") || path.endsWith("/auth/refresh")) {
            return null
        }

        // kunci thread (synchronized) agar jika ada banyak request 401 bersamaan, refresh hanya jalan 1 kali
        synchronized(this) {
            val currentToken = runBlocking { sessionManager.getAccessToken() }
            val requestToken = response.request.header("Authorization")?.removePrefix("Bearer ").orEmpty()

            // jika token di DataStore sudah lebih baru (sudah di-refresh request lain), langsung pakai ulang
            if (currentToken.isNotBlank() && currentToken != requestToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentToken")
                    .build()
            }

            // ambil refresh token dari DataStore; jika kosong, hapus sesi agar user diarahkan login ulang
            val refreshToken = runBlocking { sessionManager.getRefreshToken() }
            if (refreshToken.isBlank()) {
                runBlocking { sessionManager.clearSession() }
                return null
            }

            return try {
                // panggil endpoint POST /api/auth/refresh secara sinkron untuk minta pasangan token baru
                val refreshResponse = refreshApiProvider()
                    .refreshTokenSync(RefreshRequest(refreshToken))
                    .execute()

                val body = refreshResponse.body()?.data
                if (refreshResponse.isSuccessful && body != null) {
                    // simpan access_token dan refresh_token baru ke DataStore lalu ulangi request yang tadi gagal
                    runBlocking {
                        sessionManager.updateTokens(body.accessToken, body.refreshToken)
                    }
                    response.request.newBuilder()
                        .header("Authorization", "Bearer ${body.accessToken}")
                        .build()
                } else {
                    // jika refresh token juga ditolak/expired, hapus sesi supaya aplikasi kembali ke halaman Login
                    runBlocking { sessionManager.clearSession() }
                    null
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    // menghitung sudah berapa kali request yang sama diulang secara beruntun
    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
