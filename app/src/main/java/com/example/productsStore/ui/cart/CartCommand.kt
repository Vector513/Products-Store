package com.example.productsStore.ui.cart

sealed interface CartCommand {
    data object ObserveCart : CartCommand
    data object ClearCart : CartCommand
    data object LoadReminderState : CartCommand
    data class SetReminder(val enabled: Boolean) : CartCommand
}
