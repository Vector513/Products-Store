package com.example.productsStore.data.remote.dto

import com.example.productsStore.domain.model.Product
import kotlinx.serialization.Serializable

@Serializable
data class ProductDto(
    val id: Long,
    val title: String,
    val price: Double,
    val brand: String? = null,
)

fun ProductDto.toDomain() = Product(
    id = id,
    title = title,
    price = price,
    brand = brand,
)
