package com.example.productsStore.di

import com.example.productsStore.data.CartRepositoryImpl
import com.example.productsStore.data.ProductsRepositoryImpl
import com.example.productsStore.data.ReminderRepositoryImpl
import com.example.productsStore.data.ReminderSchedulerImpl
import com.example.productsStore.domain.CartRepository
import com.example.productsStore.domain.ProductsRepository
import com.example.productsStore.domain.ReminderRepository
import com.example.productsStore.domain.ReminderScheduler
import dagger.Binds
import dagger.Module
import javax.inject.Singleton

@Module
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindProductsRepository(impl: ProductsRepositoryImpl): ProductsRepository

    @Binds
    @Singleton
    abstract fun bindCartRepository(impl: CartRepositoryImpl): CartRepository

    @Binds
    @Singleton
    abstract fun bindReminderRepository(impl: ReminderRepositoryImpl): ReminderRepository

    @Binds
    @Singleton
    abstract fun bindReminderScheduler(impl: ReminderSchedulerImpl): ReminderScheduler
}
