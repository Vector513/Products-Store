package com.example.productsStore.data.mapper

import com.example.productsStore.data.local.entity.CartItemEntity
import com.example.productsStore.domain.model.CartItem
import com.example.productsStore.domain.model.ProductDetail

fun CartItemEntity.toDomain() = CartItem(
    productId = productId,
    title = title,
    price = price,
    thumbnail = thumbnail,
    quantity = quantity,
)

fun CartItem.toEntity() = CartItemEntity(
    productId = productId,
    title = title,
    price = price,
    thumbnail = thumbnail,
    quantity = quantity,
)

fun ProductDetail.toCartItemEntity(quantity: Int = 1) = CartItemEntity(
    productId = id,
    title = title,
    price = price,
    thumbnail = thumbnail,
    quantity = quantity,
)
