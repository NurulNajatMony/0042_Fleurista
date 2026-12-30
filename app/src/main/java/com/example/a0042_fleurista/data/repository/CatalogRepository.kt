// file penghubung ViewModel ke endpoint REST API kategori dan katalog produk (CRUDS 1 & 2)
package com.example.a0042_fleurista.data.repository

import com.example.a0042_fleurista.data.remote.CategoryRequest
import com.example.a0042_fleurista.data.remote.FleuristaApiService
import com.example.a0042_fleurista.data.remote.ProductRequest
import com.example.a0042_fleurista.data.remote.RetrofitClient
import com.example.a0042_fleurista.domain.model.Category
import com.example.a0042_fleurista.domain.model.Product

// menangani ambil, cari, tambah, ubah, dan hapus kategori serta produk buket
class CatalogRepository(private val apiService: FleuristaApiService) {

    // mengambil daftar kategori dari GET /api/categories (bisa pakai kata kunci pencarian)
    suspend fun getCategories(search: String? = null): Result<List<Category>> {
        return try {
            // kirim parameter search hanya jika tidak kosong
            val response = apiService.getCategories(search?.takeIf { it.isNotBlank() })
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                // konversi list CategoryDto menjadi list model domain Category
                Result.success(data.map { it.toDomain() })
            } else {
                Result.failure(Exception(RetrofitClient.extractErrorMessage(response, "Gagal memuat kategori.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat kategori: ${e.localizedMessage ?: "error jaringan"}"))
        }
    }

    // menambah kategori baru lewat POST /api/categories (khusus Admin Toko)
    suspend fun createCategory(name: String, description: String): Result<Category> {
        return try {
            val response = apiService.createCategory(CategoryRequest(name, description))
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data.toDomain())
            } else {
                Result.failure(Exception(RetrofitClient.extractErrorMessage(response, "Gagal menambah kategori.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menambah kategori: ${e.localizedMessage ?: "error jaringan"}"))
        }
    }

    // memperbarui nama/deskripsi kategori lewat PUT /api/categories/{id} (khusus Admin Toko)
    suspend fun updateCategory(id: Int, name: String, description: String): Result<Category> {
        return try {
            val response = apiService.updateCategory(id, CategoryRequest(name, description))
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data.toDomain())
            } else {
                Result.failure(Exception(RetrofitClient.extractErrorMessage(response, "Gagal mengubah kategori.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal mengubah kategori: ${e.localizedMessage ?: "error jaringan"}"))
        }
    }

    // menghapus kategori lewat DELETE /api/categories/{id} (server mengembalikan 409 jika masih punya produk)
    suspend fun deleteCategory(id: Int): Result<Unit> {
        return try {
            val response = apiService.deleteCategory(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                // ambil pesan 409 Conflict atau error lain dari backend untuk ditampilkan ke Admin
                Result.failure(Exception(RetrofitClient.extractErrorMessage(response, "Gagal menghapus kategori.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menghapus kategori: ${e.localizedMessage ?: "error jaringan"}"))
        }
    }

    // mengambil daftar produk dari GET /api/products dengan filter opsional pencarian & ID kategori
    suspend fun getProducts(search: String? = null, categoryId: Int? = null): Result<List<Product>> {
        return try {
            val response = apiService.getProducts(
                search = search?.takeIf { it.isNotBlank() },
                // kirim category_id hanya jika valid (> 0), jika null berarti tampilkan semua kategori
                categoryId = categoryId?.takeIf { it > 0 }
            )
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data.map { it.toDomain() })
            } else {
                Result.failure(Exception(RetrofitClient.extractErrorMessage(response, "Gagal memuat katalog produk.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat katalog produk: ${e.localizedMessage ?: "error jaringan"}"))
        }
    }

    // mengambil detail satu produk berdasarkan ID lewat GET /api/products/{id}
    suspend fun getProductById(id: Int): Result<Product> {
        return try {
            val response = apiService.getProductById(id)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data.toDomain())
            } else {
                Result.failure(Exception(RetrofitClient.extractErrorMessage(response, "Produk tidak ditemukan.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat detail produk: ${e.localizedMessage ?: "error jaringan"}"))
        }
    }

    // menambah produk buket/gift box baru lewat POST /api/products (khusus Admin Toko)
    suspend fun createProduct(
        categoryId: Int,
        name: String,
        description: String,
        price: Double,
        stock: Int,
        imageUrl: String?
    ): Result<Product> {
        return try {
            val response = apiService.createProduct(
                // jika imageUrl kosong/spasi saja, kirim null ke server
                ProductRequest(categoryId, name, description, price, stock, imageUrl?.takeIf { it.isNotBlank() })
            )
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data.toDomain())
            } else {
                Result.failure(Exception(RetrofitClient.extractErrorMessage(response, "Gagal menambah produk.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menambah produk: ${e.localizedMessage ?: "error jaringan"}"))
        }
    }

    // memperbarui detail, harga, stok, atau foto produk lewat PUT /api/products/{id} (khusus Admin Toko)
    suspend fun updateProduct(
        id: Int,
        categoryId: Int,
        name: String,
        description: String,
        price: Double,
        stock: Int,
        imageUrl: String?
    ): Result<Product> {
        return try {
            val response = apiService.updateProduct(
                id,
                ProductRequest(categoryId, name, description, price, stock, imageUrl?.takeIf { it.isNotBlank() })
            )
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data.toDomain())
            } else {
                Result.failure(Exception(RetrofitClient.extractErrorMessage(response, "Gagal mengubah produk.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal mengubah produk: ${e.localizedMessage ?: "error jaringan"}"))
        }
    }

    // menghapus produk lewat DELETE /api/products/{id} (ditolak 409 jika sudah pernah masuk pesanan)
    suspend fun deleteProduct(id: Int): Result<Unit> {
        return try {
            val response = apiService.deleteProduct(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(RetrofitClient.extractErrorMessage(response, "Gagal menghapus produk.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menghapus produk: ${e.localizedMessage ?: "error jaringan"}"))
        }
    }
}
