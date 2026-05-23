package com.example.productsStore.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.productsStore.domain.model.CartItem
import com.example.productsStore.domain.model.ProductDetail

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val productId: Long,
    val title: String,
    val price: Double,
    val thumbnail: String,
    val quantity: Int,
)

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
