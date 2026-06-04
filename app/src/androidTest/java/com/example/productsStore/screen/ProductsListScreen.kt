package com.example.productsStore.screen

import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import io.github.kakaocup.compose.node.element.ComposeScreen
import io.github.kakaocup.compose.node.element.KNode

class ProductsListScreen(semanticsProvider: SemanticsNodeInteractionsProvider) :
    ComposeScreen<ProductsListScreen>(semanticsProvider = semanticsProvider) {

    val openCartButton: KNode = child {
        hasContentDescription("Open cart")
    }

    fun productByTitle(title: String): KNode = child {
        hasText(title)
    }
}
