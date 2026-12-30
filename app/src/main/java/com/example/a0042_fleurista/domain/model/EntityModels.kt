// file berisi model data utama untuk 6 entitas aplikasi dan daftar nota lokal
package com.example.a0042_fleurista.domain.model

// model akun pengguna (Admin Toko atau Pelanggan)
data class User(
    val id: Int,
    val name: String,
    val email: String,
    val phone: String,
    val role: String,
    val createdAt: String = ""
) {
    // properti pembantu untuk cek cepat apakah akun berperan sebagai Admin Toko (RBAC UI)
    val isAdmin: Boolean get() = role.equals("admin", ignoreCase = true)
}

// model kategori produk buket & gift box (CRUDS 1)
data class Category(
    val id: Int,
    val name: String,
    val description: String
)

// model produk buket/gift box beserta harga, stok, foto, dan rata-rata rating (CRUDS 2)
data class Product(
    val id: Int,
    val categoryId: Int,
    val categoryName: String = "",
    val name: String,
    val description: String,
    val price: Double,
    val stock: Int,
    val imageUrl: String? = null,
    val avgRating: Double = 0.0,
    val reviewCount: Int = 0
)

// model buku alamat pengiriman milik pelanggan (CRUDS 4)
data class DeliveryAddress(
    val id: Int,
    val userId: Int,
    val label: String,
    val recipientName: String,
    val recipientPhone: String,
    val fullAddress: String
)

// model transaksi pesanan pre-order lengkap dengan rincian pemesan, produk, dan alamat (CRUDS 3)
data class PreOrderTransaction(
    val id: Int,
    val orderCode: String,
    val userId: Int,
    val customerName: String = "",
    val customerPhone: String = "",
    val productId: Int,
    val productName: String = "",
    val productPrice: Double = 0.0,
    val productImageUrl: String? = null,
    val addressId: Int,
    val addressLabel: String = "",
    val recipientName: String = "",
    val recipientPhone: String = "",
    val fullAddress: String = "",
    val quantity: Int,
    val deliveryDate: String,
    val greetingCardText: String,
    val totalPrice: Double,
    val status: String,
    val createdAt: String = ""
)

// model ulasan dan rating bintang 1-5 produk (CRUDS 5)
data class ProductReview(
    val id: Int,
    val userId: Int,
    val userName: String = "",
    val productId: Int,
    val productName: String = "",
    val productImageUrl: String? = null,
    val rating: Int,
    val comment: String,
    val createdAt: String = ""
)

// model metadata satu file nota lokal (.txt) yang tersimpan offline di memori HP
data class SavedReceipt(
    val fileName: String,
    val lastModified: Long,
    val sizeBytes: Long
)
