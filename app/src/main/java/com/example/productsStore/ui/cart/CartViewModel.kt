package com.example.productsStore.ui.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.productsStore.domain.CartRepository
import com.example.productsStore.domain.PendingCartClear
import com.example.productsStore.domain.ReminderManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import ru.tinkoff.kotea.core.KoteaStore
import ru.tinkoff.kotea.core.Store
import javax.inject.Inject

class CartViewModel @Inject constructor(
    cartRepository: CartRepository,
    reminderManager: ReminderManager,
    pendingCartClear: PendingCartClear,
) : ViewModel() {

    private val store: Store<CartState, CartEvent.Ui, CartNews> =
        KoteaStore<CartState, CartEvent, CartEvent.Ui, CartCommand, CartNews>(
            initialState = CartState(),
            initialCommands = listOf(
                CartCommand.Data.ObserveCart,
                CartCommand.Data.LoadReminderState,
                CartCommand.Countdown.Observe,
            ),
            commandsFlowHandlers = listOf(
                CartCommandsHandler(cartRepository, reminderManager),
                ClearCountdownCommandsHandler(pendingCartClear),
            ),
            update = CartUpdate(),
        ).also { it.launchIn(viewModelScope) }

    val state: StateFlow<CartState> = store.state
    val news: Flow<CartNews> = store.news

    fun dispatch(event: CartEvent.Ui) = store.dispatch(event)
}
