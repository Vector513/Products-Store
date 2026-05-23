package com.example.productsStore.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.productsStore.data.local.dao.CartDao
import com.example.productsStore.data.local.dao.ProductDetailDao
import com.example.productsStore.data.local.entity.CartItemEntity
import com.example.productsStore.data.local.entity.ProductDetailEntity

@Database(
    entities = [ProductDetailEntity::class, CartItemEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDetailDao(): ProductDetailDao
    abstract fun cartDao(): CartDao
}
