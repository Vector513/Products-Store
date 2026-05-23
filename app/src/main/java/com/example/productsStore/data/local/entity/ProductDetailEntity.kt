package com.example.productsStore.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.productsStore.domain.model.ProductDetail

@Entity(tableName = "product_details")
data class ProductDetailEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val description: String,
    val rating: Double,
    val price: Double,
    val weight: Double,
    val availabilityStatus: String,
    val warrantyInformation: String,
    val thumbnail: String,
    val cachedAt: String,
)

fun ProductDetail.toEntity(cachedAt: String) = ProductDetailEntity(
    id = id,
    title = title,
    description = description,
    rating = rating,
    price = price,
    weight = weight,
    availabilityStatus = availabilityStatus,
    warrantyInformation = warrantyInformation,
    thumbnail = thumbnail,
    cachedAt = cachedAt,
)

fun ProductDetailEntity.toDomain() = ProductDetail(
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
