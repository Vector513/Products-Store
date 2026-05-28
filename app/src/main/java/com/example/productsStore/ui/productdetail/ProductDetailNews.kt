package com.example.productsStore.ui.productdetail

sealed interface ProductDetailNews {
    data object AddedToCart : ProductDetailNews
}
