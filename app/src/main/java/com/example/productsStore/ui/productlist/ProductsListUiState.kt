package com.example.productsStore.ui.productlist

import com.example.productsStore.domain.model.Product

data class ProductsListUiState(
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val errorMessage: String? = null,
    val hasReachedEnd: Boolean = false,
    val loadMoreThreshold: Int = 0,
)
