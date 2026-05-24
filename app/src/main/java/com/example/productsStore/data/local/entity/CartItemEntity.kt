package com.example.productsStore.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val productId: Long,
    val title: String,
    val price: Double,
    val thumbnail: String,
    val quantity: Int,
)
