package com.focusx.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.focusx.app.FocusXApplication
import com.focusx.app.util.AlarmScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val pendingResult = goAsync()
        val app = context.applicationContext as FocusXApplication
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val enabledReminders = app.repository.getEnabledReminders()
                enabledReminders.forEach { reminder ->
                    AlarmScheduler.scheduleReminder(context, reminder)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
