package com.example.productsStore.ui.cart

import com.example.productsStore.domain.PendingCartClear
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.transform
import ru.tinkoff.kotea.core.CommandsFlowHandler

class ClearCountdownCommandsHandler(
    private val pendingCartClear: PendingCartClear,
) : CommandsFlowHandler<CartCommand, CartEvent> {

    override fun handle(commands: Flow<CartCommand>): Flow<CartEvent> =
        commands.filterIsInstance<CartCommand.Countdown>().transform { command ->
            when (command) {
                CartCommand.Countdown.Start -> pendingCartClear.schedule()
                CartCommand.Countdown.Cancel -> pendingCartClear.cancel()
            }
        }
}
