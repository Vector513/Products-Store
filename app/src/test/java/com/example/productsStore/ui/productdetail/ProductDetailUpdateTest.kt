package com.example.productsStore.ui.productdetail

import com.example.productsStore.domain.model.ProductDetail
import com.example.productsStore.domain.model.ProductDetailResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductDetailUpdateTest {

    private val update = ProductDetailUpdate()

    private val productId = 1L

    private val defaultState = ProductDetailState(productId = productId)

    private fun productDetail(title: String = "Mascara") = ProductDetail(
        id = productId,
        title = title,
        description = "desc",
        rating = 4.5,
        price = 9.99,
        weight = 1.0,
        availabilityStatus = "In Stock",
        warrantyInformation = "1 month",
        thumbnail = "https://img/1",
    )

    private fun success(detail: ProductDetail, isStale: Boolean) =
        ProductDetailResult.Success(detail, isStale)

    private fun error(message: String) = ProductDetailResult.Error(Throwable(message))

    @Test
    fun `initial load success clears loading flag and sets product`() {
        val state = defaultState.copy(isLoading = true)
        val detail = productDetail()

        val next = update.update(
            state,
            ProductDetailEvent.Internal.DetailResultReceived(success(detail, isStale = false), isRefresh = false),
        )

        assertEquals(false, next.state!!.isLoading)
        assertEquals(detail, next.state!!.product)
    }

    @Test
    fun `initial load success sets isStale flag from result`() {
        val state = defaultState.copy(isLoading = true)

        val next = update.update(
            state,
            ProductDetailEvent.Internal.DetailResultReceived(success(productDetail(), isStale = true), isRefresh = false),
        )

        assertEquals(true, next.state!!.isStale)
    }

    @Test
    fun `initial load success clears error message`() {
        val state = defaultState.copy(isLoading = true, errorMessage = "Old error")

        val next = update.update(
            state,
            ProductDetailEvent.Internal.DetailResultReceived(success(productDetail(), isStale = false), isRefresh = false),
        )

        assertNull(next.state!!.errorMessage)
    }

    @Test
    fun `initial load error clears loading flag and sets error message`() {
        val state = defaultState.copy(isLoading = true)

        val next = update.update(
            state,
            ProductDetailEvent.Internal.DetailResultReceived(error("Network error"), isRefresh = false),
        )

        assertEquals(false, next.state!!.isLoading)
        assertEquals("Network error", next.state!!.errorMessage)
    }

    @Test
    fun `initial load error clears product and stale flag`() {
        val state = defaultState.copy(product = productDetail(), isStale = true, isLoading = true)

        val next = update.update(
            state,
            ProductDetailEvent.Internal.DetailResultReceived(error("error"), isRefresh = false),
        )

        assertNull(next.state!!.product)
        assertEquals(false, next.state!!.isStale)
    }

    @Test
    fun `refresh success clears refreshing flag and updates product`() {
        val oldDetail = productDetail("Old")
        val newDetail = productDetail("New")
        val state = defaultState.copy(product = oldDetail, isRefreshing = true)

        val next = update.update(
            state,
            ProductDetailEvent.Internal.DetailResultReceived(success(newDetail, isStale = false), isRefresh = true),
        )

        assertEquals(false, next.state!!.isRefreshing)
        assertEquals(newDetail, next.state!!.product)
    }

    @Test
    fun `refresh success sets isStale flag from result`() {
        val state = defaultState.copy(product = productDetail(), isRefreshing = true)

        val next = update.update(
            state,
            ProductDetailEvent.Internal.DetailResultReceived(success(productDetail(), isStale = true), isRefresh = true),
        )

        assertEquals(true, next.state!!.isStale)
    }

    @Test
    fun `refresh error clears refreshing flag and sets error message`() {
        val state = defaultState.copy(isRefreshing = true)

        val next = update.update(
            state,
            ProductDetailEvent.Internal.DetailResultReceived(error("Timeout"), isRefresh = true),
        )

        assertEquals(false, next.state!!.isRefreshing)
        assertEquals("Timeout", next.state!!.errorMessage)
    }

    @Test
    fun `refresh error clears product and stale flag`() {
        val state = defaultState.copy(product = productDetail(), isStale = true, isRefreshing = true)

        val next = update.update(
            state,
            ProductDetailEvent.Internal.DetailResultReceived(error("error"), isRefresh = true),
        )

        assertNull(next.state!!.product)
        assertEquals(false, next.state!!.isStale)
    }

    @Test
    fun `AddedToCart emits AddedToCart news`() {
        val next = update.update(defaultState, ProductDetailEvent.Internal.AddedToCart)

        assertEquals(listOf(ProductDetailNews.AddedToCart), next.news)
    }

    @Test
    fun `AddedToCart does not modify state`() {
        val next = update.update(defaultState, ProductDetailEvent.Internal.AddedToCart)

        assertEquals(defaultState, next.state)
    }

    @Test
    fun `Retry sets loading flag and sends LoadDetail command`() {
        val state = defaultState.copy(isLoading = false, errorMessage = "Error")

        val next = update.update(state, ProductDetailEvent.Ui.Retry)

        assertEquals(true, next.state!!.isLoading)
        assertNull(next.state!!.errorMessage)
        assertEquals(listOf(ProductDetailCommand.LoadDetail(productId, isRefresh = false)), next.commands)
    }

    @Test
    fun `Retry is ignored when loading is already in progress`() {
        val state = defaultState.copy(isLoading = true)

        val next = update.update(state, ProductDetailEvent.Ui.Retry)

        assertTrue(next.commands.isEmpty())
    }

    @Test
    fun `Refresh sets refreshing flag and sends LoadDetail command when product is loaded`() {
        val state = defaultState.copy(product = productDetail(), isRefreshing = false)

        val next = update.update(state, ProductDetailEvent.Ui.Refresh)

        assertEquals(true, next.state!!.isRefreshing)
        assertEquals(listOf(ProductDetailCommand.LoadDetail(productId, isRefresh = true)), next.commands)
    }

    @Test
    fun `Refresh is ignored when product is not loaded`() {
        val state = defaultState.copy(product = null)

        val next = update.update(state, ProductDetailEvent.Ui.Refresh)

        assertTrue(next.commands.isEmpty())
    }

    @Test
    fun `Refresh is ignored when refresh is already in progress`() {
        val state = defaultState.copy(product = productDetail(), isRefreshing = true)

        val next = update.update(state, ProductDetailEvent.Ui.Refresh)

        assertTrue(next.commands.isEmpty())
    }

    @Test
    fun `AddToCart sends AddToCart command with the loaded product`() {
        val detail = productDetail()
        val state = defaultState.copy(product = detail)

        val next = update.update(state, ProductDetailEvent.Ui.AddToCart)

        assertEquals(listOf(ProductDetailCommand.AddToCart(detail)), next.commands)
    }

    @Test
    fun `AddToCart is ignored when product is not loaded`() {
        val state = defaultState.copy(product = null)

        val next = update.update(state, ProductDetailEvent.Ui.AddToCart)

        assertTrue(next.commands.isEmpty())
    }
}
