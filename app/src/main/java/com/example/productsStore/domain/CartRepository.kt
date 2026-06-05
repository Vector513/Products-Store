package com.example.productsStore.domain

import com.example.productsStore.domain.model.CartItem
import com.example.productsStore.domain.model.ProductDetail
import kotlinx.coroutines.flow.Flow

interface CartRepository {
    fun observeCartItems(): Flow<List<CartItem>>
    suspend fun getCartItems(): List<CartItem>
    suspend fun addToCart(product: ProductDetail)
    suspend fun clearCart()
}
