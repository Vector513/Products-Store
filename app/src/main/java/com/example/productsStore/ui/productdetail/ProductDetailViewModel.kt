package com.example.productsStore.ui.productdetail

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

class ProductDetailViewModel @AssistedInject constructor(
    productsRepository: ProductsRepository,
    cartRepository: CartRepository,
    @Assisted productId: Long,
) : ViewModel() {

    private val store: Store<ProductDetailState, ProductDetailEvent.Ui, ProductDetailNews> =
        KoteaStore<
            ProductDetailState,
            ProductDetailEvent,
            ProductDetailEvent.Ui,
            ProductDetailCommand,
            ProductDetailNews,
            >(
            initialState = ProductDetailState(productId = productId),
            initialCommands = listOf(ProductDetailCommand.LoadDetail(productId, isRefresh = false)),
            commandsFlowHandlers = listOf(
                ProductDetailCommandsHandler(productsRepository, cartRepository),
            ),
            update = ProductDetailUpdate(),
        ).also { it.launchIn(viewModelScope) }

    val state: StateFlow<ProductDetailState> = store.state
    val news: Flow<ProductDetailNews> = store.news

    fun dispatch(event: ProductDetailEvent.Ui) = store.dispatch(event)

    @AssistedFactory
    interface Factory {
        fun create(productId: Long): ProductDetailViewModel
    }
}
