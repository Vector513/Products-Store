package com.example.productsStore.data.remote.dto

import com.example.productsStore.domain.model.ProductDetail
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

fun ProductDetailDto.toDomain() = ProductDetail(
    id = id,
    title = title,
    description = description,
    rating = rating,
    price = price,
    weight = weight,
    availabilityStatus = availabilityStatus,
    warrantyInformation = warrantyInformation,
    thumbnail = thumbnail,
)
