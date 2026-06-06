package com.example.productsStore.domain

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds

internal const val ClearUndoTimeoutMillis = 4000

@Singleton
class PendingCartClear @Inject constructor(
    private val cartRepository: CartRepository,
    private val appScope: CoroutineScope,
) {
    private var job: Job? = null

    fun schedule() {
        job?.cancel()
        job = appScope.launch {
            delay(ClearUndoTimeoutMillis.milliseconds)
            cartRepository.clearCart()
        }
    }

    fun cancel() {
        job?.cancel()
        job = null
    }
}
