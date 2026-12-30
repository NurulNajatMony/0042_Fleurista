// file penghubung ViewModel ke endpoint buku alamat pengiriman pelanggan (CRUDS 4)
package com.example.a0042_fleurista.data.repository

import com.example.a0042_fleurista.data.remote.AddressRequest
import com.example.a0042_fleurista.data.remote.FleuristaApiService
import com.example.a0042_fleurista.data.remote.RetrofitClient
import com.example.a0042_fleurista.domain.model.DeliveryAddress

// menangani ambil, cari, tambah, ubah, dan hapus alamat pengiriman pelanggan
class ProfileRepository(private val apiService: FleuristaApiService) {

    // mengambil daftar alamat pengiriman milik pelanggan lewat GET /api/addresses
    suspend fun getAddresses(search: String? = null): Result<List<DeliveryAddress>> {
        return try {
            val response = apiService.getAddresses(search?.takeIf { it.isNotBlank() })
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data.map { it.toDomain() })
            } else {
                Result.failure(Exception(RetrofitClient.extractErrorMessage(response, "Gagal memuat alamat.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat alamat: ${e.localizedMessage ?: "error jaringan"}"))
        }
    }

    // menambah alamat pengiriman baru milik pelanggan lewat POST /api/addresses
    suspend fun createAddress(
        label: String,
        recipientName: String,
        recipientPhone: String,
        fullAddress: String
    ): Result<DeliveryAddress> {
        return try {
            val response = apiService.createAddress(
                AddressRequest(label, recipientName, recipientPhone, fullAddress)
            )
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data.toDomain())
            } else {
                Result.failure(Exception(RetrofitClient.extractErrorMessage(response, "Gagal menambah alamat.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menambah alamat: ${e.localizedMessage ?: "error jaringan"}"))
        }
    }

    // memperbarui detail alamat pengiriman lewat PUT /api/addresses/{id}
    suspend fun updateAddress(
        id: Int,
        label: String,
        recipientName: String,
        recipientPhone: String,
        fullAddress: String
    ): Result<DeliveryAddress> {
        return try {
            val response = apiService.updateAddress(
                id,
                AddressRequest(label, recipientName, recipientPhone, fullAddress)
            )
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data.toDomain())
            } else {
                Result.failure(Exception(RetrofitClient.extractErrorMessage(response, "Gagal mengubah alamat.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal mengubah alamat: ${e.localizedMessage ?: "error jaringan"}"))
        }
    }

    // menghapus alamat lewat DELETE /api/addresses/{id} (ditolak 409 jika sudah dipakai di tabel orders)
    suspend fun deleteAddress(id: Int): Result<Unit> {
        return try {
            val response = apiService.deleteAddress(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(RetrofitClient.extractErrorMessage(response, "Gagal menghapus alamat.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menghapus alamat: ${e.localizedMessage ?: "error jaringan"}"))
        }
    }
}
