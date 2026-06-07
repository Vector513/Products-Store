package com.example.productsStore.ui.productlist

sealed interface ProductsListCommand {

    sealed interface Load : ProductsListCommand {
        data class Products(val pageSize: Int, val isRefresh: Boolean) : Load
        data class More(val skip: Int, val pageSize: Int) : Load
    }

    data object ObserveCart : ProductsListCommand
}
