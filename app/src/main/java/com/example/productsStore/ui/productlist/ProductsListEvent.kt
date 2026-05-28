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
        data class InitialPageLoaded(val products: List<Product>) : Internal
        data class InitialPageFailed(val message: String) : Internal
        data class RefreshSucceeded(val products: List<Product>) : Internal
        data class RefreshFailed(val message: String) : Internal
        data class NextPageLoaded(val products: List<Product>) : Internal
        data class NextPageFailed(val message: String) : Internal
    }
}
