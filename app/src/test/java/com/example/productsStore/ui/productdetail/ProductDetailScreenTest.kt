package com.example.productsStore.ui.productdetail

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import com.example.productsStore.domain.model.ProductDetail
import com.example.productsStore.ui.theme.ProductsStoreTheme
import kotlinx.coroutines.flow.emptyFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ProductDetailScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun productDetail(thumbnail: String) = ProductDetail(
        id = 1,
        title = "Mascara",
        description = "desc",
        rating = 4.5,
        price = 9.99,
        weight = 1.0,
        availabilityStatus = "In Stock",
        warrantyInformation = "1 month",
        thumbnail = thumbnail,
    )

    private fun setContent(product: ProductDetail) {
        composeRule.setContent {
            ProductsStoreTheme {
                ProductDetailScreen(
                    state = ProductDetailState(productId = 1, isLoading = false, product = product),
                    news = emptyFlow(),
                    onEvent = {},
                    onBackClick = {},
                )
            }
        }
    }

    @Test
    fun `product image is shown when thumbnail url is set`() {
        setContent(productDetail("https://img/1"))

        composeRule.onAllNodesWithTag(ProductDetailTestTags.IMAGE, useUnmergedTree = true)
            .assertCountEquals(1)
    }

    @Test
    fun `product image is hidden when thumbnail url is blank`() {
        setContent(productDetail(""))

        composeRule.onAllNodesWithTag(ProductDetailTestTags.IMAGE, useUnmergedTree = true)
            .assertCountEquals(0)
    }
}
