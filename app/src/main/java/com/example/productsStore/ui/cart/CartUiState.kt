package com.example.productsStore.ui.cart

import com.example.productsStore.domain.model.CartItem

data class CartUiState(
    val items: List<CartItem> = emptyList(),
    val isLoading: Boolean = false,
)
