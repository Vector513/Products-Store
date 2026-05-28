package com.example.productsStore.ui.productdetail

import com.example.productsStore.domain.model.ProductDetail

sealed interface ProductDetailEvent {

    sealed interface Ui : ProductDetailEvent {
        data object Retry : Ui
        data object Refresh : Ui
        data object AddToCart : Ui
    }

    sealed interface Internal : ProductDetailEvent {
        data class DetailLoaded(val detail: ProductDetail, val isStale: Boolean) : Internal
        data class DetailFailed(val message: String) : Internal
        data class RefreshSucceeded(val detail: ProductDetail, val isStale: Boolean) : Internal
        data class RefreshFailed(val message: String) : Internal
        data object AddedToCart : Internal
    }
}
