package com.example.productsStore.ui.productdetail

import com.example.productsStore.domain.model.ProductDetail

sealed interface ProductDetailCommand {
    data class LoadDetail(val productId: Long) : ProductDetailCommand
    data class RefreshDetail(val productId: Long) : ProductDetailCommand
    data class AddToCart(val product: ProductDetail) : ProductDetailCommand
}
