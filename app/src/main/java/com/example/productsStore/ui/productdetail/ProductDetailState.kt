package com.example.productsStore.ui.productdetail

import com.example.productsStore.domain.model.ProductDetail

data class ProductDetailState(
    val productId: Long,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val product: ProductDetail? = null,
    val isStale: Boolean = false,
    val errorMessage: String? = null,
)
