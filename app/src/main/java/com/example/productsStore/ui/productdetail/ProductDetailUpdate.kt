package com.example.productsStore.ui.productdetail

import ru.tinkoff.kotea.core.dsl.DslUpdate

class ProductDetailUpdate :
    DslUpdate<ProductDetailState, ProductDetailEvent, ProductDetailCommand, ProductDetailNews>() {

    override fun NextBuilder.update(event: ProductDetailEvent) {
        when (event) {
            ProductDetailEvent.Ui.Retry -> handleRetry()
            ProductDetailEvent.Ui.Refresh -> handleRefresh()
            ProductDetailEvent.Ui.AddToCart -> handleAddToCart()

            is ProductDetailEvent.Internal.DetailLoaded -> state {
                if (event.isRefresh) {
                    copy(
                        isRefreshing = false,
                        product = event.detail,
                        isStale = event.isStale,
                        errorMessage = null,
                    )
                } else {
                    copy(
                        isLoading = false,
                        product = event.detail,
                        isStale = event.isStale,
                        errorMessage = null,
                    )
                }
            }

            is ProductDetailEvent.Internal.DetailFailed -> state {
                if (event.isRefresh) {
                    copy(
                        isRefreshing = false,
                        product = null,
                        isStale = false,
                        errorMessage = event.message,
                    )
                } else {
                    copy(
                        isLoading = false,
                        product = null,
                        isStale = false,
                        errorMessage = event.message,
                    )
                }
            }

            ProductDetailEvent.Internal.AddedToCart -> news(ProductDetailNews.AddedToCart)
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
