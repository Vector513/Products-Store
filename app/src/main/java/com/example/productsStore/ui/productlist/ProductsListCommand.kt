package com.example.productsStore.ui.productlist

sealed interface ProductsListCommand {
    data class LoadInitial(val pageSize: Int) : ProductsListCommand
    data class Refresh(val pageSize: Int) : ProductsListCommand
    data class LoadMore(val skip: Int, val pageSize: Int) : ProductsListCommand
}
