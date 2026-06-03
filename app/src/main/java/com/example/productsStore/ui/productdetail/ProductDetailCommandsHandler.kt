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
            val event = when (val result = productsRepository.getProductDetail(command.productId)) {
                is ProductDetailResult.Success -> ProductDetailEvent.Internal.DetailLoaded(
                    detail = result.detail,
                    isStale = result.isStale,
                    isRefresh = command.isRefresh,
                )

                is ProductDetailResult.Error -> ProductDetailEvent.Internal.DetailFailed(
                    message = result.cause.message ?: UNKNOWN_ERROR,
                    isRefresh = command.isRefresh,
                )
            }
            emit(event)
        }

        is ProductDetailCommand.AddToCart -> flow {
            runCatching { cartRepository.addToCart(command.product) }
                .onSuccess { emit(ProductDetailEvent.Internal.AddedToCart) }
        }
    }
}
