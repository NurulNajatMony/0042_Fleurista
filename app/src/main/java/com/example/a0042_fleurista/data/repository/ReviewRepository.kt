// file penghubung ViewModel ke endpoint ulasan dan rating produk (CRUDS 5)
package com.example.a0042_fleurista.data.repository

import com.example.a0042_fleurista.data.remote.FleuristaApiService
import com.example.a0042_fleurista.data.remote.RetrofitClient
import com.example.a0042_fleurista.data.remote.ReviewRequest
import com.example.a0042_fleurista.domain.model.ProductReview

// menangani ambil, filter bintang, tambah, ubah, dan hapus ulasan produk
class ReviewRepository(private val apiService: FleuristaApiService) {

    // mengambil daftar ulasan lewat GET /api/reviews dengan filter opsional kata kunci, bintang (1-5), & ID produk
    suspend fun getReviews(
        search: String? = null,
        rating: Int? = null,
        productId: Int? = null
    ): Result<List<ProductReview>> {
        return try {
            val response = apiService.getReviews(
                search = search?.takeIf { it.isNotBlank() },
                // kirim filter rating hanya jika berada di rentang 1 sampai 5 bintang
                rating = rating?.takeIf { it in 1..5 },
                productId = productId?.takeIf { it > 0 }
            )
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data.map { it.toDomain() })
            } else {
                Result.failure(Exception(RetrofitClient.extractErrorMessage(response, "Gagal memuat ulasan.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat ulasan: ${e.localizedMessage ?: "error jaringan"}"))
        }
    }

    // mengirim ulasan dan rating baru pelanggan lewat POST /api/reviews
    suspend fun createReview(productId: Int, rating: Int, comment: String): Result<ProductReview> {
        return try {
            val response = apiService.createReview(ReviewRequest(productId, rating, comment))
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data.toDomain())
            } else {
                Result.failure(Exception(RetrofitClient.extractErrorMessage(response, "Gagal mengirim ulasan.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal mengirim ulasan: ${e.localizedMessage ?: "error jaringan"}"))
        }
    }

    // memperbarui rating/komentar ulasan milik pelanggan sendiri lewat PUT /api/reviews/{id}
    suspend fun updateReview(id: Int, rating: Int, comment: String): Result<ProductReview> {
        return try {
            // productId diisi null karena produk yang diulas tidak berubah saat edit
            val response = apiService.updateReview(id, ReviewRequest(null, rating, comment))
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data.toDomain())
            } else {
                Result.failure(Exception(RetrofitClient.extractErrorMessage(response, "Gagal mengubah ulasan.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal mengubah ulasan: ${e.localizedMessage ?: "error jaringan"}"))
        }
    }

    // menghapus ulasan lewat DELETE /api/reviews/{id} (pemilik ulasan atau Admin untuk moderasi)
    suspend fun deleteReview(id: Int): Result<Unit> {
        return try {
            val response = apiService.deleteReview(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(RetrofitClient.extractErrorMessage(response, "Gagal menghapus ulasan.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menghapus ulasan: ${e.localizedMessage ?: "error jaringan"}"))
        }
    }
}
