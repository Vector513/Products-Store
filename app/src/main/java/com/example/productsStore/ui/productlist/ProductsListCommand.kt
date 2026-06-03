package com.example.productsStore.ui.productlist

sealed interface ProductsListCommand {
    data class LoadProducts(val pageSize: Int, val isRefresh: Boolean) : ProductsListCommand
    data class LoadMore(val skip: Int, val pageSize: Int) : ProductsListCommand
}
