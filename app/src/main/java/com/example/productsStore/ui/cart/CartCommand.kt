package com.example.productsStore.ui.cart

sealed interface CartCommand {

    sealed interface Data : CartCommand {
        data object ObserveCart : Data
        data object LoadReminderState : Data
        data class SetReminder(val enabled: Boolean) : Data
    }

    sealed interface Countdown : CartCommand {
        data object Start : Countdown
        data object Cancel : Countdown
        data object Observe : Countdown
    }
}
