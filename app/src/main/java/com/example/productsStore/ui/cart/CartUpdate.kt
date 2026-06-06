package com.example.productsStore.ui.cart

import com.example.productsStore.domain.ClearUndoTimeoutMillis
import ru.tinkoff.kotea.core.dsl.DslUpdate

class CartUpdate : DslUpdate<CartState, CartEvent, CartCommand, CartNews>() {

    override fun NextBuilder.update(event: CartEvent) {
        when (event) {
            CartEvent.Ui.ClearCartClicked ->
                if (state.items.isNotEmpty()) {
                    commands(CartCommand.Countdown.Start)
                } else {
                    Unit
                }

            CartEvent.Ui.UndoClearClicked -> {
                state { copy(clearing = false, undoable = false) }
                commands(CartCommand.Countdown.Cancel)
            }

            is CartEvent.Internal.PendingClearChanged -> {
                val remaining = event.remainingMillis
                if (remaining != null && remaining > 0) {
                    state {
                        copy(
                            clearing = true,
                            undoable = true,
                            undoStartProgress = remaining.toFloat() / ClearUndoTimeoutMillis,
                            undoRemainingMillis = remaining.toInt(),
                        )
                    }
                } else {
                    state { copy(undoable = false) }
                }
            }

            is CartEvent.Ui.ProductClicked ->
                news(CartNews.OpenProductDetail(event.productId))

            is CartEvent.Ui.ReminderToggled ->
                when {
                    !event.enabled -> {
                        state { copy(reminderEnabled = false) }
                        commands(CartCommand.Data.SetReminder(enabled = false))
                    }
                    state.notificationPermissionGranted -> {
                        state { copy(reminderEnabled = true) }
                        commands(CartCommand.Data.SetReminder(enabled = true))
                    }
                    else -> news(CartNews.RequestNotificationPermission)
                }

            is CartEvent.Ui.NotificationPermissionResultReceived ->
                if (event.granted) {
                    state { copy(notificationPermissionGranted = true, reminderEnabled = true) }
                    commands(CartCommand.Data.SetReminder(enabled = true))
                } else {
                    state { copy(notificationPermissionGranted = false) }
                }

            is CartEvent.Ui.NotificationPermissionRechecked ->
                if (!event.granted && state.reminderEnabled) {
                    state { copy(notificationPermissionGranted = false, reminderEnabled = false) }
                    commands(CartCommand.Data.SetReminder(enabled = false))
                } else {
                    state { copy(notificationPermissionGranted = event.granted) }
                }

            is CartEvent.Internal.CartUpdated ->
                state {
                    copy(
                        items = event.items,
                        isLoading = false,
                        clearing = clearing && event.items.isNotEmpty(),
                    )
                }

            is CartEvent.Internal.ReminderStateLoaded ->
                state { copy(reminderEnabled = event.enabled) }
        }
    }
}
