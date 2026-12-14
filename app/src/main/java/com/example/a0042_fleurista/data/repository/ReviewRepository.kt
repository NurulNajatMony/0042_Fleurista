package com.example.a0042_fleurista.data.repository

import com.example.a0042_fleurista.data.remote.FleuristaApiService
import com.example.a0042_fleurista.data.remote.RetrofitClient
import com.example.a0042_fleurista.data.remote.ReviewRequest
import com.example.a0042_fleurista.domain.model.ProductReview

class ReviewRepository(private val apiService: FleuristaApiService) {

    suspend fun getReviews(
        search: String? = null,
        rating: Int? = null,
        productId: Int? = null
    ): Result<List<ProductReview>> {
        return try {
            val response = apiService.getReviews(
                search = search?.takeIf { it.isNotBlank() },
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

    suspend fun updateReview(id: Int, rating: Int, comment: String): Result<ProductReview> {
        return try {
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
