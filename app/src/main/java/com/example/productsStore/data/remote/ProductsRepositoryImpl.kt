package com.example.productsStore.data.remote

import com.example.productsStore.data.remote.api.ProductsApi
import com.example.productsStore.data.remote.dto.toDomain
import com.example.productsStore.domain.ProductsRepository
import com.example.productsStore.domain.model.Product
import com.example.productsStore.domain.model.ProductDetail

class ProductsRepositoryImpl(
    private val api: ProductsApi,
) : ProductsRepository {

    override suspend fun getProducts(limit: Int, skip: Int): List<Product> =
        api.getProducts(limit = limit, skip = skip).products.map { it.toDomain() }

    override suspend fun getProductDetail(id: Long): ProductDetail =
        api.getProductDetail(id).toDomain()
}
