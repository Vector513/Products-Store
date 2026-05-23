package com.example.productsStore.di

import android.content.Context
import androidx.room.Room
import com.example.productsStore.data.local.AppDatabase
import com.example.productsStore.data.local.dao.ProductDetailDao
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

private const val DATABASE_NAME = "products.db"

@Module
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, DATABASE_NAME).build()

    @Provides
    fun provideProductDetailDao(database: AppDatabase): ProductDetailDao =
        database.productDetailDao()
}
