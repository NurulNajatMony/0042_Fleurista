// file berisi daftar konstanta rute halaman untuk Navigation Compose
package com.example.a0042_fleurista.navigation

// semua nama alamat/rute layar di aplikasi Fleurista
object NavRoutes {
    // rute layar autentikasi sebelum login
    const val LOGIN = "login"
    const val REGISTER = "register"

    // 4 rute utama yang tampil di Bottom Navigation Bar
    const val CATALOG = "catalog"
    const val ORDERS = "orders"
    const val REVIEWS = "reviews"
    const val PROFILE = "profile"

    // rute halaman tambahan (CRUDS kategori & daftar file nota offline .txt)
    const val CATEGORIES = "categories"
    const val SAVED_RECEIPTS = "saved_receipts"

    // pola rute berparameter ID untuk halaman detail produk, form buat pesanan, dan detail pesanan
    const val PRODUCT_DETAIL = "product_detail/{productId}"
    const val CREATE_ORDER = "create_order/{productId}"
    const val ORDER_DETAIL = "order_detail/{orderId}"

    // fungsi pembantu untuk membentuk string rute lengkap dengan ID angka
    fun productDetail(productId: Int) = "product_detail/$productId"
    fun createOrder(productId: Int) = "create_order/$productId"
    fun orderDetail(orderId: Int) = "order_detail/$orderId"
}
