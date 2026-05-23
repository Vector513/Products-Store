package com.example.productsStore.ui.productdetail

import com.example.productsStore.domain.model.ProductDetail

sealed interface ProductDetailUiState {
    data object Loading : ProductDetailUiState
    data class Success(
        val product: ProductDetail,
        val isStale: Boolean,
    ) : ProductDetailUiState
    data class Error(val message: String) : ProductDetailUiState
}

sealed interface ProductDetailEvent {
    data object AddedToCart : ProductDetailEvent
}
