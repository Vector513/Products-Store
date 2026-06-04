package com.example.productsStore.di

object NetworkConfig {

    private const val PRODUCTION_BASE_URL = "https://dummyjson.com/"

    @Volatile
    var baseUrl: String = PRODUCTION_BASE_URL
}
