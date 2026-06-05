package com.example.productsStore.ui.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.example.productsStore.R
import com.example.productsStore.domain.model.CartItem
import com.example.productsStore.navigation.PRODUCT_DETAIL_URI
import com.example.productsStore.ui.MainActivity

class CartReminderNotifier(private val context: Context) {

    fun notifyCartReminder(items: List<CartItem>) {
        if (items.isEmpty()) {
            cancel()
            return
        }
        ensureChannel()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val representative = items.first()
        val totalQuantity = items.sumOf { it.quantity }
        val detailIntent = detailPendingIntent(representative.productId)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.outline_book_24)
            .setContentTitle(representative.title)
            .setContentText(context.getString(R.string.reminder_text, totalQuantity))
            .setContentIntent(detailIntent)
            .addAction(0, context.getString(R.string.reminder_open_detail), detailIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }

    private fun cancel() {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
    }

    private fun detailPendingIntent(productId: Long): PendingIntent {
        val intent = Intent(
            Intent.ACTION_VIEW,
            "$PRODUCT_DETAIL_URI/$productId".toUri(),
            context,
            MainActivity::class.java,
        )
        return PendingIntent.getActivity(
            context,
            productId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun ensureChannel() {
        val manager = context.getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.reminder_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = context.getString(R.string.reminder_channel_description)
        }
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val CHANNEL_ID = "cart_reminders"
        const val NOTIFICATION_ID = 1
    }
}
