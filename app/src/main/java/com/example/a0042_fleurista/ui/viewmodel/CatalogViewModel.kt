// file ViewModel MVVM untuk state daftar kategori, katalog produk, pencarian, dan filter
package com.example.a0042_fleurista.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0042_fleurista.data.repository.CatalogRepository
import com.example.a0042_fleurista.data.repository.ReviewRepository
import com.example.a0042_fleurista.domain.model.Category
import com.example.a0042_fleurista.domain.model.Product
import com.example.a0042_fleurista.domain.model.ProductReview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// menampung seluruh state tampilan untuk layar Katalog, Kategori, dan Detail Produk
data class CatalogUiState(
    val isLoading: Boolean = false,
    val products: List<Product> = emptyList(),
    val categories: List<Category> = emptyList(),
    val productSearch: String = "",
    val selectedCategoryId: Int? = null,
    val categorySearch: String = "",
    val selectedProduct: Product? = null,
    val productReviews: List<ProductReview> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)

// menangani CRUDS 1 (Kategori) dan CRUDS 2 (Produk) beserta pencarian dan filter
class CatalogViewModel(
    private val catalogRepository: CatalogRepository,
    private val reviewRepository: ReviewRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CatalogUiState())
    val uiState: StateFlow<CatalogUiState> = _uiState.asStateFlow()

    // memuat daftar kategori dan daftar produk sekaligus saat halaman Katalog pertama dibuka
    fun loadCatalog() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val catResult = catalogRepository.getCategories()
            val prodResult = catalogRepository.getProducts(
                search = _uiState.value.productSearch,
                categoryId = _uiState.value.selectedCategoryId
            )

            // simpan data yang berhasil dimuat, atau pertahankan data lama jika salah satu request gagal
            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    categories = catResult.getOrElse { state.categories },
                    products = prodResult.getOrElse { state.products },
                    errorMessage = prodResult.exceptionOrNull()?.message
                        ?: catResult.exceptionOrNull()?.message
                )
            }
        }
    }

    // mengubah teks pencarian produk lalu langsung memfilter ulang data dari API
    fun updateProductSearch(query: String) {
        _uiState.update { it.copy(productSearch = query) }
        refreshProducts()
    }

    // memilih chip kategori (null = "Semua") lalu memfilter ulang daftar produk dari API
    fun selectCategoryFilter(categoryId: Int?) {
        _uiState.update { it.copy(selectedCategoryId = categoryId) }
        refreshProducts()
    }

    // memuat ulang daftar produk sesuai kata kunci pencarian dan kategori yang sedang aktif
    fun refreshProducts() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = catalogRepository.getProducts(
                search = _uiState.value.productSearch,
                categoryId = _uiState.value.selectedCategoryId
            )
            result.fold(
                onSuccess = { list ->
                    _uiState.update { it.copy(isLoading = false, products = list) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    // memuat detail satu produk beserta daftar ulasan khusus untuk produk tersebut
    fun loadProductDetail(productId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val prodResult = catalogRepository.getProductById(productId)
            val revResult = reviewRepository.getReviews(productId = productId)
            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    selectedProduct = prodResult.getOrNull(),
                    productReviews = revResult.getOrElse { emptyList() },
                    errorMessage = prodResult.exceptionOrNull()?.message
                )
            }
        }
    }

    // memvalidasi form produk lalu menambah (id == null) atau mengubah (id != null) produk (khusus Admin)
    fun saveProduct(
        id: Int?,
        categoryId: Int,
        name: String,
        description: String,
        priceText: String,
        stockText: String,
        imageUrl: String,
        onDone: () -> Unit
    ) {
        // ubah input string harga & stok menjadi angka secara aman
        val price = priceText.trim().toDoubleOrNull()
        val stock = stockText.trim().toIntOrNull()
        // validasi kolom wajib terisi
        if (categoryId <= 0 || name.isBlank() || description.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Kategori, nama produk, dan deskripsi wajib diisi.") }
            return
        }
        // validasi harga dan stok tidak boleh kosong atau bernilai negatif
        if (price == null || price < 0.0 || stock == null || stock < 0) {
            _uiState.update { it.copy(errorMessage = "Harga dan stok harus berupa angka 0 atau lebih.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = if (id == null) {
                catalogRepository.createProduct(categoryId, name.trim(), description.trim(), price, stock, imageUrl.trim())
            } else {
                catalogRepository.updateProduct(id, categoryId, name.trim(), description.trim(), price, stock, imageUrl.trim())
            }
            result.fold(
                onSuccess = { saved ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            // perbarui selectedProduct jika sedang membuka halaman detail produk yang sama
                            selectedProduct = if (it.selectedProduct?.id == saved.id) saved else it.selectedProduct,
                            successMessage = if (id == null) "Produk berhasil ditambahkan." else "Produk berhasil diperbarui."
                        )
                    }
                    refreshProducts()
                    onDone()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    // menghapus produk berdasarkan ID (jika pernah masuk pesanan, backend menolak dengan 409 Conflict)
    fun deleteProduct(id: Int, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            catalogRepository.deleteProduct(id).fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Produk berhasil dihapus.") }
                    refreshProducts()
                    onDone()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    // memuat daftar kategori dengan kata kunci pencarian untuk halaman Kategori (CRUDS 1)
    fun loadCategories(search: String = _uiState.value.categorySearch) {
        _uiState.update { it.copy(categorySearch = search) }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            catalogRepository.getCategories(search).fold(
                onSuccess = { list ->
                    _uiState.update { it.copy(isLoading = false, categories = list) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    // memvalidasi form kategori lalu menambah atau mengubah kategori (khusus Admin)
    fun saveCategory(id: Int?, name: String, description: String, onDone: () -> Unit) {
        if (name.isBlank() || description.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Nama kategori dan deskripsi wajib diisi.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = if (id == null) {
                catalogRepository.createCategory(name.trim(), description.trim())
            } else {
                catalogRepository.updateCategory(id, name.trim(), description.trim())
            }
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = if (id == null) "Kategori berhasil ditambahkan." else "Kategori berhasil diperbarui."
                        )
                    }
                    loadCategories()
                    onDone()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    // menghapus kategori (backend menolak dengan 409 Conflict bila masih punya produk terkait)
    fun deleteCategory(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            catalogRepository.deleteCategory(id).fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Kategori berhasil dihapus.") }
                    loadCategories()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    // membersihkan pesan Snackbar error & sukses setelah ditampilkan
    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
