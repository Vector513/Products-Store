package com.example.productsStore.domain

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReminderManager @Inject constructor(
    private val repository: ReminderRepository,
    private val scheduler: ReminderScheduler,
) {

    fun observeEnabled(): Flow<Boolean> = repository.observeReminderEnabled()

    suspend fun setEnabled(enabled: Boolean) {
        repository.setReminderEnabled(enabled)
        if (enabled) scheduler.schedule() else scheduler.cancel()
    }
}
