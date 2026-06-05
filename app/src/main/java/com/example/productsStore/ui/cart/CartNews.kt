package com.example.productsStore.ui.cart

sealed interface CartNews {
    data class OpenProductDetail(val productId: Long) : CartNews
    data object RequestNotificationPermission : CartNews
}
