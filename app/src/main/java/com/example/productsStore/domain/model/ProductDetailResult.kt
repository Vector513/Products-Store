package com.example.productsStore.domain.model

sealed interface ProductDetailResult {
    data class Success(
        val detail: ProductDetail,
        val isStale: Boolean,
    ) : ProductDetailResult

    data class Error(val cause: Throwable) : ProductDetailResult
}
