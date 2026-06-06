package com.example.productsStore.ui.cart

import com.example.productsStore.domain.PendingCartClear
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flatMapMerge
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import ru.tinkoff.kotea.core.CommandsFlowHandler

class ClearCountdownCommandsHandler(
    private val pendingCartClear: PendingCartClear,
) : CommandsFlowHandler<CartCommand, CartEvent> {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun handle(commands: Flow<CartCommand>): Flow<CartEvent> =
        commands.filterIsInstance<CartCommand.Countdown>().flatMapMerge { command ->
            when (command) {
                CartCommand.Countdown.Start -> flow<CartEvent> { pendingCartClear.schedule() }
                CartCommand.Countdown.Cancel -> flow<CartEvent> { pendingCartClear.cancel() }
                CartCommand.Countdown.Observe -> pendingCartClear.observeRemaining().map { remaining ->
                    CartEvent.Internal.PendingClearChanged(remaining)
                }
            }
        }
}
