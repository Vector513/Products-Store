package com.example.productsStore.data.remote.api

import com.example.productsStore.data.remote.dto.ProductDetailDto
import com.example.productsStore.data.remote.dto.ProductsResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

private const val LIST_SELECT_FIELDS = "id,title,price,brand"

interface ProductsApi {

    @GET("products")
    suspend fun getProducts(
        @Query("limit") limit: Int,
        @Query("skip") skip: Int,
        @Query("select") select: String = LIST_SELECT_FIELDS,
    ): ProductsResponseDto

    @GET("products/{id}")
    suspend fun getProductDetail(@Path("id") id: Long): ProductDetailDto
}
