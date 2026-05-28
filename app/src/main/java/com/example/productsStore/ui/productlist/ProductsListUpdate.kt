package com.example.productsStore.ui.productlist

import ru.tinkoff.kotea.core.dsl.DslUpdate

class ProductsListUpdate :
    DslUpdate<ProductsListState, ProductsListEvent, ProductsListCommand, ProductsListNews>() {

    override fun NextBuilder.update(event: ProductsListEvent) {
        when (event) {
            ProductsListEvent.Ui.Retry -> handleRetry()
            ProductsListEvent.Ui.Refresh -> handleRefresh()
            ProductsListEvent.Ui.LoadMore -> handleLoadMore()
            is ProductsListEvent.Ui.ProductClicked ->
                news(ProductsListNews.OpenProductDetail(event.productId))

            ProductsListEvent.Ui.CartClicked -> news(ProductsListNews.OpenCart)

            is ProductsListEvent.Internal.InitialPageLoaded -> state {
                copy(
                    products = event.products,
                    isInitialLoading = false,
                    hasReachedEnd = event.products.size < pageSize,
                )
            }

            is ProductsListEvent.Internal.InitialPageFailed -> state {
                copy(
                    isInitialLoading = false,
                    initialErrorMessage = event.message,
                )
            }

            is ProductsListEvent.Internal.RefreshSucceeded -> state {
                copy(
                    products = event.products,
                    isRefreshing = false,
                    hasReachedEnd = event.products.size < pageSize,
                )
            }

            is ProductsListEvent.Internal.RefreshFailed -> state {
                copy(
                    isRefreshing = false,
                    initialErrorMessage = event.message,
                )
            }

            is ProductsListEvent.Internal.NextPageLoaded -> state {
                copy(
                    products = products + event.products,
                    isLoadingMore = false,
                    hasReachedEnd = event.products.size < pageSize,
                )
            }

            is ProductsListEvent.Internal.NextPageFailed -> state {
                copy(
                    isLoadingMore = false,
                    loadMoreErrorMessage = event.message,
                )
            }
        }
    }

    private fun NextBuilder.handleRetry() {
        if (state.isInitialLoading) return
        state { copy(isInitialLoading = true, initialErrorMessage = null) }
        commands(ProductsListCommand.LoadInitial(state.pageSize))
    }

    private fun NextBuilder.handleRefresh() {
        if (state.isRefreshing) return
        state { copy(isRefreshing = true, initialErrorMessage = null) }
        commands(ProductsListCommand.Refresh(state.pageSize))
    }

    private fun NextBuilder.handleLoadMore() {
        val canLoadMore = !state.isLoadingMore &&
            !state.isInitialLoading &&
            !state.isRefreshing &&
            !state.hasReachedEnd
        if (!canLoadMore) return
        state { copy(isLoadingMore = true, loadMoreErrorMessage = null) }
        commands(
            ProductsListCommand.LoadMore(
                skip = state.products.size,
                pageSize = state.pageSize,
            ),
        )
    }
}
