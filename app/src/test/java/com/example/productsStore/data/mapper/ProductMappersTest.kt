package com.example.productsStore.data.mapper

import com.example.productsStore.data.local.entity.ProductDetailEntity
import com.example.productsStore.data.remote.dto.ProductDetailDto
import com.example.productsStore.data.remote.dto.ProductDto
import com.example.productsStore.domain.model.Product
import com.example.productsStore.domain.model.ProductDetail
import org.junit.Assert.assertEquals
import org.junit.Test

class ProductMappersTest {

    private val sampleDetail = ProductDetail(
        id = 7,
        title = "Eyeshadow Palette",
        description = "A rich palette",
        rating = 4.81,
        price = 19.99,
        weight = 3.5,
        availabilityStatus = "In Stock",
        warrantyInformation = "6 months",
        thumbnail = "http://image/thumb",
    )

    @Test
    fun `ProductDto maps to domain Product`() {
        val dto = ProductDto(id = 1, title = "Mascara", price = 9.99, brand = "Essence")

        assertEquals(Product(id = 1, title = "Mascara", price = 9.99, brand = "Essence"), dto.toDomain())
    }

    @Test
    fun `ProductDto with null brand maps to domain Product with null brand`() {
        val dto = ProductDto(id = 2, title = "Lipstick", price = 5.0, brand = null)

        assertEquals(null, dto.toDomain().brand)
    }

    @Test
    fun `ProductDetailDto maps to domain ProductDetail`() {
        val dto = ProductDetailDto(
            id = 7,
            title = "Eyeshadow Palette",
            description = "A rich palette",
            rating = 4.81,
            price = 19.99,
            weight = 3.5,
            availabilityStatus = "In Stock",
            warrantyInformation = "6 months",
            thumbnail = "http://image/thumb",
        )

        assertEquals(sampleDetail, dto.toDomain())
    }

    @Test
    fun `ProductDetail round-trips through entity preserving payload`() {
        val cachedAt = "2026-01-01T12:00:00Z"

        val restored = sampleDetail.toEntity(cachedAt).toDomain()

        assertEquals(sampleDetail, restored)
    }

    @Test
    fun `toEntity stores the provided cachedAt verbatim`() {
        val cachedAt = "2026-01-01T12:00:00Z"

        val entity: ProductDetailEntity = sampleDetail.toEntity(cachedAt)

        assertEquals(cachedAt, entity.cachedAt)
    }
}
