package com.example.productsStore.ui.cart

import ru.tinkoff.kotea.core.dsl.DslUpdate

class CartUpdate : DslUpdate<CartState, CartEvent, CartCommand, CartNews>() {

    override fun NextBuilder.update(event: CartEvent) {
        when (event) {
            CartEvent.Ui.ClearCart -> commands(CartCommand.ClearCart)

            is CartEvent.Ui.ProductClicked ->
                news(CartNews.OpenProductDetail(event.productId))

            is CartEvent.Ui.ReminderToggled ->
                when {
                    !event.enabled -> {
                        state { copy(reminderEnabled = false) }
                        commands(CartCommand.SetReminder(enabled = false))
                    }
                    state.notificationPermissionGranted -> {
                        state { copy(reminderEnabled = true) }
                        commands(CartCommand.SetReminder(enabled = true))
                    }
                    else -> news(CartNews.RequestNotificationPermission)
                }

            is CartEvent.Ui.NotificationPermissionResultReceived ->
                if (event.granted) {
                    state { copy(notificationPermissionGranted = true, reminderEnabled = true) }
                    commands(CartCommand.SetReminder(enabled = true))
                } else {
                    state { copy(notificationPermissionGranted = false) }
                }

            is CartEvent.Ui.NotificationPermissionRechecked ->
                if (!event.granted && state.reminderEnabled) {
                    state { copy(notificationPermissionGranted = false, reminderEnabled = false) }
                    commands(CartCommand.SetReminder(enabled = false))
                } else {
                    state { copy(notificationPermissionGranted = event.granted) }
                }

            is CartEvent.Internal.CartUpdated ->
                state { copy(items = event.items, isLoading = false) }

            is CartEvent.Internal.ReminderStateLoaded ->
                state { copy(reminderEnabled = event.enabled) }
        }
    }
}
