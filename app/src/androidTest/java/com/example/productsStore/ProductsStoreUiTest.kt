package com.example.productsStore

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.productsStore.di.NetworkConfig
import com.example.productsStore.mock.ProductsMockApi
import com.example.productsStore.screen.CartScreen
import com.example.productsStore.screen.ProductDetailScreen
import com.example.productsStore.screen.ProductsListScreen
import com.example.productsStore.ui.MainActivity
import com.example.productsStore.ui.cart.CartTestTags
import com.kaspersky.components.composesupport.config.withComposeSupport
import com.kaspersky.kaspresso.kaspresso.Kaspresso
import com.kaspersky.kaspresso.testcases.api.testcase.TestCase
import io.github.kakaocup.compose.node.element.ComposeScreen.Companion.onComposeScreen
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.AfterClass
import org.junit.Before
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProductsStoreUiTest : TestCase(kaspressoBuilder = Kaspresso.Builder.withComposeSupport()) {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun resetCart() {
        runBlocking { ProductsApplication.appComponent.cartRepository().clearCart() }
    }

    @After
    fun clearCartAfter() {
        runBlocking { ProductsApplication.appComponent.cartRepository().clearCart() }
    }

    @Test
    fun productImageIsShownWhenUrlIsSet() = run {
        step("Open a product whose detail has a thumbnail URL") {
            openProductDetail(ProductsMockApi.PRODUCT_WITH_IMAGE_ID)
        }
        step("Detail image is displayed") {
            onComposeScreen<ProductDetailScreen>(composeTestRule) {
                image { assertIsDisplayed() }
            }
        }
    }

    @Test
    fun productImageIsHiddenWhenUrlIsAbsent() = run {
        step("Open a product whose detail has a blank thumbnail URL") {
            openProductDetail(ProductsMockApi.PRODUCT_WITHOUT_IMAGE_ID)
        }
        step("Detail image does not exist") {
            onComposeScreen<ProductDetailScreen>(composeTestRule) {
                image { assertDoesNotExist() }
            }
        }
    }

    @Test
    fun clearCartButtonIsHiddenWhenCartIsEmpty() = run {
        step("Open the (empty) cart from the products list") {
            onComposeScreen<ProductsListScreen>(composeTestRule) {
                openCartButton { performClick() }
            }
        }
        step("Clear cart button is not shown") {
            onComposeScreen<CartScreen>(composeTestRule) {
                clearCartButton { assertDoesNotExist() }
            }
        }
    }

    @Test
    fun clearCartButtonIsShownWhenCartHasItems() = run {
        step("Add a product to the cart") {
            addProductToCart(ProductsMockApi.CART_PRODUCT_A_ID)
        }
        step("Open the cart") {
            onComposeScreen<ProductsListScreen>(composeTestRule) {
                openCartButton { performClick() }
            }
        }
        step("Clear cart button is shown") {
            onComposeScreen<CartScreen>(composeTestRule) {
                clearCartButton { assertIsDisplayed() }
            }
        }
    }

    @Test
    fun cartShowsCorrectNumberOfItems() = run {
        step("Add two distinct products to the cart") {
            addProductToCart(ProductsMockApi.CART_PRODUCT_A_ID)
            addProductToCart(ProductsMockApi.CART_PRODUCT_B_ID)
        }
        step("Open the cart") {
            onComposeScreen<ProductsListScreen>(composeTestRule) {
                openCartButton { performClick() }
            }
        }
        step("Cart shows exactly two rows") {
            composeTestRule.onAllNodesWithTag(CartTestTags.ITEM, useUnmergedTree = true)
                .assertCountEquals(2)
        }
    }

    private fun openProductDetail(productId: Long) {
        val title = requireNotNull(ProductsMockApi.titles[productId])
        onComposeScreen<ProductsListScreen>(composeTestRule) {
            productByTitle(title).invoke {
                assertIsDisplayed()
                performClick()
            }
        }
    }

    private fun addProductToCart(productId: Long) {
        openProductDetail(productId)
        onComposeScreen<ProductDetailScreen>(composeTestRule) {
            addToCartButton {
                assertIsDisplayed()
                performClick()
            }
            backButton { performClick() }
        }
    }

    companion object {

        private lateinit var server: MockWebServer

        @BeforeClass
        @JvmStatic
        fun startServer() {
            server = MockWebServer().apply {
                dispatcher = ProductsMockApi.dispatcher { url("/").toString() }
                start()
            }

            NetworkConfig.baseUrl = server.url("/").toString()
        }

        @AfterClass
        @JvmStatic
        fun stopServer() {
            server.shutdown()
        }
    }
}
