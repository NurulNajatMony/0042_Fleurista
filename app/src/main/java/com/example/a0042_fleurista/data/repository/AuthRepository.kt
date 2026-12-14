package com.example.a0042_fleurista.data.repository

import android.content.Context
import com.example.a0042_fleurista.data.local.SessionManager
import com.example.a0042_fleurista.data.local.UserSession
import com.example.a0042_fleurista.data.remote.FleuristaApiService
import com.example.a0042_fleurista.data.remote.LoginRequest
import com.example.a0042_fleurista.data.remote.RegisterRequest
import com.example.a0042_fleurista.data.remote.RetrofitClient
import com.example.a0042_fleurista.data.remote.UpdateProfileRequest
import com.example.a0042_fleurista.domain.model.User
import com.example.a0042_fleurista.service.FcmTokenSync
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val context: Context,
    private val apiService: FleuristaApiService,
    private val sessionManager: SessionManager
) {
    val sessionFlow: Flow<UserSession> = sessionManager.sessionFlow

    suspend fun register(name: String, email: String, phone: String, password: String): Result<User> {
        return try {
            val response = apiService.register(RegisterRequest(name, email, password, phone))
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data.toDomain())
            } else {
                Result.failure(Exception(RetrofitClient.extractErrorMessage(response, "Registrasi gagal.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "periksa koneksi"}"))
        }
    }

    suspend fun login(email: String, password: String): Result<User> {
        return try {
            val response = apiService.login(LoginRequest(email, password))
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                val user = data.user.toDomain()
                sessionManager.saveSession(data.accessToken, data.refreshToken, user)
                FcmTokenSync.syncCurrentToken(context, apiService)
                Result.success(user)
            } else {
                Result.failure(Exception(RetrofitClient.extractErrorMessage(response, "Email atau password tidak sesuai.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "periksa koneksi"}"))
        }
    }

    suspend fun syncFcmTokenIfLoggedIn() {
        if (sessionManager.getAccessToken().isNotBlank()) {
            FcmTokenSync.syncCurrentToken(context, apiService)
        }
    }

    suspend fun fetchProfile(): Result<User> {
        return try {
            val response = apiService.getProfile()
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                val user = data.toDomain()
                sessionManager.updateUser(user)
                Result.success(user)
            } else {
                Result.failure(Exception(RetrofitClient.extractErrorMessage(response, "Gagal memuat profil.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat profil: ${e.localizedMessage ?: "error jaringan"}"))
        }
    }

    suspend fun updateProfile(name: String, phone: String): Result<User> {
        return try {
            val response = apiService.updateProfile(UpdateProfileRequest(name, phone))
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                val user = data.toDomain()
                sessionManager.updateUser(user)
                Result.success(user)
            } else {
                Result.failure(Exception(RetrofitClient.extractErrorMessage(response, "Gagal memperbarui profil.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memperbarui profil: ${e.localizedMessage ?: "error jaringan"}"))
        }
    }

    suspend fun logout(): Result<Unit> {
        return try {
            FcmTokenSync.clearTokenOnServer(apiService)
            try {
                apiService.logout()
            } catch (_: Exception) {
            }
            sessionManager.clearSession()
            Result.success(Unit)
        } catch (e: Exception) {
            sessionManager.clearSession()
            Result.success(Unit)
        }
    }
}
