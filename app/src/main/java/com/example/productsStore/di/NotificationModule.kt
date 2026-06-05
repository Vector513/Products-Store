package com.example.productsStore.di

import android.content.ComponentName
import android.content.Context
import com.example.productsStore.ui.notifications.ReminderReceiver
import dagger.Module
import dagger.Provides

@Module
object NotificationModule {

    @Provides
    fun provideReminderReceiverComponent(context: Context): ComponentName =
        ComponentName(context, ReminderReceiver::class.java)
}
