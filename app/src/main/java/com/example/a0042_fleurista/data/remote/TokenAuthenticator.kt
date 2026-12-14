package com.example.a0042_fleurista.data.remote

import com.example.a0042_fleurista.data.local.SessionManager
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class AuthHeaderInterceptor(private val sessionManager: SessionManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val path = original.url.encodedPath
        val isPublicAuth = path.endsWith("/auth/login") ||
            path.endsWith("/auth/register") ||
            path.endsWith("/auth/refresh")

        if (isPublicAuth) {
            return chain.proceed(original)
        }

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

class TokenAuthenticator(
    private val sessionManager: SessionManager,
    private val refreshApiProvider: () -> FleuristaApiService
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseCount(response) >= 2) {
            return null
        }

        val path = response.request.url.encodedPath
        if (path.endsWith("/auth/login") || path.endsWith("/auth/register") || path.endsWith("/auth/refresh")) {
            return null
        }

        synchronized(this) {
            val currentToken = runBlocking { sessionManager.getAccessToken() }
            val requestToken = response.request.header("Authorization")?.removePrefix("Bearer ").orEmpty()

            if (currentToken.isNotBlank() && currentToken != requestToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentToken")
                    .build()
            }

            val refreshToken = runBlocking { sessionManager.getRefreshToken() }
            if (refreshToken.isBlank()) {
                runBlocking { sessionManager.clearSession() }
                return null
            }

            return try {
                val refreshResponse = refreshApiProvider()
                    .refreshTokenSync(RefreshRequest(refreshToken))
                    .execute()

                val body = refreshResponse.body()?.data
                if (refreshResponse.isSuccessful && body != null) {
                    runBlocking {
                        sessionManager.updateTokens(body.accessToken, body.refreshToken)
                    }
                    response.request.newBuilder()
                        .header("Authorization", "Bearer ${body.accessToken}")
                        .build()
                } else {
                    runBlocking { sessionManager.clearSession() }
                    null
                }
            } catch (_: Exception) {
                null
            }
        }
    }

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
