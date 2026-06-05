package com.example.productsStore.data

import com.example.productsStore.data.local.dao.CartDao
import com.example.productsStore.data.mapper.toCartItemEntity
import com.example.productsStore.data.mapper.toDomain
import com.example.productsStore.domain.CartRepository
import com.example.productsStore.domain.model.CartItem
import com.example.productsStore.domain.model.ProductDetail
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CartRepositoryImpl @Inject constructor(
    private val cartDao: CartDao,
) : CartRepository {

    override fun observeCartItems(): Flow<List<CartItem>> =
        cartDao.observeAll().map { items -> items.map { it.toDomain() } }

    override suspend fun getCartItems(): List<CartItem> =
        cartDao.getAll().map { it.toDomain() }

    override suspend fun addToCart(product: ProductDetail) {
        val existing = cartDao.getById(product.id)
        if (existing == null) {
            cartDao.insert(product.toCartItemEntity())
        } else {
            cartDao.incrementQuantity(product.id)
        }
    }

    override suspend fun clearCart() = cartDao.clear()
}
