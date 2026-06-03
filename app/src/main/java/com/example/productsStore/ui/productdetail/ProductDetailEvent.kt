package com.example.productsStore.ui.productdetail

import com.example.productsStore.domain.model.ProductDetailResult

sealed interface ProductDetailEvent {

    sealed interface Ui : ProductDetailEvent {
        data object Retry : Ui
        data object Refresh : Ui
        data object AddToCart : Ui
    }

    sealed interface Internal : ProductDetailEvent {
        data class DetailResultReceived(
            val result: ProductDetailResult,
            val isRefresh: Boolean,
        ) : Internal

        data object AddedToCart : Internal
    }
}
