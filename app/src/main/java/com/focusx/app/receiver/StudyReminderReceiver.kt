package com.focusx.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.focusx.app.FocusXApplication
import com.focusx.app.util.AlarmScheduler
import com.focusx.app.util.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class StudyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getLongExtra(AlarmScheduler.EXTRA_REMINDER_ID, -1L)
        val title = intent.getStringExtra(AlarmScheduler.EXTRA_REMINDER_TITLE)
            ?.ifBlank { "Time to start your focus session!" }
            ?: "Time to start your focus session!"

        NotificationHelper.createChannels(context)
        NotificationHelper.showReminderNotification(context, reminderId, title)

        if (reminderId > 0) {
            val pendingResult = goAsync()
            val app = context.applicationContext as FocusXApplication
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val reminder = app.repository.getReminderById(reminderId)
                    if (reminder != null && reminder.isEnabled) {
                        AlarmScheduler.scheduleReminder(context, reminder)
                    }
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
