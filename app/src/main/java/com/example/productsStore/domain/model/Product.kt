package com.example.productsStore.domain.model

data class Product(
    val id: Long,
    val title: String,
    val price: Double,
    val brand: String?,
)
