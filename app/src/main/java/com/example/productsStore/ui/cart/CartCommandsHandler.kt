package com.example.productsStore.ui.cart

import com.example.productsStore.domain.CartRepository
import com.example.productsStore.domain.ReminderManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapMerge
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import ru.tinkoff.kotea.core.CommandsFlowHandler

class CartCommandsHandler(
    private val cartRepository: CartRepository,
    private val reminderManager: ReminderManager,
) : CommandsFlowHandler<CartCommand, CartEvent> {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun handle(commands: Flow<CartCommand>): Flow<CartEvent> =
        commands.flatMapMerge { command ->
            when (command) {
                CartCommand.ObserveCart -> cartRepository.observeCartItems()
                    .map { CartEvent.Internal.CartUpdated(it) }

                CartCommand.ClearCart -> flow { cartRepository.clearCart() }

                CartCommand.LoadReminderState -> reminderManager.observeEnabled()
                    .map { CartEvent.Internal.ReminderStateLoaded(it) }

                is CartCommand.SetReminder -> flow {
                    reminderManager.setEnabled(command.enabled)
                }
            }
        }
}
