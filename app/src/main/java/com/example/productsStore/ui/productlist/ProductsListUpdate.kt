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

            is ProductsListEvent.Internal.ProductsLoaded -> state {
                if (event.isRefresh) {
                    copy(
                        products = event.products,
                        isRefreshing = false,
                        lastPageSize = event.products.size,
                    )
                } else {
                    copy(
                        products = event.products,
                        isInitialLoading = false,
                        lastPageSize = event.products.size,
                    )
                }
            }

            is ProductsListEvent.Internal.ProductsLoadFailed -> state {
                if (event.isRefresh) {
                    copy(
                        isRefreshing = false,
                        initialErrorMessage = event.message,
                    )
                } else {
                    copy(
                        isInitialLoading = false,
                        initialErrorMessage = event.message,
                    )
                }
            }

            is ProductsListEvent.Internal.NextPageLoaded -> state {
                copy(
                    products = products + event.products,
                    isLoadingMore = false,
                    lastPageSize = event.products.size,
                )
            }

            is ProductsListEvent.Internal.NextPageFailed -> state {
                copy(
                    isLoadingMore = false,
                    loadMoreErrorMessage = event.message,
                )
            }

            is ProductsListEvent.Internal.CartCountUpdated -> state {
                copy(cartItemCount = event.count)
            }
        }
    }

    private fun NextBuilder.handleRetry() {
        if (state.isInitialLoading) return
        state { copy(isInitialLoading = true, initialErrorMessage = null) }
        commands(ProductsListCommand.Load.Products(state.pageSize, isRefresh = false))
    }

    private fun NextBuilder.handleRefresh() {
        if (state.isRefreshing) return
        state { copy(isRefreshing = true, initialErrorMessage = null) }
        commands(ProductsListCommand.Load.Products(state.pageSize, isRefresh = true))
    }

    private fun NextBuilder.handleLoadMore() {
        val canLoadMore = !state.isLoadingMore &&
            !state.isInitialLoading &&
            !state.isRefreshing &&
            !state.hasReachedEnd
        if (!canLoadMore) return
        state { copy(isLoadingMore = true, loadMoreErrorMessage = null) }
        commands(
            ProductsListCommand.Load.More(
                skip = state.products.size,
                pageSize = state.pageSize,
            ),
        )
    }
}
