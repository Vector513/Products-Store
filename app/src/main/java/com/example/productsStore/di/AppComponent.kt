package com.example.productsStore.di

import android.content.Context
import com.example.productsStore.domain.CartRepository
import com.example.productsStore.domain.ReminderRepository
import com.example.productsStore.domain.ReminderScheduler
import com.example.productsStore.ui.cart.CartViewModel
import com.example.productsStore.ui.productdetail.ProductDetailViewModel
import com.example.productsStore.ui.productlist.ProductsListViewModel
import dagger.BindsInstance
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(modules = [
    NetworkModule::class,
    DatabaseModule::class,
    DataStoreModule::class,
    NotificationModule::class,
    RepositoryModule::class,
    CoroutineModule::class
])
interface AppComponent {

    @Component.Factory
    interface Factory {
        fun create(@BindsInstance context: Context): AppComponent
    }

    fun productsListViewModelFactory(): ProductsListViewModel.Factory
    fun productDetailViewModelFactory(): ProductDetailViewModel.Factory
    fun cartViewModel(): CartViewModel

    fun cartRepository(): CartRepository
    fun reminderRepository(): ReminderRepository
    fun reminderScheduler(): ReminderScheduler
}
