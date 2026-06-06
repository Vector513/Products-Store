package com.example.productsStore.ui.cart

import com.example.productsStore.domain.model.CartItem

data class CartState(
    val items: List<CartItem> = emptyList(),
    val isLoading: Boolean = true,
    val reminderEnabled: Boolean = false,
    val notificationPermissionGranted: Boolean = false,
    val clearing: Boolean = false,
    val undoable: Boolean = false,
    val undoStartProgress: Float = 1f,
    val undoRemainingMillis: Int = 0,
) {
    val visibleItems: List<CartItem> get() = if (clearing) emptyList() else items
}
