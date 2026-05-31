package com.example.productsStore.ui.cart

import android.content.Context
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import com.example.productsStore.R
import com.example.productsStore.domain.model.CartItem
import com.example.productsStore.ui.theme.ProductsStoreTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CartScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun cartItem(id: Long, thumbnail: String, quantity: Int = 1) = CartItem(
        productId = id,
        title = "Product $id",
        price = 9.99,
        thumbnail = thumbnail,
        quantity = quantity,
    )

    private fun setContent(state: CartState) {
        composeRule.setContent {
            ProductsStoreTheme {
                CartScreen(state = state, onEvent = {}, onBackClick = {})
            }
        }
    }

    @Test
    fun `clear cart button is shown when cart has items`() {
        setContent(CartState(items = listOf(cartItem(1, "https://img/1")), isLoading = false))

        composeRule.onNodeWithText(context.getString(R.string.cart_clear)).assertExists()
    }

    @Test
    fun `clear cart button is hidden when cart is empty`() {
        setContent(CartState(items = emptyList(), isLoading = false))

        composeRule.onNodeWithText(context.getString(R.string.cart_clear)).assertDoesNotExist()
    }

    @Test
    fun `cart list shows a row per item`() {
        val items = listOf(
            cartItem(1, "https://img/1"),
            cartItem(2, "https://img/2"),
            cartItem(3, "https://img/3"),
        )
        setContent(CartState(items = items, isLoading = false))

        composeRule.onAllNodesWithTag(CartTestTags.ITEM, useUnmergedTree = true)
            .assertCountEquals(items.size)
    }

    @Test
    fun `cart item shows its quantity`() {
        setContent(CartState(items = listOf(cartItem(1, "https://img/1", quantity = 3)), isLoading = false))

        composeRule.onNodeWithText(context.getString(R.string.cart_quantity, 3)).assertExists()
    }

    @Test
    fun `cart item image is shown when thumbnail url is set`() {
        setContent(CartState(items = listOf(cartItem(1, "https://img/1")), isLoading = false))

        composeRule.onAllNodesWithTag(CartTestTags.ITEM_IMAGE, useUnmergedTree = true)
            .assertCountEquals(1)
    }

    @Test
    fun `cart item image is hidden when thumbnail url is blank`() {
        setContent(CartState(items = listOf(cartItem(1, "")), isLoading = false))

        composeRule.onAllNodesWithTag(CartTestTags.ITEM_IMAGE, useUnmergedTree = true)
            .assertCountEquals(0)
    }
}
