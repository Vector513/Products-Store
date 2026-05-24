package com.example.productsStore.data.mapper

import com.example.productsStore.data.local.entity.ProductDetailEntity
import com.example.productsStore.data.remote.dto.ProductDetailDto
import com.example.productsStore.data.remote.dto.ProductDto
import com.example.productsStore.domain.model.Product
import com.example.productsStore.domain.model.ProductDetail

fun ProductDto.toDomain() = Product(
    id = id,
    title = title,
    price = price,
    brand = brand,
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
