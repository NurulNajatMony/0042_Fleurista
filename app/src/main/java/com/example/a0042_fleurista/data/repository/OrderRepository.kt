// file penghubung ViewModel ke endpoint pesanan pre-order (CRUDS 3) dan file nota lokal .txt
package com.example.a0042_fleurista.data.repository

import com.example.a0042_fleurista.data.local.ReceiptFileManager
import com.example.a0042_fleurista.data.remote.CreateOrderRequest
import com.example.a0042_fleurista.data.remote.FleuristaApiService
import com.example.a0042_fleurista.data.remote.RetrofitClient
import com.example.a0042_fleurista.data.remote.UpdateCustomerOrderRequest
import com.example.a0042_fleurista.data.remote.UpdateOrderStatusRequest
import com.example.a0042_fleurista.domain.model.PreOrderTransaction
import com.example.a0042_fleurista.domain.model.SavedReceipt

// menangani transaksi pre-order di server serta simpan/baca nota offline .txt
class OrderRepository(
    private val apiService: FleuristaApiService,
    private val receiptFileManager: ReceiptFileManager
) {

    // mengambil daftar pesanan dari GET /api/orders dengan filter kata kunci & status
    suspend fun getOrders(search: String? = null, status: String? = null): Result<List<PreOrderTransaction>> {
        return try {
            val response = apiService.getOrders(
                search = search?.takeIf { it.isNotBlank() },
                // jika chip filter dipilih "Semua", kirim null agar semua status tampil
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

    // mengambil detail satu pesanan berdasarkan ID lewat GET /api/orders/{id} (juga dipakai saat klik notifikasi FCM)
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

    // membuat pesanan pre-order baru lewat POST /api/orders (stok otomatis berkurang di backend)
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
                // ambil pesan error jika stok habis/kurang (400/409) atau input tidak valid
                Result.failure(Exception(RetrofitClient.extractErrorMessage(response, "Gagal membuat pesanan.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal membuat pesanan: ${e.localizedMessage ?: "error jaringan"}"))
        }
    }

    // dipakai Admin Toko untuk memperbarui status pesanan lewat PUT /api/orders/{id}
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

    // dipakai Pelanggan untuk ubah tanggal kirim, kartu ucapan, alamat, atau batalkan pesanan saat status masih Pending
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

    // menghapus pesanan lewat DELETE /api/orders/{id} (jika masih Pending, stok dikembalikan oleh backend)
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

    // menyimpan rincian pesanan ke penyimpanan internal HP dalam format NOTA_<order_code>.txt (Bab 3.7 SRS)
    fun saveReceiptToLocal(order: PreOrderTransaction): Result<String> {
        return try {
            val file = receiptFileManager.saveOrderReceipt(order)
            Result.success(file.name)
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menyimpan nota lokal: ${e.localizedMessage}"))
        }
    }

    // mengambil daftar semua file nota .txt lokal yang tersimpan di HP secara offline
    fun listSavedReceipts(): List<SavedReceipt> = receiptFileManager.listReceipts()

    // membaca isi teks lengkap dari satu file nota .txt berdasarkan nama file
    fun readSavedReceipt(fileName: String): Result<String> {
        return try {
            Result.success(receiptFileManager.readReceipt(fileName))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal membaca file nota."))
        }
    }

    // menghapus satu file nota .txt dari penyimpanan lokal HP
    fun deleteSavedReceipt(fileName: String): Boolean = receiptFileManager.deleteReceipt(fileName)
}
