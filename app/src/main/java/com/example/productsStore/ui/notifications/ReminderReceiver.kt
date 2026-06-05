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

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val appContext = context.applicationContext
        val component = ProductsApplication.appComponent
        val cartRepository = component.cartRepository()
        val reminderRepository = component.reminderRepository()
        val reminderScheduler = component.reminderScheduler()
        val notifier = CartReminderNotifier(appContext)

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                notifier.notifyCartReminder(cartRepository.getCartItems())

                if (reminderRepository.observeReminderEnabled().first()) {
                    reminderScheduler.schedule()
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
