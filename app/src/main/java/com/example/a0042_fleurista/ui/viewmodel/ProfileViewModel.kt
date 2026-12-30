// file ViewModel MVVM untuk data profil akun dan pengelolaan buku alamat pengiriman
package com.example.a0042_fleurista.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0042_fleurista.data.repository.AuthRepository
import com.example.a0042_fleurista.data.repository.ProfileRepository
import com.example.a0042_fleurista.domain.model.DeliveryAddress
import com.example.a0042_fleurista.domain.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// menampung state halaman Profil (data akun & daftar alamat CRUDS 4)
data class ProfileUiState(
    val isLoading: Boolean = false,
    val profile: User? = null,
    val addresses: List<DeliveryAddress> = emptyList(),
    val addressSearch: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null
)

// mengelola pembaruan profil user dan CRUDS 4 (Buku Alamat Pengiriman)
class ProfileViewModel(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    // memuat profil terbaru dan daftar alamat pengiriman secara bersamaan saat halaman Profil dibuka
    fun loadProfileAndAddresses() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val profileResult = authRepository.fetchProfile()
            val addrResult = profileRepository.getAddresses(_uiState.value.addressSearch)

            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    profile = profileResult.getOrElse { state.profile },
                    addresses = addrResult.getOrElse { state.addresses },
                    errorMessage = profileResult.exceptionOrNull()?.message
                        ?: addrResult.exceptionOrNull()?.message
                )
            }
        }
    }

    // memfilter daftar alamat pengiriman berdasarkan kata kunci pencarian (label/nama/alamat)
    fun updateAddressSearch(query: String) {
        _uiState.update { it.copy(addressSearch = query) }
        viewModelScope.launch {
            profileRepository.getAddresses(query).fold(
                onSuccess = { list ->
                    _uiState.update { it.copy(addresses = list) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(errorMessage = err.message) }
                }
            )
        }
    }

    // memvalidasi lalu memperbarui nama lengkap dan nomor HP user lewat PUT /api/auth/profile
    fun updateProfile(name: String, phone: String, onDone: () -> Unit) {
        if (name.isBlank() || phone.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Nama lengkap dan nomor telepon wajib diisi.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            authRepository.updateProfile(name.trim(), phone.trim()).fold(
                onSuccess = { updated ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            profile = updated,
                            successMessage = "Profil akun berhasil diperbarui."
                        )
                    }
                    onDone()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    // memvalidasi form lalu menambah (id == null) atau mengubah (id != null) alamat pengiriman
    fun saveAddress(
        id: Int?,
        label: String,
        recipientName: String,
        recipientPhone: String,
        fullAddress: String,
        onDone: () -> Unit
    ) {
        // pastikan keempat kolom alamat pengiriman terisi lengkap
        if (label.isBlank() || recipientName.isBlank() || recipientPhone.isBlank() || fullAddress.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Semua kolom alamat pengiriman wajib diisi.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = if (id == null) {
                profileRepository.createAddress(label.trim(), recipientName.trim(), recipientPhone.trim(), fullAddress.trim())
            } else {
                profileRepository.updateAddress(id, label.trim(), recipientName.trim(), recipientPhone.trim(), fullAddress.trim())
            }
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = if (id == null) "Alamat pengiriman ditambahkan." else "Alamat pengiriman diperbarui."
                        )
                    }
                    loadProfileAndAddresses()
                    onDone()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    // menghapus alamat pengiriman (backend menolak 409 Conflict jika alamat sudah dipakai di pesanan)
    fun deleteAddress(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            profileRepository.deleteAddress(id).fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Alamat berhasil dihapus.") }
                    loadProfileAndAddresses()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    // membersihkan pesan Snackbar error & sukses
    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
