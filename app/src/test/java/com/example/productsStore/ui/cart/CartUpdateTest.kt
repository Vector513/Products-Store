package com.example.productsStore.ui.cart

import com.example.productsStore.domain.model.CartItem
import org.junit.Assert.assertEquals
import org.junit.Test

class CartUpdateTest {

    private val update = CartUpdate()

    private val defaultState = CartState()

    private fun cartItem(id: Long) = CartItem(
        productId = id,
        title = "Product $id",
        price = 9.99,
        thumbnail = "https://img/$id",
        quantity = 1,
    )

    @Test
    fun `CartUpdated replaces items in state`() {
        val items = listOf(cartItem(1), cartItem(2))

        val next = update.update(defaultState, CartEvent.Internal.CartUpdated(items))

        assertEquals(items, next.state!!.items)
    }

    @Test
    fun `CartUpdated clears loading flag`() {
        val state = defaultState.copy(isLoading = true)

        val next = update.update(state, CartEvent.Internal.CartUpdated(emptyList()))

        assertEquals(false, next.state!!.isLoading)
    }

    @Test
    fun `ClearCart sends ClearCart command`() {
        val next = update.update(defaultState, CartEvent.Ui.ClearCart)

        assertEquals(listOf(CartCommand.ClearCart), next.commands)
    }

    @Test
    fun `ClearCart does not modify state`() {
        val next = update.update(defaultState, CartEvent.Ui.ClearCart)

        assertEquals(defaultState, next.state)
    }

    @Test
    fun `ProductClicked emits OpenProductDetail news with correct id`() {
        val next = update.update(defaultState, CartEvent.Ui.ProductClicked(productId = 7L))

        assertEquals(listOf(CartNews.OpenProductDetail(7L)), next.news)
    }

    @Test
    fun `ProductClicked does not modify state`() {
        val next = update.update(defaultState, CartEvent.Ui.ProductClicked(productId = 7L))

        assertEquals(defaultState, next.state)
    }
}
