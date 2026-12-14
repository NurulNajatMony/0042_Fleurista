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

interface FleuristaApiService {

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<UserDto>>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<LoginDataDto>>

    @POST("auth/refresh")
    fun refreshTokenSync(@Body request: RefreshRequest): Call<ApiResponse<RefreshDataDto>>

    @POST("auth/logout")
    suspend fun logout(): Response<ApiResponse<Unit>>

    @GET("auth/profile")
    suspend fun getProfile(): Response<ApiResponse<UserDto>>

    @PUT("auth/profile")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): Response<ApiResponse<UserDto>>

    @PUT("auth/fcm-token")
    suspend fun updateFcmToken(@Body request: FcmTokenRequest): Response<ApiResponse<Unit>>

    @DELETE("auth/fcm-token")
    suspend fun deleteFcmToken(): Response<ApiResponse<Unit>>

    @GET("categories")
    suspend fun getCategories(@Query("search") search: String? = null): Response<ApiResponse<List<CategoryDto>>>

    @POST("categories")
    suspend fun createCategory(@Body request: CategoryRequest): Response<ApiResponse<CategoryDto>>

    @PUT("categories/{id}")
    suspend fun updateCategory(@Path("id") id: Int, @Body request: CategoryRequest): Response<ApiResponse<CategoryDto>>

    @DELETE("categories/{id}")
    suspend fun deleteCategory(@Path("id") id: Int): Response<ApiResponse<Unit>>

    @GET("products")
    suspend fun getProducts(
        @Query("search") search: String? = null,
        @Query("category_id") categoryId: Int? = null
    ): Response<ApiResponse<List<ProductDto>>>

    @GET("products/{id}")
    suspend fun getProductById(@Path("id") id: Int): Response<ApiResponse<ProductDto>>

    @POST("products")
    suspend fun createProduct(@Body request: ProductRequest): Response<ApiResponse<ProductDto>>

    @PUT("products/{id}")
    suspend fun updateProduct(@Path("id") id: Int, @Body request: ProductRequest): Response<ApiResponse<ProductDto>>

    @DELETE("products/{id}")
    suspend fun deleteProduct(@Path("id") id: Int): Response<ApiResponse<Unit>>

    @GET("addresses")
    suspend fun getAddresses(@Query("search") search: String? = null): Response<ApiResponse<List<AddressDto>>>

    @POST("addresses")
    suspend fun createAddress(@Body request: AddressRequest): Response<ApiResponse<AddressDto>>

    @PUT("addresses/{id}")
    suspend fun updateAddress(@Path("id") id: Int, @Body request: AddressRequest): Response<ApiResponse<AddressDto>>

    @DELETE("addresses/{id}")
    suspend fun deleteAddress(@Path("id") id: Int): Response<ApiResponse<Unit>>

    @GET("orders")
    suspend fun getOrders(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<OrderDto>>>

    @GET("orders/{id}")
    suspend fun getOrderById(@Path("id") id: Int): Response<ApiResponse<OrderDto>>

    @POST("orders")
    suspend fun createOrder(@Body request: CreateOrderRequest): Response<ApiResponse<OrderDto>>

    @PUT("orders/{id}")
    suspend fun updateOrderStatus(
        @Path("id") id: Int,
        @Body request: UpdateOrderStatusRequest
    ): Response<ApiResponse<OrderDto>>

    @PUT("orders/{id}")
    suspend fun updateCustomerOrder(
        @Path("id") id: Int,
        @Body request: UpdateCustomerOrderRequest
    ): Response<ApiResponse<OrderDto>>

    @DELETE("orders/{id}")
    suspend fun deleteOrder(@Path("id") id: Int): Response<ApiResponse<Unit>>

    @GET("reviews")
    suspend fun getReviews(
        @Query("search") search: String? = null,
        @Query("rating") rating: Int? = null,
        @Query("product_id") productId: Int? = null
    ): Response<ApiResponse<List<ReviewDto>>>

    @POST("reviews")
    suspend fun createReview(@Body request: ReviewRequest): Response<ApiResponse<ReviewDto>>

    @PUT("reviews/{id}")
    suspend fun updateReview(@Path("id") id: Int, @Body request: ReviewRequest): Response<ApiResponse<ReviewDto>>

    @DELETE("reviews/{id}")
    suspend fun deleteReview(@Path("id") id: Int): Response<ApiResponse<Unit>>
}
