package com.example.productsStore.screen

import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import io.github.kakaocup.compose.node.element.ComposeScreen
import io.github.kakaocup.compose.node.element.KNode

class CartScreen(semanticsProvider: SemanticsNodeInteractionsProvider) :
    ComposeScreen<CartScreen>(semanticsProvider = semanticsProvider) {

    val clearCartButton: KNode = child {
        hasText("Clear cart")
    }
}
