package com.example.productsStore

import android.app.Application
import com.example.productsStore.di.AppComponent
import com.example.productsStore.di.DaggerAppComponent

class ProductsApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        appComponent = DaggerAppComponent.factory().create(applicationContext)
    }

    companion object {
        lateinit var appComponent: AppComponent
            private set
    }
}
