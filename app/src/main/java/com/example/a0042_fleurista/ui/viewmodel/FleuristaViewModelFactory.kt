package com.example.a0042_fleurista.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.a0042_fleurista.AppContainer

class FleuristaViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) ->
                AuthViewModel(container.authRepository) as T
            modelClass.isAssignableFrom(CatalogViewModel::class.java) ->
                CatalogViewModel(container.catalogRepository, container.reviewRepository) as T
            modelClass.isAssignableFrom(OrderViewModel::class.java) ->
                OrderViewModel(container.orderRepository, container.profileRepository) as T
            modelClass.isAssignableFrom(ProfileViewModel::class.java) ->
                ProfileViewModel(container.authRepository, container.profileRepository) as T
            modelClass.isAssignableFrom(ReviewViewModel::class.java) ->
                ReviewViewModel(container.reviewRepository, container.catalogRepository) as T
            else -> throw IllegalArgumentException("ViewModel tidak dikenali: ${modelClass.name}")
        }
    }
}
