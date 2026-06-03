package com.example.productsStore.ui.productdetail

import com.example.productsStore.domain.model.ProductDetailResult
import ru.tinkoff.kotea.core.dsl.DslUpdate

private const val UNKNOWN_ERROR = "Unknown error"

class ProductDetailUpdate :
    DslUpdate<ProductDetailState, ProductDetailEvent, ProductDetailCommand, ProductDetailNews>() {

    override fun NextBuilder.update(event: ProductDetailEvent) {
        when (event) {
            ProductDetailEvent.Ui.Retry -> handleRetry()
            ProductDetailEvent.Ui.Refresh -> handleRefresh()
            ProductDetailEvent.Ui.AddToCart -> handleAddToCart()

            is ProductDetailEvent.Internal.DetailResultReceived ->
                handleDetailResult(event.result, event.isRefresh)

            ProductDetailEvent.Internal.AddedToCart -> news(ProductDetailNews.AddedToCart)
        }
    }

    private fun NextBuilder.handleDetailResult(result: ProductDetailResult, isRefresh: Boolean) = state {
        when (result) {
            is ProductDetailResult.Success -> if (isRefresh) {
                copy(
                    isRefreshing = false,
                    product = result.detail,
                    isStale = result.isStale,
                    errorMessage = null,
                )
            } else {
                copy(
                    isLoading = false,
                    product = result.detail,
                    isStale = result.isStale,
                    errorMessage = null,
                )
            }

            is ProductDetailResult.Error -> {
                val message = result.cause.message ?: UNKNOWN_ERROR
                if (isRefresh) {
                    copy(
                        isRefreshing = false,
                        product = null,
                        isStale = false,
                        errorMessage = message,
                    )
                } else {
                    copy(
                        isLoading = false,
                        product = null,
                        isStale = false,
                        errorMessage = message,
                    )
                }
            }
        }
    }

    private fun NextBuilder.handleRetry() {
        if (state.isLoading) return
        state { copy(isLoading = true, errorMessage = null) }
        commands(ProductDetailCommand.LoadDetail(state.productId, isRefresh = false))
    }

    private fun NextBuilder.handleRefresh() {
        if (state.isRefreshing || state.product == null) return
        state { copy(isRefreshing = true) }
        commands(ProductDetailCommand.LoadDetail(state.productId, isRefresh = true))
    }

    private fun NextBuilder.handleAddToCart() {
        val product = state.product ?: return
        commands(ProductDetailCommand.AddToCart(product))
    }
}
