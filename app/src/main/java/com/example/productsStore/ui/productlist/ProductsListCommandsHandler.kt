package com.example.productsStore.ui.productlist

import com.example.productsStore.domain.ProductsRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flatMapMerge
import kotlinx.coroutines.flow.flow
import ru.tinkoff.kotea.core.CommandsFlowHandler

private const val UNKNOWN_ERROR = "Unknown error"

class ProductsListCommandsHandler(
    private val repository: ProductsRepository,
) : CommandsFlowHandler<ProductsListCommand, ProductsListEvent> {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun handle(commands: Flow<ProductsListCommand>): Flow<ProductsListEvent> =
        commands.filterIsInstance<ProductsListCommand.Load>()
            .flatMapMerge { command -> flow { emit(execute(command)) } }

    private suspend fun execute(command: ProductsListCommand.Load): ProductsListEvent = when (command) {
        is ProductsListCommand.Load.Products -> runCatching {
            repository.getProducts(limit = command.pageSize, skip = 0)
        }.fold(
            onSuccess = { ProductsListEvent.Internal.ProductsLoaded(it, command.isRefresh) },
            onFailure = {
                ProductsListEvent.Internal.ProductsLoadFailed(it.message ?: UNKNOWN_ERROR, command.isRefresh)
            },
        )

        is ProductsListCommand.Load.More -> runCatching {
            repository.getProducts(limit = command.pageSize, skip = command.skip)
        }.fold(
            onSuccess = { ProductsListEvent.Internal.NextPageLoaded(it) },
            onFailure = { ProductsListEvent.Internal.NextPageFailed(it.message ?: UNKNOWN_ERROR) },
        )
    }
}
