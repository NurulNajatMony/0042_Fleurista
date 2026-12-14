package com.example.a0042_fleurista.data.repository

import com.example.a0042_fleurista.data.local.ReceiptFileManager
import com.example.a0042_fleurista.data.remote.CreateOrderRequest
import com.example.a0042_fleurista.data.remote.FleuristaApiService
import com.example.a0042_fleurista.data.remote.RetrofitClient
import com.example.a0042_fleurista.data.remote.UpdateCustomerOrderRequest
import com.example.a0042_fleurista.data.remote.UpdateOrderStatusRequest
import com.example.a0042_fleurista.domain.model.PreOrderTransaction
import com.example.a0042_fleurista.domain.model.SavedReceipt

class OrderRepository(
    private val apiService: FleuristaApiService,
    private val receiptFileManager: ReceiptFileManager
) {

    suspend fun getOrders(search: String? = null, status: String? = null): Result<List<PreOrderTransaction>> {
        return try {
            val response = apiService.getOrders(
                search = search?.takeIf { it.isNotBlank() },
                status = status?.takeIf { it.isNotBlank() && it != "Semua" }
            )
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data.map { it.toDomain() })
            } else {
                Result.failure(Exception(RetrofitClient.extractErrorMessage(response, "Gagal memuat pesanan.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat pesanan: ${e.localizedMessage ?: "error jaringan"}"))
        }
    }

    suspend fun getOrderById(id: Int): Result<PreOrderTransaction> {
        return try {
            val response = apiService.getOrderById(id)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data.toDomain())
            } else {
                Result.failure(Exception(RetrofitClient.extractErrorMessage(response, "Pesanan tidak ditemukan.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat detail pesanan: ${e.localizedMessage ?: "error jaringan"}"))
        }
    }

    suspend fun createOrder(
        productId: Int,
        addressId: Int,
        quantity: Int,
        deliveryDate: String,
        greetingCardText: String
    ): Result<PreOrderTransaction> {
        return try {
            val response = apiService.createOrder(
                CreateOrderRequest(productId, addressId, quantity, deliveryDate, greetingCardText)
            )
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data.toDomain())
            } else {
                Result.failure(Exception(RetrofitClient.extractErrorMessage(response, "Gagal membuat pesanan.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal membuat pesanan: ${e.localizedMessage ?: "error jaringan"}"))
        }
    }

    suspend fun updateOrderStatus(id: Int, status: String): Result<PreOrderTransaction> {
        return try {
            val response = apiService.updateOrderStatus(id, UpdateOrderStatusRequest(status))
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data.toDomain())
            } else {
                Result.failure(Exception(RetrofitClient.extractErrorMessage(response, "Gagal memperbarui status.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memperbarui status: ${e.localizedMessage ?: "error jaringan"}"))
        }
    }

    suspend fun updateCustomerOrder(
        id: Int,
        addressId: Int? = null,
        deliveryDate: String? = null,
        greetingCardText: String? = null,
        status: String? = null
    ): Result<PreOrderTransaction> {
        return try {
            val response = apiService.updateCustomerOrder(
                id,
                UpdateCustomerOrderRequest(addressId, deliveryDate, greetingCardText, status)
            )
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data.toDomain())
            } else {
                Result.failure(Exception(RetrofitClient.extractErrorMessage(response, "Gagal memperbarui pesanan.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memperbarui pesanan: ${e.localizedMessage ?: "error jaringan"}"))
        }
    }

    suspend fun deleteOrder(id: Int): Result<Unit> {
        return try {
            val response = apiService.deleteOrder(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(RetrofitClient.extractErrorMessage(response, "Gagal menghapus pesanan.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menghapus pesanan: ${e.localizedMessage ?: "error jaringan"}"))
        }
    }

    fun saveReceiptToLocal(order: PreOrderTransaction): Result<String> {
        return try {
            val file = receiptFileManager.saveOrderReceipt(order)
            Result.success(file.name)
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menyimpan nota lokal: ${e.localizedMessage}"))
        }
    }

    fun listSavedReceipts(): List<SavedReceipt> = receiptFileManager.listReceipts()

    fun readSavedReceipt(fileName: String): Result<String> {
        return try {
            Result.success(receiptFileManager.readReceipt(fileName))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal membaca file nota."))
        }
    }

    fun deleteSavedReceipt(fileName: String): Boolean = receiptFileManager.deleteReceipt(fileName)
}
