package com.example.productsStore.ui.cart

import com.example.productsStore.domain.model.CartItem

data class CartState(
    val items: List<CartItem> = emptyList(),
    val isLoading: Boolean = true,
    val reminderEnabled: Boolean = false,
    val notificationPermissionGranted: Boolean = false,
)
