package com.example.productsStore.ui.productlist

sealed interface ProductsListNews {
    data class OpenProductDetail(val productId: Long) : ProductsListNews
    data object OpenCart : ProductsListNews
}
