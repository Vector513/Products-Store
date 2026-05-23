package com.example.productsStore.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.productsStore.data.local.dao.ProductDetailDao
import com.example.productsStore.data.local.entity.ProductDetailEntity

@Database(
    entities = [ProductDetailEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDetailDao(): ProductDetailDao
}
