package com.example.productsStore.ui.productdetail

import com.example.productsStore.domain.CartRepository
import com.example.productsStore.domain.ProductsRepository
import com.example.productsStore.domain.model.ProductDetailResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapMerge
import kotlinx.coroutines.flow.flow
import ru.tinkoff.kotea.core.CommandsFlowHandler

private const val UNKNOWN_ERROR = "Unknown error"

class ProductDetailCommandsHandler(
    private val productsRepository: ProductsRepository,
    private val cartRepository: CartRepository,
) : CommandsFlowHandler<ProductDetailCommand, ProductDetailEvent> {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun handle(commands: Flow<ProductDetailCommand>): Flow<ProductDetailEvent> =
        commands.flatMapMerge { command -> execute(command) }

    private fun execute(command: ProductDetailCommand): Flow<ProductDetailEvent> = when (command) {
        is ProductDetailCommand.LoadDetail -> flow {
            emit(loadDetailEvent(command.productId, refresh = false))
        }

        is ProductDetailCommand.RefreshDetail -> flow {
            emit(loadDetailEvent(command.productId, refresh = true))
        }

        is ProductDetailCommand.AddToCart -> flow {
            runCatching { cartRepository.addToCart(command.product) }
                .onSuccess { emit(ProductDetailEvent.Internal.AddedToCart) }
        }
    }

    private suspend fun loadDetailEvent(productId: Long, refresh: Boolean): ProductDetailEvent =
        when (val result = productsRepository.getProductDetail(productId)) {
            is ProductDetailResult.Success -> if (refresh) {
                ProductDetailEvent.Internal.RefreshSucceeded(result.detail, result.isStale)
            } else {
                ProductDetailEvent.Internal.DetailLoaded(result.detail, result.isStale)
            }

            is ProductDetailResult.Error -> {
                val message = result.cause.message ?: UNKNOWN_ERROR
                if (refresh) {
                    ProductDetailEvent.Internal.RefreshFailed(message)
                } else {
                    ProductDetailEvent.Internal.DetailFailed(message)
                }
            }
        }
}
