package com.example.productsStore.domain

import kotlinx.coroutines.flow.Flow

interface ReminderRepository {
    fun observeReminderEnabled(): Flow<Boolean>
    suspend fun setReminderEnabled(enabled: Boolean)
}
