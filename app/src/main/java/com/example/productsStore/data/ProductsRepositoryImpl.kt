package com.example.productsStore.data

import com.example.productsStore.data.local.dao.ProductDetailDao
import com.example.productsStore.data.mapper.toDomain
import com.example.productsStore.data.mapper.toEntity
import com.example.productsStore.data.remote.api.ProductsApi
import com.example.productsStore.domain.ProductsRepository
import com.example.productsStore.domain.model.Product
import com.example.productsStore.domain.model.ProductDetailResult
import java.time.Duration
import java.time.Instant
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class ProductsRepositoryImpl internal constructor(
    private val api: ProductsApi,
    private val productDetailDao: ProductDetailDao,
    private val clock: () -> Instant,
) : ProductsRepository {

    @Inject
    constructor(api: ProductsApi, productDetailDao: ProductDetailDao) :
        this(api, productDetailDao, Instant::now)

    override suspend fun getProducts(limit: Int, skip: Int): List<Product> =
        api.getProducts(limit = limit, skip = skip).products.map { it.toDomain() }

    override suspend fun getProductDetail(id: Long): ProductDetailResult {
        val cached = productDetailDao.getById(id)
        val currentTime = clock()

        if (cached != null && isFresh(cached.cachedAt, currentTime)) {
            return ProductDetailResult.Success(cached.toDomain(), isStale = false)
        }

        return try {
            val detail = api.getProductDetail(id).toDomain()
            productDetailDao.upsert(detail.toEntity(cachedAt = currentTime.toString()))
            ProductDetailResult.Success(detail, isStale = false)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (cached != null) {
                ProductDetailResult.Success(cached.toDomain(), isStale = true)
            } else {
                ProductDetailResult.Error(e)
            }
        }
    }

    private fun isFresh(cachedAt: String, currentTime: Instant): Boolean =
        Duration.between(Instant.parse(cachedAt), currentTime) < CACHE_TTL

    companion object {
        val CACHE_TTL: Duration = Duration.ofHours(24)
    }
}
