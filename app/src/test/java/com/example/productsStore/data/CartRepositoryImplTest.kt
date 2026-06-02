package com.example.productsStore.data

import com.example.productsStore.data.local.dao.CartDao
import com.example.productsStore.data.local.entity.CartItemEntity
import com.example.productsStore.domain.model.ProductDetail
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class CartRepositoryImplTest {

    private val dao = mockk<CartDao>()
    private val repository = CartRepositoryImpl(dao)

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

    private fun entity(id: Long, title: String = "Product $id", quantity: Int = 1) = CartItemEntity(
        productId = id,
        title = title,
        price = id.toDouble(),
        thumbnail = "",
        quantity = quantity,
    )

    @Test
    fun `first add creates a new cart record with quantity 1`() = runTest {
        coEvery { dao.getById(1L) } returns null
        coEvery { dao.insert(any()) } just Runs

        repository.addToCart(product(1))

        coVerify { dao.insert(entity(1)) }
        coVerify(exactly = 0) { dao.incrementQuantity(any()) }
    }

    @Test
    fun `adding the same product again increments quantity without duplicating`() = runTest {
        coEvery { dao.getById(1L) } returnsMany listOf(null, entity(1), entity(1, quantity = 2))
        coEvery { dao.insert(any()) } just Runs
        coEvery { dao.incrementQuantity(1L) } just Runs

        repository.addToCart(product(1))
        repository.addToCart(product(1))
        repository.addToCart(product(1))

        coVerify(exactly = 1) { dao.insert(any()) }
        coVerify(exactly = 2) { dao.incrementQuantity(1L) }
    }

    @Test
    fun `adding different products stores each as a separate record with quantity 1`() = runTest {
        coEvery { dao.getById(any()) } returns null
        coEvery { dao.insert(any()) } just Runs

        repository.addToCart(product(1, title = "A"))
        repository.addToCart(product(2, title = "B"))
        repository.addToCart(product(3, title = "C"))

        coVerify { dao.insert(entity(1, title = "A")) }
        coVerify { dao.insert(entity(2, title = "B")) }
        coVerify { dao.insert(entity(3, title = "C")) }
        coVerify(exactly = 0) { dao.incrementQuantity(any()) }
    }

    @Test
    fun `clearing the cart removes every record`() = runTest {
        coEvery { dao.clear() } just Runs

        repository.clearCart()

        coVerify { dao.clear() }
    }
}
