package com.example.productsStore.ui.productdetail

import com.example.productsStore.domain.model.ProductDetail

sealed interface ProductDetailEvent {

    sealed interface Ui : ProductDetailEvent {
        data object Retry : Ui
        data object Refresh : Ui
        data object AddToCart : Ui
    }

    sealed interface Internal : ProductDetailEvent {
        data class DetailLoaded(val detail: ProductDetail, val isStale: Boolean, val isRefresh: Boolean) : Internal
        data class DetailFailed(val message: String, val isRefresh: Boolean) : Internal
        data object AddedToCart : Internal
    }
}
