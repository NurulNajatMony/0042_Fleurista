// file untuk menampung model data JSON request dan response dari backend REST API
package com.example.a0042_fleurista.data.remote

import com.example.a0042_fleurista.domain.model.Category
import com.example.a0042_fleurista.domain.model.DeliveryAddress
import com.example.a0042_fleurista.domain.model.PreOrderTransaction
import com.example.a0042_fleurista.domain.model.Product
import com.example.a0042_fleurista.domain.model.ProductReview
import com.example.a0042_fleurista.domain.model.User
import com.google.gson.annotations.SerializedName

// pembungkus standar untuk semua response JSON dari server
data class ApiResponse<T>(
    val status: String,
    val message: String? = null,
    val data: T? = null
)

// untuk membaca pesan error JSON saat request API gagal
data class ErrorBody(
    val status: String? = null,
    val message: String? = null
)

// untuk mengirim data pendaftaran akun pelanggan baru
data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val phone: String
)

// untuk mengirim email dan password saat login
data class LoginRequest(
    val email: String,
    val password: String
)

// untuk mengirim refresh token saat access token kedaluwarsa
data class RefreshRequest(
    @SerializedName("refresh_token") val refreshToken: String
)

// untuk mengirim perubahan nama dan nomor HP di halaman profil
data class UpdateProfileRequest(
    val name: String,
    val phone: String
)

// untuk mengirim token perangkat Firebase (FCM) ke server
data class FcmTokenRequest(
    @SerializedName("fcm_token") val fcmToken: String
)

// menampung token JWT dan data user dari response login
data class LoginDataDto(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String,
    val user: UserDto
)

// menampung pasangan token baru dari endpoint refresh
data class RefreshDataDto(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String
)

// data user dari server lalu diubah ke model User
data class UserDto(
    val id: Int,
    val name: String,
    val email: String,
    val phone: String,
    val role: String,
    @SerializedName("created_at") val createdAt: String? = null
) {
    fun toDomain() = User(
        id = id,
        name = name,
        email = email,
        phone = phone,
        role = role,
        createdAt = createdAt.orEmpty()
    )
}

// untuk mengirim tambah/ubah kategori produk (khusus admin)
data class CategoryRequest(
    val name: String,
    val description: String
)

// data kategori produk dari server
data class CategoryDto(
    val id: Int,
    val name: String,
    val description: String
) {
    fun toDomain() = Category(id = id, name = name, description = description)
}

// untuk mengirim tambah/ubah produk buket dan stok (khusus admin)
data class ProductRequest(
    @SerializedName("category_id") val categoryId: Int,
    val name: String,
    val description: String,
    val price: Double,
    val stock: Int,
    @SerializedName("image_url") val imageUrl: String?
)

// data produk beserta rata-rata rating dari server
data class ProductDto(
    val id: Int,
    @SerializedName("category_id") val categoryId: Int,
    @SerializedName("category_name") val categoryName: String? = null,
    val name: String,
    val description: String,
    val price: Double,
    val stock: Int,
    @SerializedName("image_url") val imageUrl: String? = null,
    @SerializedName("avg_rating") val avgRating: Double? = 0.0,
    @SerializedName("review_count") val reviewCount: Int? = 0
) {
    fun toDomain() = Product(
        id = id,
        categoryId = categoryId,
        categoryName = categoryName.orEmpty(),
        name = name,
        description = description,
        price = price,
        stock = stock,
        imageUrl = imageUrl,
        avgRating = avgRating ?: 0.0,
        reviewCount = reviewCount ?: 0
    )
}

// untuk mengirim tambah/ubah alamat pengiriman pelanggan
data class AddressRequest(
    val label: String,
    @SerializedName("recipient_name") val recipientName: String,
    @SerializedName("recipient_phone") val recipientPhone: String,
    @SerializedName("full_address") val fullAddress: String
)

