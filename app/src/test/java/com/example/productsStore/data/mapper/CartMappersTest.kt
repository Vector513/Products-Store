package com.example.productsStore.data.mapper

import com.example.productsStore.domain.model.CartItem
import com.example.productsStore.domain.model.ProductDetail
import org.junit.Assert.assertEquals
import org.junit.Test

class CartMappersTest {

    @Test
    fun `CartItem round-trips through entity`() {
        val item = CartItem(
            productId = 5,
            title = "Powder",
            price = 14.99,
            thumbnail = "http://image/powder",
            quantity = 4,
        )

        assertEquals(item, item.toEntity().toDomain())
    }

    @Test
    fun `ProductDetail maps to cart entity with default quantity 1`() {
        val detail = ProductDetail(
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

        val entity = detail.toCartItemEntity()

        assertEquals(7L, entity.productId)
        assertEquals("Eyeshadow Palette", entity.title)
        assertEquals(19.99, entity.price, 0.0)
        assertEquals("http://image/thumb", entity.thumbnail)
        assertEquals(1, entity.quantity)
    }

    @Test
    fun `ProductDetail toCartItemEntity honours custom quantity`() {
        val detail = ProductDetail(
            id = 9,
            title = "Cream",
            description = "",
            rating = 0.0,
            price = 1.0,
            weight = 0.0,
            availabilityStatus = "",
            warrantyInformation = "",
            thumbnail = "",
        )

        assertEquals(3, detail.toCartItemEntity(quantity = 3).quantity)
    }
}
