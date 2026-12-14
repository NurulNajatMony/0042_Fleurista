package com.example.a0042_fleurista.data.repository

import com.example.a0042_fleurista.data.remote.CategoryRequest
import com.example.a0042_fleurista.data.remote.FleuristaApiService
import com.example.a0042_fleurista.data.remote.ProductRequest
import com.example.a0042_fleurista.data.remote.RetrofitClient
import com.example.a0042_fleurista.domain.model.Category
import com.example.a0042_fleurista.domain.model.Product

class CatalogRepository(private val apiService: FleuristaApiService) {

    suspend fun getCategories(search: String? = null): Result<List<Category>> {
        return try {
            val response = apiService.getCategories(search?.takeIf { it.isNotBlank() })
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data.map { it.toDomain() })
            } else {
                Result.failure(Exception(RetrofitClient.extractErrorMessage(response, "Gagal memuat kategori.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat kategori: ${e.localizedMessage ?: "error jaringan"}"))
        }
    }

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

    suspend fun deleteCategory(id: Int): Result<Unit> {
        return try {
            val response = apiService.deleteCategory(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(RetrofitClient.extractErrorMessage(response, "Gagal menghapus kategori.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menghapus kategori: ${e.localizedMessage ?: "error jaringan"}"))
        }
    }

    suspend fun getProducts(search: String? = null, categoryId: Int? = null): Result<List<Product>> {
        return try {
            val response = apiService.getProducts(
                search = search?.takeIf { it.isNotBlank() },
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
