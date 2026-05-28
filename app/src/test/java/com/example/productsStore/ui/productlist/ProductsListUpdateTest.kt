package com.example.productsStore.ui.productlist

import com.example.productsStore.domain.model.Product
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductsListUpdateTest {

    private val update = ProductsListUpdate()

    private val defaultState = ProductsListState(pageSize = 20, loadMoreThreshold = 5)

    private fun product(id: Long) = Product(id = id, title = "Product $id", price = 1.0, brand = null)

    private val singleProduct = product(1)

    @Test
    fun `initial load success sets products and clears loading flag`() {
        val state = defaultState.copy(isInitialLoading = true)
        val products = listOf(singleProduct)

        val next = update.update(
            state,
            ProductsListEvent.Internal.ProductsLoaded(products, isRefresh = false),
        )

        assertEquals(products, next.state!!.products)
        assertEquals(false, next.state!!.isInitialLoading)
    }

    @Test
    fun `initial load success marks end reached when fewer products than page size returned`() {
        val state = defaultState.copy(isInitialLoading = true, pageSize = 20)

        val next = update.update(
            state,
            ProductsListEvent.Internal.ProductsLoaded(listOf(singleProduct), isRefresh = false),
        )

        assertTrue(next.state!!.hasReachedEnd)
    }

    @Test
    fun `initial load success does not mark end reached when full page returned`() {
        val state = defaultState.copy(isInitialLoading = true, pageSize = 2)
        val fullPage = listOf(product(1), product(2))

        val next = update.update(
            state,
            ProductsListEvent.Internal.ProductsLoaded(fullPage, isRefresh = false),
        )

        assertEquals(false, next.state!!.hasReachedEnd)
    }

    @Test
    fun `initial load failure clears loading flag and sets error message`() {
        val state = defaultState.copy(isInitialLoading = true)

        val next = update.update(
            state,
            ProductsListEvent.Internal.ProductsLoadFailed("Network error", isRefresh = false),
        )

        assertEquals(false, next.state!!.isInitialLoading)
        assertEquals("Network error", next.state!!.initialErrorMessage)
    }

    @Test
    fun `refresh success replaces products and clears refreshing flag`() {
        val old = listOf(product(1), product(2))
        val fresh = listOf(product(3))
        val state = defaultState.copy(products = old, isRefreshing = true)

        val next = update.update(
            state,
            ProductsListEvent.Internal.ProductsLoaded(fresh, isRefresh = true),
        )

        assertEquals(fresh, next.state!!.products)
        assertEquals(false, next.state!!.isRefreshing)
    }

    @Test
    fun `refresh success marks end reached when fewer products than page size returned`() {
        val state = defaultState.copy(isRefreshing = true, pageSize = 20)

        val next = update.update(
            state,
            ProductsListEvent.Internal.ProductsLoaded(listOf(singleProduct), isRefresh = true),
        )

        assertTrue(next.state!!.hasReachedEnd)
    }

    @Test
    fun `refresh failure clears refreshing flag and sets error message`() {
        val state = defaultState.copy(isRefreshing = true)

        val next = update.update(
            state,
            ProductsListEvent.Internal.ProductsLoadFailed("Timeout", isRefresh = true),
        )

        assertEquals(false, next.state!!.isRefreshing)
        assertEquals("Timeout", next.state!!.initialErrorMessage)
    }

    @Test
    fun `NextPageLoaded appends products and clears loading more flag`() {
        val existing = listOf(product(1), product(2))
        val newPage = listOf(product(3))
        val state = defaultState.copy(products = existing, isLoadingMore = true)

        val next = update.update(state, ProductsListEvent.Internal.NextPageLoaded(newPage))

        assertEquals(existing + newPage, next.state!!.products)
        assertEquals(false, next.state!!.isLoadingMore)
    }

    @Test
    fun `NextPageLoaded marks end reached when fewer products than page size returned`() {
        val state = defaultState.copy(isLoadingMore = true, pageSize = 20)

        val next = update.update(
            state,
            ProductsListEvent.Internal.NextPageLoaded(listOf(singleProduct)),
        )

        assertTrue(next.state!!.hasReachedEnd)
    }

    @Test
    fun `NextPageFailed clears loading more flag and sets error message`() {
        val state = defaultState.copy(isLoadingMore = true)

        val next = update.update(
            state,
            ProductsListEvent.Internal.NextPageFailed("Server error"),
        )

        assertEquals(false, next.state!!.isLoadingMore)
        assertEquals("Server error", next.state!!.loadMoreErrorMessage)
    }

    @Test
    fun `Retry sets loading flag and sends LoadProducts command`() {
        val state = defaultState.copy(isInitialLoading = false, initialErrorMessage = "Error")

        val next = update.update(state, ProductsListEvent.Ui.Retry)

        assertEquals(true, next.state!!.isInitialLoading)
        assertNull(next.state!!.initialErrorMessage)
        assertEquals(
            listOf(ProductsListCommand.LoadProducts(defaultState.pageSize, isRefresh = false)),
            next.commands,
        )
    }

    @Test
    fun `Retry is ignored when initial loading is already in progress`() {
        val state = defaultState.copy(isInitialLoading = true)

        val next = update.update(state, ProductsListEvent.Ui.Retry)

        assertTrue(next.commands.isEmpty())
    }

    @Test
    fun `Refresh sets refreshing flag and sends LoadProducts command`() {
        val state = defaultState.copy(isRefreshing = false)

        val next = update.update(state, ProductsListEvent.Ui.Refresh)

        assertEquals(true, next.state!!.isRefreshing)
        assertEquals(
            listOf(ProductsListCommand.LoadProducts(defaultState.pageSize, isRefresh = true)),
            next.commands,
        )
    }

    @Test
    fun `Refresh is ignored when refresh is already in progress`() {
        val state = defaultState.copy(isRefreshing = true)

        val next = update.update(state, ProductsListEvent.Ui.Refresh)

        assertTrue(next.commands.isEmpty())
    }

    @Test
    fun `LoadMore sets loading more flag and sends LoadMore command with correct skip`() {
        val existingProducts = listOf(product(1), product(2), product(3))
        val state = defaultState.copy(products = existingProducts, lastPageSize = defaultState.pageSize)

        val next = update.update(state, ProductsListEvent.Ui.LoadMore)

        assertEquals(true, next.state!!.isLoadingMore)
        assertEquals(
            listOf(ProductsListCommand.LoadMore(skip = 3, pageSize = defaultState.pageSize)),
            next.commands,
        )
    }

    @Test
    fun `LoadMore is ignored when loading more is already in progress`() {
        val state = defaultState.copy(isLoadingMore = true, lastPageSize = defaultState.pageSize)

        val next = update.update(state, ProductsListEvent.Ui.LoadMore)

        assertTrue(next.commands.isEmpty())
    }

    @Test
    fun `LoadMore is ignored when initial loading is in progress`() {
        val state = defaultState.copy(isInitialLoading = true, lastPageSize = defaultState.pageSize)

        val next = update.update(state, ProductsListEvent.Ui.LoadMore)

        assertTrue(next.commands.isEmpty())
    }

    @Test
    fun `LoadMore is ignored when refresh is in progress`() {
        val state = defaultState.copy(isRefreshing = true, lastPageSize = defaultState.pageSize)

        val next = update.update(state, ProductsListEvent.Ui.LoadMore)

        assertTrue(next.commands.isEmpty())
    }

    @Test
    fun `LoadMore is ignored when end of list is reached`() {
        val state = defaultState.copy(lastPageSize = defaultState.pageSize - 1)

        val next = update.update(state, ProductsListEvent.Ui.LoadMore)

        assertTrue(next.commands.isEmpty())
    }

    @Test
    fun `ProductClicked emits OpenProductDetail news with correct id`() {
        val next = update.update(defaultState, ProductsListEvent.Ui.ProductClicked(productId = 42L))

        assertEquals(listOf(ProductsListNews.OpenProductDetail(42L)), next.news)
    }

    @Test
    fun `CartClicked emits OpenCart news`() {
        val next = update.update(defaultState, ProductsListEvent.Ui.CartClicked)

        assertEquals(listOf(ProductsListNews.OpenCart), next.news)
    }
}
