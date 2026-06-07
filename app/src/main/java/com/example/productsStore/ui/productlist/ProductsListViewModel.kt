package com.example.productsStore.ui.productlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.productsStore.domain.CartRepository
import com.example.productsStore.domain.ProductsRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import ru.tinkoff.kotea.core.KoteaStore
import ru.tinkoff.kotea.core.Store

class ProductsListViewModel @AssistedInject constructor(
    repository: ProductsRepository,
    cartRepository: CartRepository,
    @Assisted pageSize: Int,
) : ViewModel() {

    private val store: Store<ProductsListState, ProductsListEvent.Ui, ProductsListNews> =
        KoteaStore<
            ProductsListState,
            ProductsListEvent,
            ProductsListEvent.Ui,
            ProductsListCommand,
            ProductsListNews,
            >(
            initialState = ProductsListState(
                isInitialLoading = true,
                pageSize = pageSize,
                loadMoreThreshold = (pageSize / 4).coerceAtLeast(1),
            ),
            initialCommands = listOf(
                ProductsListCommand.Load.Products(pageSize, isRefresh = false),
                ProductsListCommand.ObserveCart,
            ),
            commandsFlowHandlers = listOf(
                ProductsListCommandsHandler(repository),
                CartCountCommandsHandler(cartRepository),
            ),
            update = ProductsListUpdate(),
        ).also { it.launchIn(viewModelScope) }

    val state: StateFlow<ProductsListState> = store.state
    val news: Flow<ProductsListNews> = store.news

    fun dispatch(event: ProductsListEvent.Ui) = store.dispatch(event)

    @AssistedFactory
    interface Factory {
        fun create(pageSize: Int): ProductsListViewModel
    }
}
