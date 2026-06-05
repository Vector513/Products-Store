package com.example.productsStore.domain

interface ReminderScheduler {
    fun schedule()
    fun cancel()
}
