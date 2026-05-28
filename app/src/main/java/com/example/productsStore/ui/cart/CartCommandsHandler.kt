package com.example.productsStore.ui.cart

import com.example.productsStore.domain.CartRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapMerge
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import ru.tinkoff.kotea.core.CommandsFlowHandler

class CartCommandsHandler(
    private val cartRepository: CartRepository,
) : CommandsFlowHandler<CartCommand, CartEvent> {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun handle(commands: Flow<CartCommand>): Flow<CartEvent> =
        commands.flatMapMerge { command ->
            when (command) {
                CartCommand.ObserveCart -> cartRepository.observeCartItems()
                    .map { CartEvent.Internal.CartUpdated(it) }

                CartCommand.ClearCart -> flow { cartRepository.clearCart() }
            }
        }
}