// data alamat pengiriman dari server
data class AddressDto(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    val label: String,
    @SerializedName("recipient_name") val recipientName: String,
    @SerializedName("recipient_phone") val recipientPhone: String,
    @SerializedName("full_address") val fullAddress: String
) {
    fun toDomain() = DeliveryAddress(
        id = id,
        userId = userId,
        label = label,
        recipientName = recipientName,
        recipientPhone = recipientPhone,
        fullAddress = fullAddress
    )
}

// untuk membuat pesanan pre-order baru (khusus pelanggan)
data class CreateOrderRequest(
    @SerializedName("product_id") val productId: Int,
    @SerializedName("address_id") val addressId: Int,
    val quantity: Int,
    @SerializedName("delivery_date") val deliveryDate: String,
    @SerializedName("greeting_card_text") val greetingCardText: String
)

// untuk mengubah status pesanan oleh admin
data class UpdateOrderStatusRequest(
    val status: String
)

// untuk mengubah jadwal, kartu ucapan, atau membatalkan pesanan Pending oleh pelanggan
data class UpdateCustomerOrderRequest(
    @SerializedName("address_id") val addressId: Int? = null,
    @SerializedName("delivery_date") val deliveryDate: String? = null,
    @SerializedName("greeting_card_text") val greetingCardText: String? = null,
    val status: String? = null
)

// data lengkap transaksi pesanan hasil JOIN dari server
data class OrderDto(
    val id: Int,
    @SerializedName("order_code") val orderCode: String,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("customer_name") val customerName: String? = null,
    @SerializedName("customer_phone") val customerPhone: String? = null,
    @SerializedName("product_id") val productId: Int,
    @SerializedName("product_name") val productName: String? = null,
    @SerializedName("product_price") val productPrice: Double? = 0.0,
    @SerializedName("product_image_url") val productImageUrl: String? = null,
    @SerializedName("address_id") val addressId: Int,
    @SerializedName("address_label") val addressLabel: String? = null,
    @SerializedName("recipient_name") val recipientName: String? = null,
    @SerializedName("recipient_phone") val recipientPhone: String? = null,
    @SerializedName("full_address") val fullAddress: String? = null,
    val quantity: Int,
    @SerializedName("delivery_date") val deliveryDate: String,
    @SerializedName("greeting_card_text") val greetingCardText: String,
    @SerializedName("total_price") val totalPrice: Double,
    val status: String,
    @SerializedName("created_at") val createdAt: String? = null
) {
    fun toDomain() = PreOrderTransaction(
        id = id,
        orderCode = orderCode,
        userId = userId,
        customerName = customerName.orEmpty(),
        customerPhone = customerPhone.orEmpty(),
        productId = productId,
        productName = productName.orEmpty(),
        productPrice = productPrice ?: 0.0,
        productImageUrl = productImageUrl,
        addressId = addressId,
        addressLabel = addressLabel.orEmpty(),
        recipientName = recipientName.orEmpty(),
        recipientPhone = recipientPhone.orEmpty(),
        fullAddress = fullAddress.orEmpty(),
        quantity = quantity,
        deliveryDate = deliveryDate,
        greetingCardText = greetingCardText,
        totalPrice = totalPrice,
        status = status,
        createdAt = createdAt.orEmpty()
    )
}

// untuk mengirim ulasan dan rating bintang 1-5
data class ReviewRequest(
    @SerializedName("product_id") val productId: Int? = null,
    val rating: Int,
    val comment: String
)

// data ulasan produk dari server
data class ReviewDto(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("user_name") val userName: String? = null,
    @SerializedName("product_id") val productId: Int,
    @SerializedName("product_name") val productName: String? = null,
    @SerializedName("product_image_url") val productImageUrl: String? = null,
    val rating: Int,
    val comment: String,
    @SerializedName("created_at") val createdAt: String? = null
) {
    fun toDomain() = ProductReview(
        id = id,
        userId = userId,
        userName = userName.orEmpty(),
        productId = productId,
        productName = productName.orEmpty(),
        productImageUrl = productImageUrl,
        rating = rating,
        comment = comment,
        createdAt = createdAt.orEmpty()
    )
}
