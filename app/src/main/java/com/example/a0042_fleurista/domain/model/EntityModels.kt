package com.example.a0042_fleurista.domain.model

data class User(
    val id: Int,
    val name: String,
    val email: String,
    val phone: String,
    val role: String,
    val createdAt: String = ""
) {
    val isAdmin: Boolean get() = role.equals("admin", ignoreCase = true)
}

data class Category(
    val id: Int,
    val name: String,
    val description: String
)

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

data class DeliveryAddress(
    val id: Int,
    val userId: Int,
    val label: String,
    val recipientName: String,
    val recipientPhone: String,
    val fullAddress: String
)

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

data class SavedReceipt(
    val fileName: String,
    val lastModified: Long,
    val sizeBytes: Long
)
