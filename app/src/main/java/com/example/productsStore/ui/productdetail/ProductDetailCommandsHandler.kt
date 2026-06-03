package com.example.productsStore.ui.productdetail

import com.example.productsStore.domain.CartRepository
import com.example.productsStore.domain.ProductsRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapMerge
import kotlinx.coroutines.flow.flow
import ru.tinkoff.kotea.core.CommandsFlowHandler

class ProductDetailCommandsHandler(
    private val productsRepository: ProductsRepository,
    private val cartRepository: CartRepository,
) : CommandsFlowHandler<ProductDetailCommand, ProductDetailEvent> {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun handle(commands: Flow<ProductDetailCommand>): Flow<ProductDetailEvent> =
        commands.flatMapMerge { command -> execute(command) }

    private fun execute(command: ProductDetailCommand): Flow<ProductDetailEvent> = when (command) {
        is ProductDetailCommand.LoadDetail -> flow {
            val result = productsRepository.getProductDetail(command.productId)
            emit(ProductDetailEvent.Internal.DetailResultReceived(result, command.isRefresh))
        }

        is ProductDetailCommand.AddToCart -> flow {
            runCatching { cartRepository.addToCart(command.product) }
                .onSuccess { emit(ProductDetailEvent.Internal.AddedToCart) }
        }
    }
}
