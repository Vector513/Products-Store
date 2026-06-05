package com.example.productsStore.data

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.example.productsStore.domain.ReminderScheduler
import javax.inject.Inject

class ReminderSchedulerImpl @Inject constructor(
    private val context: Context,
    private val receiverComponent: ComponentName,
) : ReminderScheduler {

    private val alarmManager: AlarmManager =
        context.getSystemService(AlarmManager::class.java)

    override fun schedule() {
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            System.currentTimeMillis() + INTERVAL_MILLIS,
            pendingIntent(),
        )
    }

    override fun cancel() {
        alarmManager.cancel(pendingIntent())
    }

    private fun pendingIntent(): PendingIntent {
        val intent = Intent().setComponent(receiverComponent)
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private companion object {
        const val INTERVAL_MILLIS = AlarmManager.INTERVAL_HOUR
        const val REQUEST_CODE = 1001
    }
}
