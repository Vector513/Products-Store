package com.example.productsStore.ui.productdetail

import com.example.productsStore.domain.model.ProductDetail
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

    @Test
    fun `DetailLoaded clears loading flag and sets product`() {
        val state = defaultState.copy(isLoading = true)
        val detail = productDetail()

        val next = update.update(state, ProductDetailEvent.Internal.DetailLoaded(detail, isStale = false))

        assertEquals(false, next.state!!.isLoading)
        assertEquals(detail, next.state!!.product)
    }

    @Test
    fun `DetailLoaded sets isStale flag from event`() {
        val state = defaultState.copy(isLoading = true)

        val next = update.update(
            state,
            ProductDetailEvent.Internal.DetailLoaded(productDetail(), isStale = true),
        )

        assertEquals(true, next.state!!.isStale)
    }

    @Test
    fun `DetailLoaded clears error message`() {
        val state = defaultState.copy(isLoading = true, errorMessage = "Old error")

        val next = update.update(
            state,
            ProductDetailEvent.Internal.DetailLoaded(productDetail(), isStale = false),
        )

        assertNull(next.state!!.errorMessage)
    }

    @Test
    fun `DetailFailed clears loading flag and sets error message`() {
        val state = defaultState.copy(isLoading = true)

        val next = update.update(state, ProductDetailEvent.Internal.DetailFailed("Network error"))

        assertEquals(false, next.state!!.isLoading)
        assertEquals("Network error", next.state!!.errorMessage)
    }

    @Test
    fun `DetailFailed clears product and stale flag`() {
        val state = defaultState.copy(product = productDetail(), isStale = true, isLoading = true)

        val next = update.update(state, ProductDetailEvent.Internal.DetailFailed("error"))

        assertNull(next.state!!.product)
        assertEquals(false, next.state!!.isStale)
    }

    @Test
    fun `RefreshSucceeded clears refreshing flag and updates product`() {
        val oldDetail = productDetail("Old")
        val newDetail = productDetail("New")
        val state = defaultState.copy(product = oldDetail, isRefreshing = true)

        val next = update.update(
            state,
            ProductDetailEvent.Internal.RefreshSucceeded(newDetail, isStale = false),
        )

        assertEquals(false, next.state!!.isRefreshing)
        assertEquals(newDetail, next.state!!.product)
    }

    @Test
    fun `RefreshSucceeded sets isStale flag from event`() {
        val state = defaultState.copy(product = productDetail(), isRefreshing = true)

        val next = update.update(
            state,
            ProductDetailEvent.Internal.RefreshSucceeded(productDetail(), isStale = true),
        )

        assertEquals(true, next.state!!.isStale)
    }

    @Test
    fun `RefreshFailed clears refreshing flag and sets error message`() {
        val state = defaultState.copy(isRefreshing = true)

        val next = update.update(state, ProductDetailEvent.Internal.RefreshFailed("Timeout"))

        assertEquals(false, next.state!!.isRefreshing)
        assertEquals("Timeout", next.state!!.errorMessage)
    }

    @Test
    fun `RefreshFailed clears product and stale flag`() {
        val state = defaultState.copy(product = productDetail(), isStale = true, isRefreshing = true)

        val next = update.update(state, ProductDetailEvent.Internal.RefreshFailed("error"))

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
        assertEquals(listOf(ProductDetailCommand.LoadDetail(productId)), next.commands)
    }

    @Test
    fun `Retry is ignored when loading is already in progress`() {
        val state = defaultState.copy(isLoading = true)

        val next = update.update(state, ProductDetailEvent.Ui.Retry)

        assertTrue(next.commands.isEmpty())
    }

    @Test
    fun `Refresh sets refreshing flag and sends RefreshDetail command when product is loaded`() {
        val state = defaultState.copy(product = productDetail(), isRefreshing = false)

        val next = update.update(state, ProductDetailEvent.Ui.Refresh)

        assertEquals(true, next.state!!.isRefreshing)
        assertEquals(listOf(ProductDetailCommand.RefreshDetail(productId)), next.commands)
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
