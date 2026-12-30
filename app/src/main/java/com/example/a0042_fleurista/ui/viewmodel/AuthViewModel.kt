// file ViewModel MVVM untuk validasi form login/register, sesi JWT, dan logout
package com.example.a0042_fleurista.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0042_fleurista.data.local.UserSession
import com.example.a0042_fleurista.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// menampung kondisi UI layar Login & Register (loading, pesan error, pesan sukses)
data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

// mengelola logika autentikasi dan mengekspos StateFlow sesi login ke FleuristaNavGraph
class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

    // pola regex sederhana untuk memastikan format email memiliki "@" dan domain
    private val emailRegex = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

    // aliran status sesi login (null saat awal memuat DataStore, lalu UserSession aktif/kosong)
    val session: StateFlow<UserSession?> = authRepository.sessionFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // state internal yang hanya bisa diubah ViewModel, dibaca secara read-only oleh layar Compose
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    // memvalidasi input email & password lalu memanggil API login di background thread
    fun login(email: String, password: String) {
        val cleanEmail = email.trim()
        // validasi kolom tidak boleh kosong
        if (cleanEmail.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Email dan password wajib diisi.") }
            return
        }
        // validasi format email sebelum mengirim request ke server
        if (!emailRegex.matches(cleanEmail)) {
            _uiState.update { it.copy(errorMessage = "Format alamat email tidak valid.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            val result = authRepository.login(cleanEmail, password)
            result.fold(
                onSuccess = {
                    // jika berhasil, sessionFlow otomatis ter-update dan NavGraph pindah ke Katalog
                    _uiState.update { it.copy(isLoading = false, errorMessage = null) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message ?: "Login gagal.") }
                }
            )
        }
    }

    // memvalidasi form pendaftaran pelanggan baru lalu memanggil POST /api/auth/register
    fun register(name: String, email: String, phone: String, password: String, onSuccess: () -> Unit) {
        val cleanName = name.trim()
        val cleanEmail = email.trim()
        val cleanPhone = phone.trim()

        // pastikan seluruh input wajib terisi
        if (cleanName.isBlank() || cleanEmail.isBlank() || cleanPhone.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Semua kolom pendaftaran wajib diisi.") }
            return
        }
        // pastikan format email benar
        if (!emailRegex.matches(cleanEmail)) {
            _uiState.update { it.copy(errorMessage = "Format alamat email tidak valid.") }
            return
        }
        // aturan keamanan minimal panjang password 6 karakter sesuai SRS
        if (password.length < 6) {
            _uiState.update { it.copy(errorMessage = "Password minimal harus 6 karakter.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            val result = authRepository.register(cleanName, cleanEmail, cleanPhone, password)
            result.fold(
                onSuccess = {
                    // tampilkan pesan sukses lalu arahkan kembali ke halaman Login
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Registrasi berhasil! Silakan masuk dengan akun baru Anda."
                        )
                    }
                    onSuccess()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message ?: "Registrasi gagal.") }
                }
            )
        }
    }

    // menyinkronkan token FCM perangkat ke server jika user sudah login
    fun syncFcmToken() {
        viewModelScope.launch {
            authRepository.syncFcmTokenIfLoggedIn()
        }
    }

    // menjalankan proses logout (hapus FCM token + refresh token di server + hapus sesi lokal)
    fun logout() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            authRepository.logout()
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    // menghapus pesan error/sukses setelah ditampilkan di Snackbar agar tidak muncul berulang
    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
