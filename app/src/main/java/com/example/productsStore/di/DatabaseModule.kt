package com.example.productsStore.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.productsStore.data.CartRepositoryImpl
import com.example.productsStore.data.local.AppDatabase
import com.example.productsStore.data.local.dao.CartDao
import com.example.productsStore.data.local.dao.ProductDetailDao
import com.example.productsStore.domain.CartRepository
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

private const val DATABASE_NAME = "products.db"

private val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS cart_items (
                productId INTEGER NOT NULL PRIMARY KEY,
                title TEXT NOT NULL,
                price REAL NOT NULL,
                thumbnail TEXT NOT NULL,
                quantity INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }
}

@Module
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, DATABASE_NAME)
            .addMigrations(MIGRATION_1_2)
            .build()

    @Provides
    fun provideProductDetailDao(database: AppDatabase): ProductDetailDao =
        database.productDetailDao()

    @Provides
    fun provideCartDao(database: AppDatabase): CartDao = database.cartDao()

    @Provides
    @Singleton
    fun provideCartRepository(cartDao: CartDao): CartRepository = CartRepositoryImpl(cartDao)
}
