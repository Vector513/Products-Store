package com.example.productsStore.ui.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.productsStore.ProductsApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val component = ProductsApplication.appComponent
        val reminderRepository = component.reminderRepository()
        val reminderScheduler = component.reminderScheduler()

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                if (reminderRepository.observeReminderEnabled().first()) {
                    reminderScheduler.schedule()
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
