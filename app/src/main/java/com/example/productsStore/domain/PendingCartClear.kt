package com.example.productsStore.domain

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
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
    private val pendingUntil = MutableStateFlow<Long?>(null)

    private var job: Job? = null

    fun observeRemaining(): Flow<Long?> =
        pendingUntil.map { deadline -> deadline?.let { it - System.currentTimeMillis() } }

    fun schedule() {
        job?.cancel()
        pendingUntil.value = System.currentTimeMillis() + ClearUndoTimeoutMillis
        job = appScope.launch {
            delay(ClearUndoTimeoutMillis.milliseconds)
            cartRepository.clearCart()
            pendingUntil.value = null
        }
    }

    fun cancel() {
        job?.cancel()
        job = null
        pendingUntil.value = null
    }
}
