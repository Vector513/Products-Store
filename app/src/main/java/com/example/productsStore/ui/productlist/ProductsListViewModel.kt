package com.example.productsStore.ui.productlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.productsStore.domain.ProductsRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProductsListViewModel @AssistedInject constructor(
    private val repository: ProductsRepository,
    @Assisted private val pageSize: Int,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductsListUiState(loadMoreThreshold = pageSize / 4))
    val uiState: StateFlow<ProductsListUiState> = _uiState.asStateFlow()

    init {
        loadInitial()
    }

    fun retry() = loadInitial()

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, initialErrorMessage = null) }
            runCatching { repository.getProducts(limit = pageSize, skip = 0) }
                .fold(
                    onSuccess = { products ->
                        _uiState.update {
                            it.copy(
                                products = products,
                                isRefreshing = false,
                                hasReachedEnd = products.size < pageSize,
                            )
                        }
                    },
                    onFailure = { e ->
                        _uiState.update {
                            it.copy(
                                isRefreshing = false,
                                initialErrorMessage = e.message ?: "Unknown error",
                            )
                        }
                    },
                )
        }
    }

    private fun loadInitial() {
        viewModelScope.launch {
            _uiState.update { it.copy(isInitialLoading = true, initialErrorMessage = null) }
            runCatching { repository.getProducts(limit = pageSize, skip = 0) }
                .fold(
                    onSuccess = { products ->
                        _uiState.update {
                            it.copy(
                                products = products,
                                isInitialLoading = false,
                                hasReachedEnd = products.size < pageSize,
                            )
                        }
                    },
                    onFailure = { e ->
                        _uiState.update {
                            it.copy(
                                isInitialLoading = false,
                                initialErrorMessage = e.message ?: "Unknown error",
                            )
                        }
                    },
                )
        }
    }

    fun loadMore() {
        val state = _uiState.value
        if (state.isLoadingMore || state.hasReachedEnd) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }
            runCatching { repository.getProducts(limit = pageSize, skip = state.products.size) }
                .fold(
                    onSuccess = { newProducts ->
                        _uiState.update {
                            it.copy(
                                products = it.products + newProducts,
                                isLoadingMore = false,
                                hasReachedEnd = newProducts.size < pageSize,
                            )
                        }
                    },
                    onFailure = { e ->
                        _uiState.update {
                            it.copy(
                                isLoadingMore = false,
                                loadMoreErrorMessage = e.message ?: "Unknown error",
                            )
                        }
                    },
                )
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(pageSize: Int): ProductsListViewModel
    }
}
