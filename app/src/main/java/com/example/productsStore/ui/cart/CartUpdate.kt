package com.example.productsStore.ui.cart

import ru.tinkoff.kotea.core.dsl.DslUpdate

class CartUpdate : DslUpdate<CartState, CartEvent, CartCommand, CartNews>() {

    override fun NextBuilder.update(event: CartEvent) {
        when (event) {
            CartEvent.Ui.ClearCart -> commands(CartCommand.ClearCart)

            is CartEvent.Ui.ProductClicked ->
                news(CartNews.OpenProductDetail(event.productId))

            is CartEvent.Ui.ReminderToggled -> {
                state { copy(reminderEnabled = event.enabled) }
                commands(CartCommand.SetReminder(event.enabled))
            }

            is CartEvent.Internal.CartUpdated ->
                state { copy(items = event.items, isLoading = false) }

            is CartEvent.Internal.ReminderStateLoaded ->
                state { copy(reminderEnabled = event.enabled) }
        }
    }
}
