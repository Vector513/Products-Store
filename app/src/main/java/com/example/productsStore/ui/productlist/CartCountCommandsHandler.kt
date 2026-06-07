package com.example.productsStore.ui.productlist

import com.example.productsStore.domain.CartRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import ru.tinkoff.kotea.core.CommandsFlowHandler

class CartCountCommandsHandler(
    private val cartRepository: CartRepository,
) : CommandsFlowHandler<ProductsListCommand, ProductsListEvent> {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun handle(commands: Flow<ProductsListCommand>): Flow<ProductsListEvent> =
        commands.filterIsInstance<ProductsListCommand.ObserveCart>().flatMapLatest {
            cartRepository.observeCartItems().map { items ->
                ProductsListEvent.Internal.CartCountUpdated(items.sumOf { it.quantity })
            }
        }
}
