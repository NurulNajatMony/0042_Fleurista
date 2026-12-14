package com.example.a0042_fleurista.navigation

object NavRoutes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val CATALOG = "catalog"
    const val ORDERS = "orders"
    const val REVIEWS = "reviews"
    const val PROFILE = "profile"
    const val CATEGORIES = "categories"
    const val SAVED_RECEIPTS = "saved_receipts"
    const val PRODUCT_DETAIL = "product_detail/{productId}"
    const val CREATE_ORDER = "create_order/{productId}"
    const val ORDER_DETAIL = "order_detail/{orderId}"

    fun productDetail(productId: Int) = "product_detail/$productId"
    fun createOrder(productId: Int) = "create_order/$productId"
    fun orderDetail(orderId: Int) = "order_detail/$orderId"
}
