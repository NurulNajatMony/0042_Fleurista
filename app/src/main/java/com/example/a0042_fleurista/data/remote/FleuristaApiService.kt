// file untuk mendaftarkan semua endpoint REST API yang dipanggil aplikasi lewat Retrofit
package com.example.a0042_fleurista.data.remote

import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// daftar kontrak endpoint API backend (base URL: http://10.0.2.2:3000/api/)
interface FleuristaApiService {

    // ================= MODUL AUTENTIKASI, PROFIL & TOKEN FCM =================

    // POST /api/auth/register -> mendaftarkan akun pelanggan baru ke database MySQL
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<UserDto>>

    // POST /api/auth/login -> memverifikasi email & password lalu mengembalikan Access Token & Refresh Token JWT
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<LoginDataDto>>

    // POST /api/auth/refresh -> meminta Access Token baru secara sinkron saat token lama kedaluwarsa (dipanggil TokenAuthenticator)
    @POST("auth/refresh")
    fun refreshTokenSync(@Body request: RefreshRequest): Call<ApiResponse<RefreshDataDto>>

    // POST /api/auth/logout -> menghapus Refresh Token di server agar sesi login tidak bisa dipakai lagi
    @POST("auth/logout")
    suspend fun logout(): Response<ApiResponse<Unit>>

    // GET /api/auth/profile -> mengambil data profil user yang sedang login berdasarkan JWT
    @GET("auth/profile")
    suspend fun getProfile(): Response<ApiResponse<UserDto>>

