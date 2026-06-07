package com.example.productsStore.ui.productlist

import com.example.productsStore.domain.model.Product

sealed interface ProductsListEvent {

    sealed interface Ui : ProductsListEvent {
        data object Retry : Ui
        data object Refresh : Ui
        data object LoadMore : Ui
        data class ProductClicked(val productId: Long) : Ui
        data object CartClicked : Ui
    }

    sealed interface Internal : ProductsListEvent {
        data class ProductsLoaded(val products: List<Product>, val isRefresh: Boolean) : Internal
        data class ProductsLoadFailed(val message: String, val isRefresh: Boolean) : Internal
        data class NextPageLoaded(val products: List<Product>) : Internal
        data class NextPageFailed(val message: String) : Internal
        data class CartCountUpdated(val count: Int) : Internal
    }
}
