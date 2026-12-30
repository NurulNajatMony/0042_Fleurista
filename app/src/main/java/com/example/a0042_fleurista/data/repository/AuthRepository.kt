// file penghubung ViewModel ke API autentikasi, profil, DataStore sesi, dan token FCM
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

// menangani register, login JWT, update profil, logout, dan sinkronisasi token FCM
class AuthRepository(
    private val context: Context,
    private val apiService: FleuristaApiService,
    private val sessionManager: SessionManager
) {
    // aliran data sesi user yang selalu diamati UI untuk cek status login & role
    val sessionFlow: Flow<UserSession> = sessionManager.sessionFlow

    // mendaftarkan akun pelanggan baru lewat POST /api/auth/register
    suspend fun register(name: String, email: String, phone: String, password: String): Result<User> {
        return try {
            val response = apiService.register(RegisterRequest(name, email, password, phone))
            val data = response.body()?.data
            // jika HTTP 2xx dan data user diterima, ubah DTO ke model domain User
            if (response.isSuccessful && data != null) {
                Result.success(data.toDomain())
            } else {
                // ambil pesan error spesifik dari backend (misal 409 email sudah terdaftar)
                Result.failure(Exception(RetrofitClient.extractErrorMessage(response, "Registrasi gagal.")))
            }
        } catch (e: Exception) {
            // tangani kondisi offline atau server backend belum dijalankan
            Result.failure(Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "periksa koneksi"}"))
        }
    }

    // memverifikasi kredensial login lewat POST /api/auth/login lalu simpan JWT & sinkronkan token FCM
    suspend fun login(email: String, password: String): Result<User> {
        return try {
            val response = apiService.login(LoginRequest(email, password))
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                val user = data.user.toDomain()
                // simpan accessToken, refreshToken, dan profil user ke DataStore lokal
                sessionManager.saveSession(data.accessToken, data.refreshToken, user)
                // langsung kirim token FCM HP ini ke backend agar notifikasi real-time aktif
                FcmTokenSync.syncCurrentToken(context, apiService)
                Result.success(user)
            } else {
                Result.failure(Exception(RetrofitClient.extractErrorMessage(response, "Email atau password tidak sesuai.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "periksa koneksi"}"))
        }
    }

    // dipanggil saat aplikasi baru dibuka: jika masih ada sesi login, perbarui token FCM ke server
    suspend fun syncFcmTokenIfLoggedIn() {
        if (sessionManager.getAccessToken().isNotBlank()) {
            FcmTokenSync.syncCurrentToken(context, apiService)
        }
    }

    // mengambil data profil terbaru dari GET /api/auth/profile dan menyinkronkannya ke DataStore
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

    // mengirim perubahan nama & nomor HP ke PUT /api/auth/profile lalu update sesi lokal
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

    // keluar dari aplikasi: hapus token FCM & refresh token di server lalu bersihkan DataStore lokal
    suspend fun logout(): Result<Unit> {
        return try {
            // hapus token FCM di server supaya perangkat tidak lagi menerima push notif
            FcmTokenSync.clearTokenOnServer(apiService)
            try {
                // panggil POST /api/auth/logout untuk mencabut refresh_token di MySQL
                apiService.logout()
            } catch (_: Exception) {
                // abaikan error jaringan saat logout agar sesi lokal tetap bisa dihapus
            }
            sessionManager.clearSession()
            Result.success(Unit)
        } catch (e: Exception) {
            // pastikan sesi lokal selalu terhapus walau terjadi exception
            sessionManager.clearSession()
            Result.success(Unit)
        }
    }
}
