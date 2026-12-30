// file ViewModel MVVM untuk daftar ulasan produk, filter bintang, dan kirim/edit/hapus ulasan
package com.example.a0042_fleurista.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0042_fleurista.data.repository.CatalogRepository
import com.example.a0042_fleurista.data.repository.ReviewRepository
import com.example.a0042_fleurista.domain.model.Product
import com.example.a0042_fleurista.domain.model.ProductReview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// menampung state layar Ulasan (daftar ulasan, daftar produk pilihan, pencarian, dan filter bintang)
data class ReviewUiState(
    val isLoading: Boolean = false,
    val reviews: List<ProductReview> = emptyList(),
    val products: List<Product> = emptyList(),
    val searchQuery: String = "",
    val selectedRating: Int? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

// mengelola CRUDS 5 (Ulasan & Rating Produk) termasuk moderasi hapus oleh Admin
class ReviewViewModel(
    private val reviewRepository: ReviewRepository,
    private val catalogRepository: CatalogRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReviewUiState())
    val uiState: StateFlow<ReviewUiState> = _uiState.asStateFlow()

    // memuat daftar ulasan dan daftar produk (agar pelanggan bisa memilih produk di form ulasan baru)
    fun loadReviewsAndProducts() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val revResult = reviewRepository.getReviews(
                search = _uiState.value.searchQuery,
                rating = _uiState.value.selectedRating
            )
            val prodResult = catalogRepository.getProducts()

            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    reviews = revResult.getOrElse { state.reviews },
                    products = prodResult.getOrElse { state.products },
                    errorMessage = revResult.exceptionOrNull()?.message
                )
            }
        }
    }

    // mengubah kata kunci pencarian ulasan lalu memuat ulang daftar dari API
    fun updateSearch(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        refreshReviews()
    }

    // memilih chip filter bintang (null = Semua, 1..5 = bintang tertentu) lalu muat ulang daftar
    fun selectRatingFilter(rating: Int?) {
        _uiState.update { it.copy(selectedRating = rating) }
        refreshReviews()
    }

    // memuat ulang daftar ulasan dari GET /api/reviews sesuai filter pencarian & bintang aktif
    fun refreshReviews() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            reviewRepository.getReviews(
                search = _uiState.value.searchQuery,
                rating = _uiState.value.selectedRating
            ).fold(
                onSuccess = { list ->
                    _uiState.update { it.copy(isLoading = false, reviews = list) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    // memvalidasi input lalu mengirim ulasan baru (id == null) atau mengubah ulasan sendiri (id != null)
    fun saveReview(
        id: Int?,
        productId: Int,
        rating: Int,
        comment: String,
        onDone: () -> Unit
    ) {
        // saat membuat ulasan baru, produk wajib dipilih
        if (id == null && productId <= 0) {
            _uiState.update { it.copy(errorMessage = "Silakan pilih produk yang ingin diulas.") }
            return
        }
        // rating harus berada dalam rentang 1 sampai 5 bintang
        if (rating !in 1..5) {
            _uiState.update { it.copy(errorMessage = "Pilih rating bintang antara 1 sampai 5.") }
            return
        }
        // komentar tidak boleh kosong
        if (comment.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Komentar ulasan tidak boleh kosong.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = if (id == null) {
                reviewRepository.createReview(productId, rating, comment.trim())
            } else {
                reviewRepository.updateReview(id, rating, comment.trim())
            }
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = if (id == null) "Ulasan produk berhasil dikirim." else "Ulasan produk diperbarui."
                        )
                    }
                    refreshReviews()
                    onDone()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    // menghapus ulasan (pemilik ulasan atau Admin untuk moderasi)
    fun deleteReview(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            reviewRepository.deleteReview(id).fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Ulasan berhasil dihapus.") }
                    refreshReviews()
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
