package com.example.productsStore.di

import android.content.Context
import com.example.productsStore.domain.CartRepository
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
    RepositoryModule::class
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
}
