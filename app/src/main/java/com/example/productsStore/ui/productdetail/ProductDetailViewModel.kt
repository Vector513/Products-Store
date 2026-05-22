package com.example.productsStore.ui.productdetail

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
            runCatching {
                repository.getProductDetail(productId)
            }.fold(
                onSuccess = { _uiState.value = ProductDetailUiState.Success(it) },
                onFailure = { _uiState.value = ProductDetailUiState.Error(it.message ?: "Unknown error") },
            )
            _isRefreshing.update { false }
        }
    }

    private fun loadDetail() {
        viewModelScope.launch {
            _uiState.value = ProductDetailUiState.Loading
            _uiState.value = runCatching {
                repository.getProductDetail(productId)
            }.fold(
                onSuccess = { ProductDetailUiState.Success(it) },
                onFailure = { ProductDetailUiState.Error(it.message ?: "Unknown error") },
            )
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(productId: Long): ProductDetailViewModel
    }
}
