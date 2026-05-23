package com.example.productsStore.domain

import com.example.productsStore.domain.model.Product
import com.example.productsStore.domain.model.ProductDetailResult

interface ProductsRepository {
    suspend fun getProducts(limit: Int, skip: Int): List<Product>
    suspend fun getProductDetail(id: Long): ProductDetailResult
}