package com.example.productsStore.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.productsStore.data.local.AppDatabase
import com.example.productsStore.domain.model.ProductDetail
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CartRepositoryImplTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: CartRepositoryImpl

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        ).build()
        repository = CartRepositoryImpl(database.cartDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun product(id: Long, title: String = "Product $id") = ProductDetail(
        id = id,
        title = title,
        description = "",
        rating = 0.0,
        price = id.toDouble(),
        weight = 0.0,
        availabilityStatus = "",
        warrantyInformation = "",
        thumbnail = "",
    )

    @Test
    fun `first add creates a new cart record with quantity 1`() = runTest {
        repository.addToCart(product(1))

        val items = repository.observeCartItems().first()
        assertEquals(1, items.size)
        assertEquals(1L, items.first().productId)
        assertEquals(1, items.first().quantity)
    }

    @Test
    fun `adding the same product again increments quantity without duplicating`() = runTest {
        repository.addToCart(product(1))
        repository.addToCart(product(1))
        repository.addToCart(product(1))

        val items = repository.observeCartItems().first()
        assertEquals(1, items.size)
        assertEquals(3, items.first().quantity)
    }

    @Test
    fun `adding different products stores each as a separate record with quantity 1`() = runTest {
        repository.addToCart(product(1, title = "A"))
        repository.addToCart(product(2, title = "B"))
        repository.addToCart(product(3, title = "C"))

        val items = repository.observeCartItems().first()
        assertEquals(listOf(1L, 2L, 3L), items.map { it.productId }.sorted())
        assertTrue(items.all { it.quantity == 1 })
    }

    @Test
    fun `clearing the cart removes every record`() = runTest {
        repository.addToCart(product(1))
        repository.addToCart(product(2))

        repository.clearCart()

        assertTrue(repository.observeCartItems().first().isEmpty())
    }
}
