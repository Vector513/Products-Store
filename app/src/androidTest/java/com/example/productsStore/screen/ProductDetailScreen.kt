package com.example.productsStore.screen

import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import com.example.productsStore.ui.productdetail.ProductDetailTestTags
import io.github.kakaocup.compose.node.element.ComposeScreen
import io.github.kakaocup.compose.node.element.KNode

class ProductDetailScreen(semanticsProvider: SemanticsNodeInteractionsProvider) :
    ComposeScreen<ProductDetailScreen>(semanticsProvider = semanticsProvider) {

    val image: KNode = child {
        hasTestTag(ProductDetailTestTags.IMAGE)
    }

    val addToCartButton: KNode = child {
        hasText("Add to cart")
    }

    val backButton: KNode = child {
        hasContentDescription("Back")
    }
}
