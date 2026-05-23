package com.example.productsStore.ui.productdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.productsStore.domain.ProductsRepository
import com.example.productsStore.domain.model.ProductDetailResult
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProductDetailViewModel @AssistedInject constructor(
    private val repository: ProductsRepository,
    @Assisted private val productId: Long,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ProductDetailUiState>(ProductDetailUiState.Loading)
    val uiState: StateFlow<ProductDetailUiState> = _uiState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    init {
        loadDetail()
    }

    fun retry() = loadDetail()

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.update { true }
            _uiState.value = resolveDetail()
            _isRefreshing.update { false }
        }
    }

    private fun loadDetail() {
        viewModelScope.launch {
            _uiState.value = ProductDetailUiState.Loading
            _uiState.value = resolveDetail()
        }
    }

    private suspend fun resolveDetail(): ProductDetailUiState =
        when (val result = repository.getProductDetail(productId)) {
            is ProductDetailResult.Success ->
                ProductDetailUiState.Success(result.detail, result.isStale)

            is ProductDetailResult.Error ->
                ProductDetailUiState.Error(result.cause.message ?: "Unknown error")
        }

    @AssistedFactory
    interface Factory {
        fun create(productId: Long): ProductDetailViewModel
    }
}
