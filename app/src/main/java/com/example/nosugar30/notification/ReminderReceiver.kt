package com.example.nosugar30.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // Show the notification
        ReminderNotification.showNotification(context)

        // Schedule the next day's reminder
        ReminderScheduler.scheduleDailyReminder(context)
    }
}

