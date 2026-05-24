package com.example.productsStore.data

import com.example.productsStore.data.local.dao.ProductDetailDao
import com.example.productsStore.data.local.entity.ProductDetailEntity
import com.example.productsStore.data.remote.api.ProductsApi
import com.example.productsStore.data.remote.dto.ProductDetailDto
import com.example.productsStore.domain.model.ProductDetailResult
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.time.Duration
import java.time.Instant

class ProductsRepositoryImplTest {

    private val api: ProductsApi = mockk()
    private val dao: ProductDetailDao = mockk(relaxUnitFun = true)

    private val productId = 1L
    private val fixedNow: Instant = Instant.parse("2026-01-01T12:00:00Z")

    private fun repository() = ProductsRepositoryImpl(api, dao, clock = { fixedNow })

    private fun networkDto() = ProductDetailDto(
        id = productId,
        title = "Network Mascara",
        description = "network description",
        rating = 4.5,
        price = 9.99,
        weight = 2.0,
        availabilityStatus = "In Stock",
        warrantyInformation = "1 month",
        thumbnail = "http://image/network",
    )

    private fun cachedEntity(cachedAt: Instant) = ProductDetailEntity(
        id = productId,
        title = "Cached Mascara",
        description = "cached description",
        rating = 4.0,
        price = 8.0,
        weight = 1.0,
        availabilityStatus = "Low Stock",
        warrantyInformation = "cached warranty",
        thumbnail = "http://image/cached",
        cachedAt = cachedAt.toString(),
    )

    @Test
    fun `fresh cache is returned without a network call`() = runTest {
        val freshAt = fixedNow.minus(ProductsRepositoryImpl.CACHE_TTL).plusSeconds(1)
        coEvery { dao.getById(productId) } returns cachedEntity(freshAt)

        val result = repository().getProductDetail(productId)

        assertTrue(result is ProductDetailResult.Success)
        result as ProductDetailResult.Success
        assertFalse(result.isStale)
        assertEquals("Cached Mascara", result.detail.title)
        coVerify(exactly = 0) { api.getProductDetail(any()) }
        coVerify(exactly = 0) { dao.upsert(any()) }
    }

    @Test
    fun `stale cache triggers a network request and refreshes the cache`() = runTest {
        val staleAt = fixedNow.minus(ProductsRepositoryImpl.CACHE_TTL).minus(Duration.ofMinutes(1))
        coEvery { dao.getById(productId) } returns cachedEntity(staleAt)
        coEvery { api.getProductDetail(productId) } returns networkDto()

        val result = repository().getProductDetail(productId)

        assertTrue(result is ProductDetailResult.Success)
        result as ProductDetailResult.Success
        assertFalse(result.isStale)
        assertEquals("Network Mascara", result.detail.title)
        coVerify(exactly = 1) { api.getProductDetail(productId) }
        coVerify(exactly = 1) { dao.upsert(any()) }
    }

    @Test
    fun `missing cache triggers a network request`() = runTest {
        coEvery { dao.getById(productId) } returns null
        coEvery { api.getProductDetail(productId) } returns networkDto()

        val result = repository().getProductDetail(productId)

        assertTrue(result is ProductDetailResult.Success)
        assertEquals("Network Mascara", (result as ProductDetailResult.Success).detail.title)
        coVerify(exactly = 1) { api.getProductDetail(productId) }
    }

    @Test
    fun `network error with stale cache returns cached data marked as stale`() = runTest {
        val staleAt = fixedNow.minus(ProductsRepositoryImpl.CACHE_TTL).minus(Duration.ofMinutes(1))
        coEvery { dao.getById(productId) } returns cachedEntity(staleAt)
        coEvery { api.getProductDetail(productId) } throws IOException("no network")

        val result = repository().getProductDetail(productId)

        assertTrue(result is ProductDetailResult.Success)
        result as ProductDetailResult.Success
        assertTrue(result.isStale)
        assertEquals("Cached Mascara", result.detail.title)
        coVerify(exactly = 0) { dao.upsert(any()) }
    }

    @Test
    fun `network error without any cache returns Error carrying the original cause`() = runTest {
        coEvery { dao.getById(productId) } returns null
        val cause = IOException("no network")
        coEvery { api.getProductDetail(productId) } throws cause

        val result = repository().getProductDetail(productId)

        assertTrue(result is ProductDetailResult.Error)
        assertSame(cause, (result as ProductDetailResult.Error).cause)
    }

    @Test
    fun `successful network response is persisted with the current timestamp`() = runTest {
        coEvery { dao.getById(productId) } returns null
        coEvery { api.getProductDetail(productId) } returns networkDto()
        val saved = slot<ProductDetailEntity>()
        coEvery { dao.upsert(capture(saved)) } returns Unit

        repository().getProductDetail(productId)

        assertEquals(fixedNow.toString(), saved.captured.cachedAt)
        assertEquals("Network Mascara", saved.captured.title)
    }
}
