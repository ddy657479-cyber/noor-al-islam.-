package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class NoorNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(NoorNotificationScheduler.EXTRA_TITLE) ?: "نور الإسلام"
        val body = intent.getStringExtra(NoorNotificationScheduler.EXTRA_BODY) ?: "اذكر الله تطمئن القلوب"
        val channel = intent.getStringExtra(NoorNotificationScheduler.EXTRA_CHANNEL)
            ?: NoorNotificationScheduler.CHANNEL_ADHKAR
        val id = intent.getIntExtra(NoorNotificationScheduler.EXTRA_ID, 3000)

        NoorNotificationScheduler.showNotification(context, id, channel, title, body)
    }
}

class NoorBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            NoorNotificationScheduler.rescheduleAll(context)
        }
    }
}
