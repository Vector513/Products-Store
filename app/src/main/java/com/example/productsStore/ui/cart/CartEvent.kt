package com.example.productsStore.ui.cart

import com.example.productsStore.domain.model.CartItem

sealed interface CartEvent {

    sealed interface Ui : CartEvent {
        data object ClearCartClicked : Ui
        data object UndoClearClicked : Ui
        data class ProductClicked(val productId: Long) : Ui
        data class ReminderToggled(val enabled: Boolean) : Ui
        data class NotificationPermissionResultReceived(val granted: Boolean) : Ui
        data class NotificationPermissionRechecked(val granted: Boolean) : Ui
    }

    sealed interface Internal : CartEvent {
        data class CartUpdated(val items: List<CartItem>) : Internal
        data class ReminderStateLoaded(val enabled: Boolean) : Internal
        data class PendingClearChanged(val remainingMillis: Long?) : Internal
    }
}
