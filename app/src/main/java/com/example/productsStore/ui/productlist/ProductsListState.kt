package com.example.productsStore.ui.productlist

import com.example.productsStore.domain.model.Product

data class ProductsListState(
    val products: List<Product> = emptyList(),
    val isInitialLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isRefreshing: Boolean = false,
    val initialErrorMessage: String? = null,
    val loadMoreErrorMessage: String? = null,
    val lastPageSize: Int = 0,
    val pageSize: Int = 0,
    val loadMoreThreshold: Int = 0,
    val cartItemCount: Int = 0,
) {
    val hasReachedEnd: Boolean
        get() = lastPageSize < pageSize
}