    // PUT /api/auth/profile -> memperbarui nama lengkap dan nomor HP user yang sedang login
    @PUT("auth/profile")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): Response<ApiResponse<UserDto>>

    // PUT /api/auth/fcm-token -> menyimpan token Firebase Cloud Messaging (FCM) perangkat ke tabel users
    @PUT("auth/fcm-token")
    suspend fun updateFcmToken(@Body request: FcmTokenRequest): Response<ApiResponse<Unit>>

    // DELETE /api/auth/fcm-token -> menghapus token FCM dari server saat user logout agar tidak lagi menerima notifikasi
    @DELETE("auth/fcm-token")
    suspend fun deleteFcmToken(): Response<ApiResponse<Unit>>

    // ================= MODUL CRUDS 1: KATEGORI PRODUK =================

    // GET /api/categories?search=... -> mengambil semua kategori produk beserta filter pencarian opsional
    @GET("categories")
    suspend fun getCategories(@Query("search") search: String? = null): Response<ApiResponse<List<CategoryDto>>>

    // POST /api/categories -> menambah kategori baru (khusus Admin Toko)
    @POST("categories")
    suspend fun createCategory(@Body request: CategoryRequest): Response<ApiResponse<CategoryDto>>

    // PUT /api/categories/{id} -> mengubah nama/deskripsi kategori berdasarkan ID (khusus Admin Toko)
    @PUT("categories/{id}")
    suspend fun updateCategory(@Path("id") id: Int, @Body request: CategoryRequest): Response<ApiResponse<CategoryDto>>

    // DELETE /api/categories/{id} -> menghapus kategori jika belum dipakai produk mana pun (409 Conflict jika masih dipakai)
    @DELETE("categories/{id}")
    suspend fun deleteCategory(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // ================= MODUL CRUDS 2: KATALOG PRODUK BUKET & GIFT BOX =================

    // GET /api/products?search=...&category_id=... -> mengambil daftar produk dengan filter pencarian nama & kategori
    @GET("products")
    suspend fun getProducts(
        @Query("search") search: String? = null,
        @Query("category_id") categoryId: Int? = null
    ): Response<ApiResponse<List<ProductDto>>>

    // GET /api/products/{id} -> mengambil detail lengkap satu produk beserta rata-rata ratingnya
    @GET("products/{id}")
    suspend fun getProductById(@Path("id") id: Int): Response<ApiResponse<ProductDto>>

    // POST /api/products -> menambah produk buket/gift box baru ke katalog (khusus Admin Toko)
    @POST("products")
    suspend fun createProduct(@Body request: ProductRequest): Response<ApiResponse<ProductDto>>

    // PUT /api/products/{id} -> memperbarui data, harga, stok, atau URL gambar produk (khusus Admin Toko)
    @PUT("products/{id}")
    suspend fun updateProduct(@Path("id") id: Int, @Body request: ProductRequest): Response<ApiResponse<ProductDto>>

    // DELETE /api/products/{id} -> menghapus produk jika belum pernah dipesan (409 Conflict jika terkait orders)
    @DELETE("products/{id}")
    suspend fun deleteProduct(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // ================= MODUL CRUDS 4: BUKU ALAMAT PENGIRIMAN PELANGGAN =================

    // GET /api/addresses?search=... -> mengambil daftar alamat milik pelanggan yang sedang login
    @GET("addresses")
    suspend fun getAddresses(@Query("search") search: String? = null): Response<ApiResponse<List<AddressDto>>>

    // POST /api/addresses -> menambah alamat pengiriman baru milik pelanggan
    @POST("addresses")
    suspend fun createAddress(@Body request: AddressRequest): Response<ApiResponse<AddressDto>>

    // PUT /api/addresses/{id} -> mengubah rincian alamat pengiriman berdasarkan ID
    @PUT("addresses/{id}")
    suspend fun updateAddress(@Path("id") id: Int, @Body request: AddressRequest): Response<ApiResponse<AddressDto>>

    // DELETE /api/addresses/{id} -> menghapus alamat jika belum dipakai di transaksi pesanan (409 Conflict jika terpakai)
    @DELETE("addresses/{id}")
    suspend fun deleteAddress(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // ================= MODUL CRUDS 3: TRANSAKSI PRE-ORDER PESANAN =================

    // GET /api/orders?search=...&status=... -> mengambil daftar pesanan (Admin: semua pesanan, Pelanggan: miliknya sendiri)
    @GET("orders")
    suspend fun getOrders(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<OrderDto>>>

    // GET /api/orders/{id} -> mengambil detail lengkap satu pesanan (produk, alamat, catatan kartu, dan status)
    @GET("orders/{id}")
    suspend fun getOrderById(@Path("id") id: Int): Response<ApiResponse<OrderDto>>

    // POST /api/orders -> membuat pesanan pre-order baru, mengurangi stok produk, dan memicu notifikasi FCM ke Admin
    @POST("orders")
    suspend fun createOrder(@Body request: CreateOrderRequest): Response<ApiResponse<OrderDto>>

    // PUT /api/orders/{id} -> dipakai Admin untuk mengubah status pesanan (Pending/Diproses/Selesai/Dibatalkan) & memicu FCM ke Pelanggan
    @PUT("orders/{id}")
    suspend fun updateOrderStatus(
        @Path("id") id: Int,
        @Body request: UpdateOrderStatusRequest
    ): Response<ApiResponse<OrderDto>>

    // PUT /api/orders/{id} -> dipakai Pelanggan saat status masih Pending untuk ubah tanggal kirim, ucapan, atau membatalkan
    @PUT("orders/{id}")
    suspend fun updateCustomerOrder(
        @Path("id") id: Int,
        @Body request: UpdateCustomerOrderRequest
    ): Response<ApiResponse<OrderDto>>

    // DELETE /api/orders/{id} -> menghapus pesanan (khusus status Pending/Dibatalkan) dan otomatis mengembalikan stok jika Pending
    @DELETE("orders/{id}")
    suspend fun deleteOrder(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // ================= MODUL CRUDS 5: ULASAN & RATING PRODUK =================

    // GET /api/reviews?search=...&rating=...&product_id=... -> mengambil daftar ulasan dengan filter pencarian, bintang, atau produk
    @GET("reviews")
    suspend fun getReviews(
        @Query("search") search: String? = null,
        @Query("rating") rating: Int? = null,
        @Query("product_id") productId: Int? = null
    ): Response<ApiResponse<List<ReviewDto>>>

    // POST /api/reviews -> mengirim ulasan dan rating bintang (1-5) untuk produk yang dibeli pelanggan
    @POST("reviews")
    suspend fun createReview(@Body request: ReviewRequest): Response<ApiResponse<ReviewDto>>

    // PUT /api/reviews/{id} -> memperbarui rating atau komentar ulasan milik pelanggan sendiri
    @PUT("reviews/{id}")
    suspend fun updateReview(@Path("id") id: Int, @Body request: ReviewRequest): Response<ApiResponse<ReviewDto>>

    // DELETE /api/reviews/{id} -> menghapus ulasan (bisa oleh pemilik ulasan atau oleh Admin untuk moderasi)
    @DELETE("reviews/{id}")
    suspend fun deleteReview(@Path("id") id: Int): Response<ApiResponse<Unit>>
}
