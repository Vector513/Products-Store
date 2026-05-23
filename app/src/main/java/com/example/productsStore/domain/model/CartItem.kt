package com.example.productsStore.domain.model

data class CartItem(
    val productId: Long,
    val title: String,
    val price: Double,
    val thumbnail: String,
    val quantity: Int,
)
