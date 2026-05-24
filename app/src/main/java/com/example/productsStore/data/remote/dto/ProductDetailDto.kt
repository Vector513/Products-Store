package com.example.productsStore.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ProductDetailDto(
    val id: Long,
    val title: String,
    val description: String = "",
    val rating: Double = 0.0,
    val price: Double = 0.0,
    val weight: Double = 0.0,
    val availabilityStatus: String = "",
    val warrantyInformation: String = "",
    val thumbnail: String = "",
)
