// file factory untuk membuat 5 ViewModel MVVM beserta repository-nya
package com.example.a0042_fleurista.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.a0042_fleurista.AppContainer

// membangun instance ViewModel sesuai kelas yang diminta halaman Compose sambil menyuntikkan Repository dari AppContainer
class FleuristaViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            // ViewModel autentikasi (login, register, sesi, logout)
            modelClass.isAssignableFrom(AuthViewModel::class.java) ->
                AuthViewModel(container.authRepository) as T
            // ViewModel katalog produk & kategori beserta ulasan produk di halaman detail
            modelClass.isAssignableFrom(CatalogViewModel::class.java) ->
                CatalogViewModel(container.catalogRepository, container.reviewRepository) as T
            // ViewModel pesanan pre-order, daftar alamat untuk checkout, dan nota lokal .txt
            modelClass.isAssignableFrom(OrderViewModel::class.java) ->
                OrderViewModel(container.orderRepository, container.profileRepository) as T
            // ViewModel profil akun & buku alamat pengiriman
            modelClass.isAssignableFrom(ProfileViewModel::class.java) ->
                ProfileViewModel(container.authRepository, container.profileRepository) as T
            // ViewModel ulasan produk & daftar produk untuk pilihan form ulasan
            modelClass.isAssignableFrom(ReviewViewModel::class.java) ->
                ReviewViewModel(container.reviewRepository, container.catalogRepository) as T
            else -> throw IllegalArgumentException("ViewModel tidak dikenali: ${modelClass.name}")
        }
    }
}
